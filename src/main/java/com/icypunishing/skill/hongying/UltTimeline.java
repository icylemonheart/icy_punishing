package com.icypunishing.skill.hongying;

import com.icypunishing.skill.PoseKey;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.List;

public final class UltTimeline {

    public static final float LENGTH = 4.60f;

    public static final int[] SLASH_TICKS = {30, 38, 42, 46, 50, 56};

    public static final int[] SLASH_KINDS = {0, 1, 0, 1, 0, 2};

    public static final int CHARGE_TICK = 60;

    public static final int FINISH_TICK = 73;

    public static final int END_TICK = 92;

    public static final double BEND = 0.25;

    public static final double HALF_ANGLE = 68.0;

    public static final double[] SWEEP_ANGLE = {42.0, -42.0, 86.0, 0.0};

    private static final float[][][] POSES = {
            {{52f, 6f}, {-30f, -62f}, {-118f, -28f}},
            {{118f, -28f}, {30f, -62f}, {-52f, 8f}},
            {{62f, 26f}, {84f, -30f}, {104f, -78f}}
    };

    private static final float[][] BODY = {
            {20f, 2f, -22f},
            {20f, 2f, -22f},
            {-8f, 8f, 26f}
    };

    private static final List<PoseKey> KEYS = build();

    private UltTimeline() {
    }

    private static List<PoseKey> build() {
        List<PoseKey> keys = new ArrayList<>();
        keys.add(new PoseKey(0.00f, 0f, 0f, 0f, 0f, 0f));

        keys.add(new PoseKey(0.30f, 44f, 8f, 2.2f, 12f, 18f));

        for (int i = 0; i < SLASH_TICKS.length; i++) {
            float fire = SLASH_TICKS[i] / 20.0f;
            int kind = SLASH_KINDS[i];
            float[] wind = POSES[kind][0];
            float[] mid = POSES[kind][1];
            float[] hit = POSES[kind][2];
            float[] body = BODY[kind];

            keys.add(new PoseKey(fire - 0.20f, wind[0], wind[1], 2.0f, 10f, body[0]));
            keys.add(new PoseKey(fire - 0.12f, mid[0], mid[1], 2.3f, 6f, body[1]));
            keys.add(new PoseKey(fire - 0.04f,
                    Mth.lerp(0.65f, mid[0], hit[0]), Mth.lerp(0.65f, mid[1], hit[1]),
                    2.6f, 2f, Mth.lerp(0.65f, body[1], body[2])));
            keys.add(new PoseKey(fire, hit[0], hit[1], 2.9f, -4f, body[2]));
            keys.add(new PoseKey(fire + 0.06f,
                    hit[0] + (hit[0] - mid[0]) * 0.12f,
                    hit[1] + (hit[1] - mid[1]) * 0.12f,
                    2.7f, 0f, body[2] + (body[2] - body[1]) * 0.12f));
        }

        keys.add(new PoseKey(2.90f, -18f, -92f, 2.8f, -4f, -34f));
        keys.add(new PoseKey(3.40f, -24f, -96f, 2.8f, -6f, -38f));

        keys.add(new PoseKey(3.47f, -108f, -62f, 2.2f, 2f, -50f));
        keys.add(new PoseKey(3.65f, 82f, -14f, 1.0f, -10f, 45f));

        keys.add(new PoseKey(3.79f, 92f, -8f, 0.8f, -6f, 52f));
        keys.add(new PoseKey(4.05f, 88f, -6f, 0.8f, -4f, 50f));

        keys.add(new PoseKey(4.32f, 12f, 2f, 0.6f, 6f, 12f));
        keys.add(new PoseKey(LENGTH, 0f, 0f, 0f, 0f, 0f));
        return keys;
    }

    public static float slashTime(int index) {
        return SLASH_TICKS[index % SLASH_TICKS.length] / 20.0f;
    }

    public static int slashKind(int index) {
        return SLASH_KINDS[index % SLASH_KINDS.length];
    }

    public static PoseKey sample(float t) {
        PoseKey first = KEYS.get(0);
        if (t <= first.t()) {
            return first;
        }
        PoseKey last = KEYS.get(KEYS.size() - 1);
        if (t >= last.t()) {
            return last;
        }
        int lo = 0;
        int hi = KEYS.size() - 1;
        while (lo + 1 < hi) {
            int mid = (lo + hi) >>> 1;
            if (KEYS.get(mid).t() <= t) {
                lo = mid;
            } else {
                hi = mid;
            }
        }
        PoseKey a = KEYS.get(lo);
        PoseKey b = KEYS.get(hi);
        float span = b.t() - a.t();
        float k = span <= 1.0E-6f ? 1.0f : (t - a.t()) / span;
        float hard = k * k * k * k * k;
        return new PoseKey(t,
                Mth.lerp(k, a.rz(), b.rz()),
                Mth.lerp(k, a.rx(), b.rx()),
                Mth.lerp(k, a.crouch(), b.crouch()),
                Mth.lerp(k, a.head(), b.head()),
                Mth.lerp(hard, a.body(), b.body()));
    }
}
