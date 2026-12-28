package com.icypunishing.skill.honglian;

import com.icypunishing.skill.PoseKey;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.List;

public final class HonglianUltTimeline {

    public static final float LENGTH = 2.6f;

    public static final int LOCK_TICKS = 52;

    public static final int[] SLASH_TICKS = {2, 6, 8, 13, 15, 17, 20, 22, 30};

    public static final int IMPACT_TICK = 30;

    public static final int FINISH_TICK = 52;

    private static final float[][][] POSES = {
            {{72f, -8f}, {-8f, -28f}, {-108f, -6f}},
            {{-108f, -10f}, {10f, -28f}, {112f, -4f}},
            {{46f, 10f}, {78f, -38f}, {104f, -72f}}
    };

    private static final float[][] BODY = {
            {30f, 2f, -32f},
            {30f, 2f, -32f},
            {-12f, 10f, 36f}
    };

    private static final List<PoseKey> KEYS = build();

    private HonglianUltTimeline() {
    }

    private static List<PoseKey> build() {
        List<PoseKey> keys = new ArrayList<>();
        keys.add(new PoseKey(0.00f, 0f, 0f, 0f, 0f, 0f));
        keys.add(new PoseKey(0.04f, -40f, -26f, 1.0f, 5f, -20f));

        for (int i = 0; i < SLASH_TICKS.length - 1; i++) {
            float fire = SLASH_TICKS[i] / 20.0f;
            int kind = i == 0 ? 2 : i % 2;
            float[] wind = POSES[kind][0];
            float[] mid = POSES[kind][1];
            float[] hit = POSES[kind][2];
            float[] body = BODY[kind];
            keys.add(new PoseKey(fire - 0.05f, wind[0], wind[1], 2.0f, 10f, body[0]));
            keys.add(new PoseKey(fire - 0.025f, mid[0], mid[1], 2.3f, 6f, body[1]));
            keys.add(new PoseKey(fire, hit[0], hit[1], 2.9f, -4f, body[2]));
            keys.add(new PoseKey(fire + 0.03f,
                    hit[0] + (hit[0] - mid[0]) * 0.12f,
                    hit[1] + (hit[1] - mid[1]) * 0.12f,
                    2.7f, 0f, body[2] + (body[2] - body[1]) * 0.12f));
        }

        keys.add(new PoseKey(1.25f, 44f, -26f, 2.4f, 2f, 10f));
        keys.add(new PoseKey(1.40f, 0f, -126f, 3.0f, -8f, -12f));
        keys.add(new PoseKey(1.46f, 0f, -132f, 3.4f, -10f, -14f));
        keys.add(new PoseKey(1.50f, 4f, 12f, 6.5f, 14f, 22f));
        keys.add(new PoseKey(1.62f, 6f, 4f, 5.2f, 10f, 19f));
        keys.add(new PoseKey(1.82f, 8f, 2f, 4.2f, 6f, 16f));

        keys.add(new PoseKey(2.00f, -70f, -40f, 2.2f, 0f, -18f));
        keys.add(new PoseKey(2.12f, 96f, -12f, 1.5f, -6f, 46f));
        keys.add(new PoseKey(2.28f, 100f, -8f, 1.3f, -4f, 50f));
        keys.add(new PoseKey(2.46f, 24f, 0f, 0.6f, 4f, 14f));
        keys.add(new PoseKey(LENGTH, 0f, 0f, 0f, 0f, 0f));
        return keys;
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
