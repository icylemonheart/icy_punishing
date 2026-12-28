package com.icypunishing.client.pgrfx;

import com.icypunishing.IcyPunishing;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.TickRateManager;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@EventBusSubscriber(modid = IcyPunishing.MODID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class PgrFxCamera {

    private static final class Cue {
        final float time;
        final float shake;
        final float roll;
        final float fovKick;
        final float hitstop;
        final float tau;

        Cue(float time, float shake, float roll, float fovKick, float hitstop, float tau) {
            this.time = time;
            this.shake = shake;
            this.roll = roll;
            this.fovKick = fovKick;
            this.hitstop = hitstop;
            this.tau = tau;
        }
    }

    private static final Cue[] ULT_BODY = {
            new Cue(1.50f, 0.28f, 0.0f, 0.022f, 0.0f, 0.10f),
            new Cue(1.90f, 0.28f, 0.0f, 0.022f, 0.0f, 0.10f),
            new Cue(2.10f, 0.28f, 0.0f, 0.022f, 0.0f, 0.10f),
            new Cue(2.30f, 0.28f, 0.0f, 0.022f, 0.0f, 0.10f),
            new Cue(2.50f, 0.28f, 0.0f, 0.022f, 0.0f, 0.10f),
            new Cue(2.80f, 0.36f, 0.0f, 0.026f, 0.0f, 0.12f),
            new Cue(3.65f, 2.4f, 1.9f, 0.16f, 0.085f, 0.30f),
    };

    private static final Cue[] QIANZHAN_5105 = {
            new Cue(0.02f, 0.5f, 0.0f, 0.03f, 0.0f, 0.12f),
            new Cue(1.66f, 3.0f, 2.6f, 0.20f, 0.14f, 0.38f),
    };

    private static final Cue[] QIANZHAN_6701 = {
            new Cue(0.08f, 0.30f, 0.0f, 0.015f, 0.0f, 0.10f),
            new Cue(0.33f, 0.30f, 0.0f, 0.015f, 0.0f, 0.10f),
            new Cue(0.56f, 0.34f, 0.0f, 0.018f, 0.0f, 0.11f),
    };

    private static final Map<String, Cue[]> CUES = Map.of(
            "r3_attack51", ULT_BODY,
            "r3_attack5105", QIANZHAN_5105,
            "r3_attack6701", QIANZHAN_6701,
            "r3_attack6702", QIANZHAN_6701);

    private static final long BASE_NANOS = System.nanoTime();

    private static final Map<PgrFxInstance, Integer> FIRED = new HashMap<>();

    private static boolean hitstopActive;
    private static long hitstopEndReal;
    private static float savedTickRate = -1f;

    private PgrFxCamera() {
    }

    private static final class CamState {
        float shake;
        float roll;
        float fovKick;
    }

    private static CamState evaluate(long fxNow) {
        CamState st = new CamState();
        List<PgrFxInstance> list = PgrFxClient.snapshot();
        for (PgrFxInstance inst : list) {
            Cue[] cues = CUES.get(inst.effectId());
            if (cues == null) {
                continue;
            }
            float t = inst.elapsedSeconds(fxNow);
            if (t < 0f) {
                continue;
            }
            for (Cue c : cues) {
                float dt = t - c.time;
                if (dt < 0f || dt > 1.6f) {
                    continue;
                }
                float att = (float) Math.exp(-dt / Math.max(0.01f, c.tau));
                st.shake = Math.max(st.shake, c.shake * att);
                st.roll = Math.max(st.roll, c.roll * att);
                st.fovKick = Math.max(st.fovKick, c.fovKick * att);
            }
        }
        return st;
    }

    @SubscribeEvent
    public static void onFrame(RenderFrameEvent.Pre event) {
        long real = System.nanoTime();
        Minecraft mc = Minecraft.getInstance();
        if (hitstopActive && real >= hitstopEndReal) {
            restoreTickRate(mc);
        }
        List<PgrFxInstance> list = PgrFxClient.snapshot();
        if (list.isEmpty()) {
            if (!FIRED.isEmpty()) {
                FIRED.clear();
            }
            if (hitstopActive) {
                restoreTickRate(mc);
            }
            return;
        }
        FIRED.keySet().retainAll(list);
        long fxNow = PgrFxClock.now();
        for (PgrFxInstance inst : list) {
            Cue[] cues = CUES.get(inst.effectId());
            if (cues == null) {
                continue;
            }
            float t = inst.elapsedSeconds(fxNow);
            if (t < 0f) {
                continue;
            }
            int mask = FIRED.getOrDefault(inst, 0);
            int old = mask;
            for (int i = 0; i < cues.length && i < 31; i++) {
                int bit = 1 << i;
                if ((mask & bit) != 0 || t < cues[i].time) {
                    continue;
                }
                mask |= bit;
                if (cues[i].hitstop > 0.001f) {
                    startHitstop(mc, real, cues[i].hitstop);
                }
            }
            if (mask != old) {
                FIRED.put(inst, mask);
            }
        }
    }

    @SubscribeEvent
    public static void onComputeCameraAngles(ViewportEvent.ComputeCameraAngles event) {
        long real = System.nanoTime();
        CamState st = evaluate(PgrFxClock.now());
        if (st.shake <= 0.002f && st.roll <= 0.002f) {
            return;
        }
        double tt = (real - BASE_NANOS) * 1.0e-9;
        float nx = (float) (Math.sin(tt * 143.7) * 0.55 + Math.sin(tt * 89.3 + 1.3) * 0.45);
        float ny = (float) (Math.sin(tt * 167.3 + 0.7) * 0.55 + Math.sin(tt * 103.1 + 2.1) * 0.45);
        float nz = (float) (Math.sin(tt * 121.7 + 2.3) * 0.6 + Math.sin(tt * 71.9 + 0.4) * 0.4);
        if (st.shake > 0.002f) {
            event.setYaw(event.getYaw() + nx * st.shake);
            event.setPitch(event.getPitch() + ny * st.shake * 0.8f);
        }
        if (st.roll > 0.002f) {
            event.setRoll(event.getRoll() + nz * st.roll);
        }
    }

    @SubscribeEvent
    public static void onComputeFov(ViewportEvent.ComputeFov event) {
        long fxNow = PgrFxClock.now();
        float scale = 1f;
        List<PgrFxInstance> list = PgrFxClient.snapshot();
        for (PgrFxInstance inst : list) {
            float t = inst.elapsedSeconds(fxNow);
            if (t < 0f) {
                continue;
            }
            float env = inst.sampleGradeEnv(t);
            if (env <= 0.001f) {
                continue;
            }
            String id = inst.effectId();
            if ("r3_attack51".equals(id)) {

                scale *= 1f - 0.12f * env;
            } else if (id.startsWith("r3_attack5") || id.startsWith("r3_attack67")) {
                scale *= 1f - 0.05f * env;
            } else {

                scale *= 1f + 0.12f * env;
            }
        }
        CamState st = evaluate(fxNow);
        scale *= 1f + st.fovKick;
        if (Math.abs(scale - 1f) > 1e-4f) {
            event.setFOV(event.getFOV() * scale);
        }
    }

    private static void startHitstop(Minecraft mc, long real, float seconds) {
        long dur = (long) (seconds * 1.0e9);
        hitstopActive = true;
        hitstopEndReal = Math.max(hitstopEndReal, real + dur);

        PgrFxClock.freeze(real, dur);
        if (savedTickRate < 0f) {
            TickRateManager trm = tickRateManager(mc);
            if (trm != null) {
                savedTickRate = trm.tickrate();

                trm.setTickRate(1f);
            } else {
                savedTickRate = 20f;
            }
        }
    }

    private static void restoreTickRate(Minecraft mc) {
        hitstopActive = false;
        hitstopEndReal = 0L;
        TickRateManager trm = tickRateManager(mc);
        float rate = savedTickRate > 0f ? savedTickRate : 20f;
        if (trm != null) {
            trm.setTickRate(rate);
        }
        savedTickRate = -1f;
    }

    private static TickRateManager tickRateManager(Minecraft mc) {
        ClientLevel level = mc.level;
        return level != null ? level.tickRateManager() : null;
    }
}
