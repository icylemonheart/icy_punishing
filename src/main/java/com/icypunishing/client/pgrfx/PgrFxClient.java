package com.icypunishing.client.pgrfx;

import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public final class PgrFxClient {

    private static final Map<String, PgrFxPackage> PACKAGES = new ConcurrentHashMap<>();
    private static final List<PgrFxInstance> ACTIVE = new CopyOnWriteArrayList<>();

    private PgrFxClient() {
    }

    public static void spawn(String effectId, double x, double y, double z, float yaw, int followId) {
        spawn(effectId, x, y, z, yaw, 0f, followId, 0f);
    }

    public static void spawn(String effectId, double x, double y, double z, float yaw, int followId, float durationCap) {
        spawn(effectId, x, y, z, yaw, 0f, followId, durationCap);
    }

    public static void spawn(String effectId, double x, double y, double z, float yaw, float pitch,
                             int followId, float durationCap) {
        PgrFxPackage pkg = PACKAGES.computeIfAbsent(effectId, PgrFxPackage::load);
        if (pkg == null) {
            com.icypunishing.IcyPunishing.LOGGER.warn("[PgrFx] package not found: {}", effectId);
            return;
        }
        ACTIVE.add(new PgrFxInstance(pkg, new Vec3(x, y, z), yaw, pitch, followId, PgrFxClock.now(), durationCap));
    }

    public static void prune(long now) {
        ACTIVE.removeIf(inst -> inst.isExpired(now));
    }

    public static List<PgrFxInstance> snapshot() {
        return List.copyOf(ACTIVE);
    }
}
