package com.icypunishing.client.ult;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.icypunishing.IcyPunishing;
import com.mojang.logging.LogUtils;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;
import com.mojang.math.Axis;
import org.slf4j.Logger;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class PgrActionAnimator {

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String RES = "/assets/icypunishing/anim/r3_actions.json";

    private record Clip(float fps, int frames, float stop,
                        float[] drop, float[] yaw, float[][] off,
                        float[][] body, float[][] head,
                        float[][] armL, float[][] armR,
                        float[][] legL, float[][] legR) {
    }

    private record Active(Clip clip, long startNanos) {
    }

    private static final class Sample {
        float[] body, head, armL, armR, legL, legR, off;
        float drop, yaw;
    }

    private static Map<String, Clip> clips;
    private static final Map<UUID, Active> ACTIVE = new HashMap<>();

    private PgrActionAnimator() {
    }

    private static void ensureLoaded() {
        if (clips != null) {
            return;
        }
        clips = new HashMap<>();
        try (InputStream in = PgrActionAnimator.class.getResourceAsStream(RES)) {
            if (in == null) {
                LOGGER.warn("Missing action animation resource {}", RES);
                return;
            }
            JsonObject root = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
            JsonObject cs = root.getAsJsonObject("clips");
            for (Map.Entry<String, JsonElement> e : cs.entrySet()) {
                clips.put(e.getKey(), parseClip(e.getValue().getAsJsonObject()));
            }
            LOGGER.info("Loaded {} PGR action clips", clips.size());
        } catch (Exception ex) {
            LOGGER.warn("Failed to load PGR action clips", ex);
        }
    }

    private static Clip parseClip(JsonObject o) {
        int frames = o.get("frames").getAsInt();
        float fps = o.get("fps").getAsFloat();
        float stop = o.get("stop").getAsFloat();
        float[][] off;
        if (o.has("off")) {
            off = vec3s(o.getAsJsonArray("off"));
        } else {
            off = new float[frames][3];
        }
        return new Clip(fps, frames, stop,
                floats(o.getAsJsonArray("drop")), floats(o.getAsJsonArray("yaw")), off,
                vec3s(o.getAsJsonArray("body")), vec3s(o.getAsJsonArray("head")),
                vec3s(o.getAsJsonArray("armL")), vec3s(o.getAsJsonArray("armR")),
                vec3s(o.getAsJsonArray("legL")), vec3s(o.getAsJsonArray("legR")));
    }

    private static float[] floats(JsonArray arr) {
        float[] out = new float[arr.size()];
        for (int i = 0; i < out.length; i++) {
            out[i] = arr.get(i).getAsFloat();
        }
        return out;
    }

    private static float[][] vec3s(JsonArray arr) {
        float[][] out = new float[arr.size()][];
        for (int i = 0; i < out.length; i++) {
            JsonArray v = arr.get(i).getAsJsonArray();
            out[i] = new float[]{v.get(0).getAsFloat(), v.get(1).getAsFloat(), v.get(2).getAsFloat()};
        }
        return out;
    }

    public static boolean start(UUID playerId, String clipName) {
        ensureLoaded();
        Clip c = clips.get(clipName);
        if (c == null) {
            return false;
        }
        ACTIVE.put(playerId, new Active(c, System.nanoTime()));
        return true;
    }

    public static void stop(UUID playerId) {
        ACTIVE.remove(playerId);
    }

    private static float lerp(float a, float b, float u) {
        return a + (b - a) * u;
    }

    private static float[] lerp3(float[][] arr, int i0, int i1, float u) {
        float[] a = arr[i0];
        float[] b = arr[i1];
        return new float[]{lerp(a[0], b[0], u), lerp(a[1], b[1], u), lerp(a[2], b[2], u)};
    }

    private static Sample sample(Player player) {
        Active active = ACTIVE.get(player.getUUID());
        if (active == null) {
            return null;
        }
        Clip c = active.clip();
        float t = (System.nanoTime() - active.startNanos()) / 1_000_000_000.0f;
        if (t >= c.stop()) {
            ACTIVE.remove(player.getUUID());
            return null;
        }
        float ff = t * c.fps();
        int i0 = Math.max(0, Math.min(c.frames() - 1, (int) ff));
        int i1 = Math.min(i0 + 1, c.frames() - 1);
        float u = Math.max(0f, Math.min(1f, ff - i0));
        Sample s = new Sample();
        s.body = lerp3(c.body(), i0, i1, u);
        s.head = lerp3(c.head(), i0, i1, u);
        s.armL = lerp3(c.armL(), i0, i1, u);
        s.armR = lerp3(c.armR(), i0, i1, u);
        s.legL = lerp3(c.legL(), i0, i1, u);
        s.legR = lerp3(c.legR(), i0, i1, u);
        s.off = lerp3(c.off(), i0, i1, u);
        s.drop = lerp(c.drop()[i0], c.drop()[i1], u);
        s.yaw = c.yaw()[i0] + (c.yaw()[i1] - c.yaw()[i0]) * u;
        return s;
    }

    public static boolean apply(HumanoidModel<?> model, Player player) {
        Sample s = sample(player);
        if (s == null) {
            return false;
        }
        setRot(model.body, s.body);
        setRot(model.head, s.head);
        setRot(model.leftArm, s.armL);
        setRot(model.rightArm, s.armR);
        setRot(model.leftLeg, s.legL);
        setRot(model.rightLeg, s.legR);

        float drop = s.drop;
        float ox = s.off[0];
        float oy = s.off[1] + drop;
        float oz = s.off[2];
        model.body.x = ox;
        model.body.y = oy;
        model.body.z = oz;
        model.head.x = ox;
        model.head.y = oy;
        model.head.z = oz;
        model.leftArm.x = ox;
        model.leftArm.y = 2.0f + oy;
        model.leftArm.z = oz;
        model.rightArm.x = ox;
        model.rightArm.y = 2.0f + oy;
        model.rightArm.z = oz;
        model.leftLeg.y = 12.0f + drop;
        model.rightLeg.y = 12.0f + drop;

        model.hat.copyFrom(model.head);
        if (model instanceof PlayerModel<?> pm) {
            pm.jacket.copyFrom(pm.body);
            pm.leftSleeve.copyFrom(pm.leftArm);
            pm.rightSleeve.copyFrom(pm.rightArm);
            pm.leftPants.copyFrom(pm.leftLeg);
            pm.rightPants.copyFrom(pm.rightLeg);
        }
        return true;
    }

    private static void setRot(net.minecraft.client.model.geom.ModelPart part, float[] r) {
        part.xRot = r[0];
        part.yRot = r[1];
        part.zRot = r[2];
    }

    public static boolean applyRenderYaw(RenderPlayerEvent.Pre event) {
        Sample s = sample(event.getEntity());
        if (s == null) {
            return false;
        }
        if (Math.abs(s.yaw) > 0.05f) {
            event.getPoseStack().mulPose(Axis.YP.rotationDegrees(s.yaw));
        }
        return true;
    }
}
