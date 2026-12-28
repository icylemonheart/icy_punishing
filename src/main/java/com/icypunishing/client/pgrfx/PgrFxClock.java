package com.icypunishing.client.pgrfx;

public final class PgrFxClock {

    private static boolean freezing;
    private static long freezeStartReal;
    private static long freezeEndReal;
    private static long frozenTotalNanos;

    private PgrFxClock() {
    }

    public static void freeze(long realNow, long durationNanos) {
        if (durationNanos <= 0L) {
            return;
        }
        long end = realNow + durationNanos;
        if (freezing && realNow < freezeEndReal) {
            freezeEndReal = Math.max(freezeEndReal, end);
        } else {
            freezing = true;
            freezeStartReal = realNow;
            freezeEndReal = end;
        }
    }

    public static boolean frozen() {
        return freezing && System.nanoTime() < freezeEndReal;
    }

    public static long now() {
        long real = System.nanoTime();
        if (!freezing) {
            return real;
        }
        if (real >= freezeEndReal) {
            frozenTotalNanos += freezeEndReal - freezeStartReal;
            freezing = false;
            return real - frozenTotalNanos;
        }
        return freezeStartReal - frozenTotalNanos;
    }
}
