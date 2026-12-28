package com.icypunishing.client.pgrfx;

import com.icypunishing.IcyPunishing;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

import java.util.List;

@EventBusSubscriber(modid = IcyPunishing.MODID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class PgrFxRenderer {

    private PgrFxRenderer() {
    }

    @SubscribeEvent
    public static void onRenderStage(RenderLevelStageEvent event) {
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_LEVEL) {
            long now = PgrFxClock.now();
            List<PgrFxInstance> list = PgrFxClient.snapshot();
            float[] rb = {0f, 0.2f, 0f};
            float[] sc = {0f, 0f, 0f, 0f};
            float gray = 0f;
            float vignette = 0f;
            float env = 0f;
            float[] bestLight = null;
            float[] bestSlash = null;
            var mc = Minecraft.getInstance();
            var camera = mc.gameRenderer.getMainCamera();
            var lv = camera.getLeftVector();
            var upv = camera.getUpVector();
            var look = camera.getLookVector();
            Vec3 rightV = new Vec3(-lv.x(), -lv.y(), -lv.z());
            Vec3 upV = new Vec3(upv.x(), upv.y(), upv.z());
            Vec3 fwd = rightV.cross(upV).normalize();
            if (fwd.dot(new Vec3(look.x(), look.y(), look.z())) < 0) {
                fwd = fwd.reverse();
            }
            float fovRad = (float) Math.toRadians(mc.options.fov().get());
            float tanHalf = (float) Math.tan(fovRad * 0.5);
            var main = mc.getMainRenderTarget();
            float aspect = main.height > 0 ? main.width / (float) main.height : 1.777f;
            float zn = 0.05f;
            float zf = 512f;
            try {
                var pm = RenderSystem.getProjectionMatrix();
                float m22 = pm.m22();
                float m32 = pm.m32();
                if (Math.abs(m22 - 1f) > 1e-6f) {
                    float a = m32 / (m22 - 1f);
                    if (a > 0.001f && a < 10f) {
                        zn = a;
                    }
                }
                if (Math.abs(m22 + 1f) > 1e-6f) {
                    float b = m32 / (m22 + 1f);
                    if (b > 1f && b < 20000f) {
                        zf = b;
                    }
                }
            } catch (Throwable ignored) {
            }
            float[] camBasis = {
                    (float) rightV.x, (float) rightV.y, (float) rightV.z, tanHalf * aspect,
                    (float) upV.x, (float) upV.y, (float) upV.z, tanHalf,
                    (float) fwd.x, (float) fwd.y, (float) fwd.z, zn, zf
            };
            Vec3 camPos = event.getCamera().getPosition();
            for (PgrFxInstance inst : list) {
                float t = inst.elapsedSeconds(now);
                if (t < 0f) {
                    continue;
                }
                float[] r = inst.sampleRadialBlur(t);
                if (Math.abs(r[0]) > Math.abs(rb[0])) {
                    rb = r;
                }
                float[] c = inst.sampleSceneColor(t);
                if (c[3] > sc[3]) {
                    sc = c;
                }
                float[] g = inst.sampleGray(t);
                gray = Math.max(gray, g[0]);
                vignette = Math.max(vignette, inst.sampleVignette(t));
                env = Math.max(env, inst.sampleGradeEnv(t));
                float[] li = inst.sampleWorldLight(t, camPos);
                if (li != null && (bestLight == null || li[3] > bestLight[3])) {
                    bestLight = li;
                }
                float[] sl = inst.sampleScreenSlash(t);
                if (sl != null && (bestSlash == null || sl[0] > bestSlash[0])) {
                    bestSlash = sl;
                }
            }
            if (bestSlash != null) {
                PgrFxPost.setScreenSlash(bestSlash[0], bestSlash[1], bestSlash[2]);
            }
            PgrFxPost.resolve(main, rb, sc, gray, bestLight, vignette, env, camBasis);
            return;
        }
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) {
            return;
        }
        long now = PgrFxClock.now();
        PgrFxClient.prune(now);
        List<PgrFxInstance> list = PgrFxClient.snapshot();
        if (list.isEmpty()) {
            return;
        }
        var main = Minecraft.getInstance().getMainRenderTarget();
        PgrFxPost.prepareDepth(main);
        boolean hdr = PgrFxPost.beginHdr(main);
        Vec3 cam = event.getCamera().getPosition();
        float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        var pose = event.getPoseStack();
        if (hdr) {
            PgrFxPost.beginDistort(main);
            pose.pushPose();
            for (PgrFxInstance inst : list) {
                inst.renderDistortion(pose, cam, now, partialTick);
            }
            pose.popPose();
            PgrFxPost.bindHdr();
        }
        pose.pushPose();
        for (PgrFxInstance inst : list) {
            inst.render(pose, cam, now, partialTick);
        }
        pose.popPose();
        if (hdr) {
            PgrFxPost.endHdr(main);
        }
    }
}
