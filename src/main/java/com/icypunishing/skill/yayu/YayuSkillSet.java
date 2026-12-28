package com.icypunishing.skill.yayu;

import com.icypunishing.event.SkillCombatHandler;
import com.icypunishing.registry.ModSounds;
import com.icypunishing.skill.CharacterSkillSet;
import com.icypunishing.skill.SignalOrb;
import com.icypunishing.skill.SkillState;
import com.icypunishing.skill.SkillUpgradeHelper;
import com.icypunishing.skill.SkillUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class YayuSkillSet implements CharacterSkillSet {

    static final int NORMAL_STAGES = 5;
    static final int COMBO_WINDOW = 40;

    static final float[] NORMAL_PHYS_RATIO = {1.00f, 1.00f, 1.20f, 1.20f, 2.00f};

    static final float[] POLAR_PHYS_RATIO = {0.40f, 0.50f, 0.60f, 0.70f, 0.90f};

    static final float[] POLAR_ICE_RATIO = {0.50f, 0.60f, 0.70f, 0.80f, 1.10f};
    static final int ENERGY_PER_HIT = 2;

    static final float[] RED_NORMAL_TOTAL = {2.40f, 4.80f, 9.60f};
    static final int[] RED_NORMAL_HITS = {4, 4, 8};
    static final int RED_HIT_INTERVAL = 3;
    static final double RED_RANGE = 3.6;

    static final float[] RED_POLAR_TICK = {0.30f, 0.60f, 0.90f};
    static final float[] RED_POLAR_FINAL = {1.30f, 2.60f, 3.90f};
    static final int RED_POLAR_TICKS = 9;
    static final int RED_POLAR_INTERVAL = 3;
    static final int RED_POLAR_FIRST_TICK = 1;

    static final double RED_POLAR_SPEED = 2.0;
    static final double RED_POLAR_TRAVEL = 3.4;
    static final double RED_POLAR_HIT_RADIUS = 1.55;
    static final double RED_POLAR_FINAL_RADIUS = 1.7;

    static final float RED_POLAR_FX_SCALE = 0.5f;

    static final float[] YELLOW_RATIO = {1.15f, 2.35f, 3.55f};

    static final float[] YELLOW_POLAR_RATIO = {1.50f, 3.00f, 4.50f};
    static final double YELLOW_RANGE = 3.8;
    static final double YELLOW_POLAR_RADIUS = 3.8;

    static final double YELLOW_POLAR_LEAP_RANGE = 12.0;
    static final double YELLOW_POLAR_LAND_OFFSET = 1.0;
    static final int YELLOW_POLAR_LEAP_TICKS = 6;

    static final float[] BLUE_SPIN_RATIO = {0.30f, 0.60f, 0.90f};
    static final float[] BLUE_SLAM_RATIO = {0.70f, 1.60f, 2.50f};
    static final int BLUE_SPIN_HITS = 5;
    static final int BLUE_SPIN_INTERVAL = 2;
    static final double BLUE_RANGE = 3.8;

    static final float[] BLUE_POLAR_TICK = {0.40f, 0.80f, 1.20f};
    static final float[] BLUE_POLAR_PULL = {0.80f, 1.60f, 2.40f};
    static final int BLUE_POLAR_HITS = 5;
    static final int BLUE_POLAR_INTERVAL = 3;
    static final double BLUE_POLAR_FORWARD = 3.5;
    static final double BLUE_POLAR_RADIUS = 3.0;
    static final double BLUE_POLAR_PULL_RADIUS = 4.5;

    static final int ENERGY_PER_ORB = 10;
    static final int CORE_TRIPLE_ENERGY = 50;
    static final int NORMAL_ULT_POINT_CAP = 2;
    static final int POLAR_ULT_POINT_CAP = 4;

    static final int POLAR_DRAIN_INTERVAL = 4;
    static final float CORE_ICE_BONUS = 0.50f;
    static final float SSSP_CORE_ICE_BONUS = 0.20f;
    static final float SSS_POLAR_ORB_BONUS = 0.10f;

    static final float[] ULT_ICE_RATIO = {9.00f, 12.00f, 16.00f, 30.40f};
    static final int POLAR_SWITCH_COOLDOWN_TICKS = 60;
    static final int SWITCH_IFRAMES = 20;
    static final double ULT_RADIUS = 7.0;
    static final double ULT_RADIUS_MAX = 9.5;
    static final int ULT_SLOW_TICKS = 60;
    static final int ULT_SLOW_TICKS_MAX = 100;
    static final int ULT_LOCK_TICKS = 30;

    static final int ULT_CHARGE_TICKS = 54;
    static final int ULT_RISE_TICKS = 40;
    static final double ULT_JUMP_HEIGHT = 2.4;

    static final double ULT_SLAM_DISTANCE = 2.5;

    static final float WEAPON_ICE_BONUS = 0.15f;
    static final float WEAPON_TRIPLE_BONUS = 0.10f;
    static final int ICE_BUFF_DURATION = 100;

    static final int SS_MARK_DURATION = 160;
    static final float SS_MARK_BONUS = 0.10f;

    static final float QTE_PHYS_RATIO = 3.20f;
    static final float QTE_ICE_RATIO = 3.20f;
    static final double QTE_RADIUS = 5.0;
    static final int PERFECT_DODGE_ORB_REWARD = 1;

    static final long DODGE_COOLDOWN = 30L;
    static final float DODGE_SPEED = 1.15f;
    static final int DODGE_IFRAMES = 12;
    static final long PERFECT_DODGE_WINDOW = 8L;

    private final Map<UUID, Integer> basicStage = new ConcurrentHashMap<>();
    private final Map<UUID, Long> lastBasicTick = new ConcurrentHashMap<>();

    private static final Map<UUID, MarkData> MARKS = new ConcurrentHashMap<>();

    private record MarkData(int targetId, long expireTick) {
    }

    @Override
    public String getModelId() {
        return "zhuhua_c1";
    }

    @Override
    public float sssPlusNormalBonus() {
        return 0.0f;
    }

    @Override
    public float modifyNormalAttackDamage(ServerPlayer player, SkillState state, float damage) {
        if (state.getYayuIceBuffTicks() > 0) {
            return damage * (1.0f + WEAPON_TRIPLE_BONUS);
        }
        return damage;
    }

    @Override
    public void onOrbConsumeKey(ServerPlayer player, int orbIndex, SkillState state) {
        SignalOrb color = state.orbAt(orbIndex);
        if (color == null || color == SignalOrb.SWORD) {
            return;
        }
        int consumed = state.consumeAt(orbIndex);
        if (consumed <= 0) {
            return;
        }
        int tier = Math.min(consumed, 3);
        long now = player.level().getGameTime();
        state.setLastCombatGameTime(now);
        boolean polar = state.isYayuPolar();

        if (!polar) {
            state.addEnergy(consumed * ENERGY_PER_ORB);
        }

        if (consumed >= 3) {
            state.setYayuIceBuffTicks(ICE_BUFF_DURATION);
            if (!polar) {
                state.addEnergy(CORE_TRIPLE_ENERGY);
                state.setYayuUltPoints(Math.min(NORMAL_ULT_POINT_CAP, state.getYayuUltPoints() + 1));
            } else {
                state.setYayuUltPoints(Math.min(POLAR_ULT_POINT_CAP, state.getYayuUltPoints() + 1));
            }
        }

        if (polar) {
            switch (color) {
                case RED -> castRedPolar(player, state, tier);
                case YELLOW -> castYellowPolar(player, state, tier);
                case BLUE -> castBluePolar(player, state, tier);
                default -> {
                }
            }
        } else {
            switch (color) {
                case RED -> castRedNormal(player, state, tier);
                case YELLOW -> castYellowNormal(player, state, tier);
                case BLUE -> castBlueNormal(player, state, tier);
                default -> {
                }
            }
        }
        SkillUtils.sync(player);
    }

    private void castRedNormal(ServerPlayer player, SkillState state, int tier) {
        float mult = SkillUpgradeHelper.orbMultiplier(player, SignalOrb.RED);
        int hits = RED_NORMAL_HITS[tier - 1];
        float per = RED_NORMAL_TOTAL[tier - 1] * mult / hits;
        double px = player.getX(), py = player.getY(), pz = player.getZ();
        float yaw = player.getYRot();
        SkillUtils.sendPgrFx(player, "yy_attack11a", px, py, pz, yaw, 0);
        SkillUtils.sendPgrFx(player, "yy_attack11adilie", px, py, pz, yaw, 0);
        ModSounds.play(player.level(), px, py, pz, ModSounds.YY_SKILL_RED_1.get(), 1.0f, 1.0f);
        if (tier >= 3) {
            SkillUtils.schedule(player, (hits - 1) * RED_HIT_INTERVAL, p -> ModSounds.play(p.level(),
                    p.getX(), p.getY(), p.getZ(), ModSounds.YY_SKILL_RED_CANYING.get(), 0.85f, 1.0f));
        }
        state.setSuperArmorTicks(Math.min(30, hits * RED_HIT_INTERVAL + 4));
        for (int i = 0; i < hits; i++) {
            SkillUtils.schedule(player, i * RED_HIT_INTERVAL, p -> {
                for (LivingEntity target : radiusTargets(p, p.position(), RED_RANGE)) {
                    dealPhys(p, state, target, per, true);
                    spawnShouji(p, "yy_attack11ashouji01", target);
                }
            });
        }
    }

    private void castRedPolar(ServerPlayer player, SkillState state, int tier) {
        float mult = SkillUpgradeHelper.orbMultiplier(player, SignalOrb.RED);
        float perTick = RED_POLAR_TICK[tier - 1] * mult;
        float finalRatio = RED_POLAR_FINAL[tier - 1] * mult;
        Vec3 flat = horizontalLook(player);
        Vec3 origin = player.position();
        double px = origin.x, py = origin.y, pz = origin.z;
        float yaw = player.getYRot();

        int followId = com.icypunishing.client.pgrfx.PgrFxInstance.FOLLOW_FORWARD_RIGID_BASE
                + Math.round(RED_POLAR_FX_SCALE * 100f);
        SkillUtils.sendPgrFx(player, tier >= 3 ? "yy_attack13b" : "yy_attack11b", px, py, pz, yaw, followId);
        ModSounds.play(player.level(), px, py, pz,
                tier >= 3 ? ModSounds.YY_B_SKILL_RED_3.get() : ModSounds.YY_B_SKILL_RED_1.get(), 1.0f, 1.0f);
        state.setSuperArmorTicks(RED_POLAR_TICKS * RED_POLAR_INTERVAL + 14);
        for (int i = 0; i < RED_POLAR_TICKS; i++) {
            final int hitTick = RED_POLAR_FIRST_TICK + i * RED_POLAR_INTERVAL;
            SkillUtils.schedule(player, hitTick, p -> {
                Vec3 center = origin.add(flat.scale(polarTravel(hitTick)));
                for (LivingEntity target : radiusTargets(p, center, RED_POLAR_HIT_RADIUS)) {
                    dealIce(p, state, target, perTick, true);
                    spawnShouji(p, "yy_attack11bshouji", target);
                }
            });
        }
        int finalTick = RED_POLAR_FIRST_TICK + RED_POLAR_TICKS * RED_POLAR_INTERVAL;
        SkillUtils.schedule(player, finalTick, p -> {
            Vec3 end = origin.add(flat.scale(polarTravel(finalTick)));
            SkillUtils.sendPgrFx(p, "yy_attack13bzhihuiguan", end.x, end.y, end.z, yaw, 0);
            ModSounds.play(p.level(), end.x, end.y, end.z, ModSounds.YY_SKILL_RED_CANYING.get(), 0.85f, 1.0f);
            for (LivingEntity target : radiusTargets(p, end, RED_POLAR_FINAL_RADIUS)) {
                dealIce(p, state, target, finalRatio, true);
                spawnShouji(p, "yy_attack11bshouji", target);
            }
        });
    }

    private static double polarTravel(int tick) {
        return Math.min(RED_POLAR_TRAVEL, RED_POLAR_SPEED * (tick / 20.0));
    }

    private void castYellowNormal(ServerPlayer player, SkillState state, int tier) {
        float mult = SkillUpgradeHelper.orbMultiplier(player, SignalOrb.YELLOW);
        float per = YELLOW_RATIO[tier - 1] * mult;
        Vec3 flat = horizontalLook(player);
        double px = player.getX(), py = player.getY(), pz = player.getZ();
        float yaw = player.getYRot();

        SkillUtils.sendPgrFx(player, "yy_attack21a", px, py, pz, yaw, 0);
        SkillUtils.sendPgrFx(player, "yy_attack21adilie01", px, py, pz, yaw, 0);
        ModSounds.play(player.level(), px, py, pz,
                tier >= 3 ? ModSounds.YY_SKILL_YELLOW_3.get() : ModSounds.YY_SKILL_YELLOW_1.get(), 1.0f, 1.0f);
        state.setSuperArmorTicks(16);
        SkillUtils.schedule(player, 0, p -> yellowDashHit(p, state, flat, per));
        SkillUtils.schedule(player, 5, p -> {
            SkillUtils.sendPgrFx(p, "yy_attack21a02", p.getX(), p.getY(), p.getZ(), p.getYRot(), 0);
            SkillUtils.sendPgrFx(p, "yy_attack21adilie02", p.getX(), p.getY(), p.getZ(), p.getYRot(), 0);
            yellowDashHit(p, state, flat, per);
        });
        SkillUtils.schedule(player, 6, p -> ModSounds.play(p.level(), p.getX(), p.getY(), p.getZ(),
                tier >= 3 ? ModSounds.YY_SKILL_YELLOW_CANYING.get() : ModSounds.YY_SKILL_YELLOW_DILIE_1.get(),
                0.85f, 1.0f));
    }

    private void yellowDashHit(ServerPlayer player, SkillState state, Vec3 flat, float per) {
        lunge(player, flat, 0.48, player.getDeltaMovement().y);
        for (LivingEntity target : SkillUtils.sectorTargets(player, YELLOW_RANGE, 0.10)) {
            dealPhys(player, state, target, per, true);
            spawnShouji(player, "yy_attack21ashouji01", target);
        }
    }

    private void castYellowPolar(ServerPlayer player, SkillState state, int tier) {
        float mult = SkillUpgradeHelper.orbMultiplier(player, SignalOrb.YELLOW);
        float per = YELLOW_POLAR_RATIO[tier - 1] * mult;
        Vec3 from = player.position();
        LivingEntity locked = findLeapTarget(player, YELLOW_POLAR_LEAP_RANGE);
        Vec3 goal;
        if (locked != null) {
            Vec3 tpos = locked.position();
            Vec3 dir = new Vec3(tpos.x - from.x, 0.0, tpos.z - from.z);
            if (dir.lengthSqr() > 1.0E-4) {
                dir = dir.normalize();
                goal = new Vec3(tpos.x - dir.x * YELLOW_POLAR_LAND_OFFSET, from.y,
                        tpos.z - dir.z * YELLOW_POLAR_LAND_OFFSET);
            } else {
                goal = new Vec3(tpos.x, from.y, tpos.z);
            }
        } else {
            Vec3 flat = horizontalLook(player);
            goal = from.add(flat.scale(4.0));
        }
        Vec3 land = clampDash(player, from, goal);
        final Vec3 landPos = new Vec3(land.x, from.y, land.z);
        double px = player.getX(), py = player.getY(), pz = player.getZ();
        float yaw = player.getYRot();

        SkillUtils.sendPgrFx(player, "yy_attack31bstart", px, py, pz, yaw, 0);
        ModSounds.play(player.level(), px, py, pz, ModSounds.YY_B_SKILL_YELLOW_START.get(), 0.9f, 1.0f);
        state.setSuperArmorTicks(YELLOW_POLAR_LEAP_TICKS + 20);

        player.setDeltaMovement(0.0, 0.5, 0.0);
        player.hurtMarked = true;
        moveAlong(player, from, landPos, 0, YELLOW_POLAR_LEAP_TICKS);
        SkillUtils.schedule(player, YELLOW_POLAR_LEAP_TICKS, p -> {
            SkillUtils.sendPgrFx(p, "yy_attack31b", landPos.x, landPos.y, landPos.z, yaw, 0);
            SkillUtils.sendPgrFx(p, "yy_attack31bdilie01", landPos.x, landPos.y, landPos.z, yaw, 0);
            SkillUtils.sendPgrFx(p, "yy_attack31baoqia", landPos.x, landPos.y, landPos.z, yaw, 0);
            slamAt(p, state, per, landPos, YELLOW_POLAR_RADIUS);
            ModSounds.play(p.level(), p.getX(), p.getY(), p.getZ(),
                    tier >= 3 ? ModSounds.YY_B_SKILL_YELLOW_3.get() : ModSounds.YY_B_SKILL_YELLOW_1.get(), 1.0f, 1.0f);
            p.setDeltaMovement(0.0, 0.42, 0.0);
            p.hurtMarked = true;
        });
        SkillUtils.schedule(player, YELLOW_POLAR_LEAP_TICKS + 6, p -> {
            SkillUtils.sendPgrFx(p, "yy_attack31b", landPos.x, landPos.y, landPos.z, yaw, 0);
            if (tier >= 3) {
                SkillUtils.sendPgrFx(p, "yy_attack33bdilie01", landPos.x, landPos.y, landPos.z, yaw, 0);
            }
            slamAt(p, state, per, landPos, YELLOW_POLAR_RADIUS + 0.4);
            ModSounds.play(p.level(), p.getX(), p.getY(), p.getZ(),
                    ModSounds.YY_B_SKILL_YELLOW_CANYING.get(), 0.95f, 1.0f);
            p.setDeltaMovement(p.getDeltaMovement().x, -0.5, p.getDeltaMovement().z);
            p.hurtMarked = true;
        });
    }

    private static LivingEntity findLeapTarget(ServerPlayer player, double range) {
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        LivingEntity best = null;
        double bestScore = Double.MAX_VALUE;
        for (LivingEntity e : player.level().getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(range))) {
            if (e == player || !e.isAlive()) {
                continue;
            }
            double dist = e.distanceTo(player);
            if (dist > range) {
                continue;
            }
            Vec3 to = e.position().add(0, e.getBbHeight() * 0.5, 0).subtract(eye);
            double len = to.length();
            double dot = len < 1.0E-4 ? -1.0 : to.normalize().dot(look);
            double score = dist * (1.6 - 0.7 * dot);
            if (score < bestScore) {
                bestScore = score;
                best = e;
            }
        }
        return best;
    }

    private void slamAt(ServerPlayer player, SkillState state, float ratio, Vec3 center, double radius) {
        for (LivingEntity target : radiusTargets(player, center, radius)) {
            dealIce(player, state, target, ratio, true);
            spawnShouji(player, "yy_attack31bshouji", target);
        }
    }

    private void castBlueNormal(ServerPlayer player, SkillState state, int tier) {
        float mult = SkillUpgradeHelper.orbMultiplier(player, SignalOrb.BLUE);
        float spin = BLUE_SPIN_RATIO[tier - 1] * mult;
        float slam = BLUE_SLAM_RATIO[tier - 1] * mult;
        Vec3 flat = horizontalLook(player);
        double px = player.getX(), py = player.getY(), pz = player.getZ();
        float yaw = player.getYRot();

        SkillUtils.sendPgrFx(player, "yy_attack31a", px, py, pz, yaw, 0);
        SkillUtils.sendPgrFx(player, "yy_attack31adilie01", px, py, pz, yaw, 0);
        ModSounds.play(player.level(), px, py, pz, ModSounds.YY_SKILL_BLUE_1.get(), 1.0f, 1.0f);
        state.setSuperArmorTicks(BLUE_SPIN_HITS * BLUE_SPIN_INTERVAL + 10);
        for (int i = 0; i < BLUE_SPIN_HITS; i++) {
            final int idx = i;
            SkillUtils.schedule(player, i * BLUE_SPIN_INTERVAL, p -> {
                for (LivingEntity target : radiusTargets(p, p.position(), BLUE_RANGE)) {
                    markTarget(p, target);
                    dealPhys(p, state, target, spin, true);
                    spawnShouji(p, "yy_attack31ashouji01", target);
                }
                if (idx < BLUE_SPIN_HITS - 1) {
                    lunge(p, flat, 0.16, p.getDeltaMovement().y);
                }
            });
        }
        int slamTick = BLUE_SPIN_HITS * BLUE_SPIN_INTERVAL + 2;
        SkillUtils.schedule(player, slamTick, p -> {
            SkillUtils.sendPgrFx(p, "yy_attack33a", p.getX(), p.getY(), p.getZ(), p.getYRot(), 0);
            SkillUtils.sendPgrFx(p, "yy_attack31adilie02", p.getX(), p.getY(), p.getZ(), p.getYRot(), 0);
            ModSounds.play(p.level(), p.getX(), p.getY(), p.getZ(),
                    tier >= 3 ? ModSounds.YY_SKILL_BLUE_DILIE_3.get() : ModSounds.YY_SKILL_BLUE_DILIE_1.get(),
                    0.95f, 1.0f);
            for (LivingEntity target : radiusTargets(p, p.position(), BLUE_RANGE + 0.4)) {
                markTarget(p, target);
                dealPhys(p, state, target, slam, true);
                spawnShouji(p, "yy_attack31ashouji01", target);
            }
        });
    }

    private void castBluePolar(ServerPlayer player, SkillState state, int tier) {
        float mult = SkillUpgradeHelper.orbMultiplier(player, SignalOrb.BLUE);
        float perTick = BLUE_POLAR_TICK[tier - 1] * mult;
        float pull = BLUE_POLAR_PULL[tier - 1] * mult;
        Vec3 flat = horizontalLook(player);
        Vec3 origin = player.position();
        Vec3 center = origin.add(flat.scale(BLUE_POLAR_FORWARD));
        float yaw = player.getYRot();

        SkillUtils.sendPgrFx(player, tier >= 3 ? "yy_attack23b" : "yy_attack21b",
                origin.x, origin.y, origin.z, yaw, 0);
        ModSounds.play(player.level(), center.x, center.y, center.z,
                tier >= 3 ? ModSounds.YY_B_SKILL_BLUE_3.get() : ModSounds.YY_B_SKILL_BLUE_1.get(), 1.0f, 1.0f);
        state.setSuperArmorTicks(BLUE_POLAR_HITS * BLUE_POLAR_INTERVAL + 14);
        for (int i = 0; i < BLUE_POLAR_HITS; i++) {
            final int idx = i;
            SkillUtils.schedule(player, 2 + i * BLUE_POLAR_INTERVAL, p -> {
                for (LivingEntity target : radiusTargets(p, center, BLUE_POLAR_RADIUS)) {
                    markTarget(p, target);
                    dealIce(p, state, target, perTick, true);
                    spawnShouji(p, "yy_attack21bshouji", target);
                }
            });
        }
        int pullTick = 2 + BLUE_POLAR_HITS * BLUE_POLAR_INTERVAL + 2;
        SkillUtils.schedule(player, pullTick, p -> {
            SkillUtils.sendPgrFx(p, "yy_attack21bdilie", center.x, center.y, center.z, yaw, 0);
            ModSounds.play(p.level(), center.x, center.y, center.z, ModSounds.YY_B_SKILL_BLUE_DILIE.get(), 0.95f, 1.0f);
            Vec3 playerPos = p.position();
            for (LivingEntity target : radiusTargets(p, center, BLUE_POLAR_PULL_RADIUS)) {
                markTarget(p, target);
                dealIce(p, state, target, pull, true);
                spawnShouji(p, "yy_attack21bshouji", target);

                Vec3 d = playerPos.subtract(target.position());
                d = new Vec3(d.x, 0.0, d.z);
                if (d.lengthSqr() > 1.0E-4) {
                    d = d.normalize().scale(0.55);
                    target.setDeltaMovement(d.x, 0.18, d.z);
                    target.hurtMarked = true;
                }
            }
        });
    }

    @Override
    public void onUltimateKey(ServerPlayer player, SkillState state) {
        long now = player.level().getGameTime();
        if (!state.isYayuPolar()) {

            if (now < state.getYayuPolarCooldownUntil()) {
                player.displayClientMessage(Component.translatable("message.icy_punishing.yayu_switch_cd"), true);
                return;
            }
            state.setYayuPolar(true);
            state.setYayuPolarCooldownUntil(now + POLAR_SWITCH_COOLDOWN_TICKS);
            if (state.getEnergy() >= SkillState.MAX_ENERGY) {
                state.sortGrouped();
            }
            player.invulnerableTime = Math.max(player.invulnerableTime, SWITCH_IFRAMES);
            basicStage.remove(player.getUUID());
            lastBasicTick.remove(player.getUUID());
            double px = player.getX(), py = player.getY(), pz = player.getZ();
            float yaw = player.getYRot();
            SkillUtils.sendPgrFx(player, "yy_switch", px, py, pz, yaw, 0);
            ModSounds.play(player.level(), px, py, pz, ModSounds.YY_B_SKILL_ULTIMATE_SWITCH.get(), 1.0f, 1.0f);
            SkillUtils.sync(player);
            return;
        }

        if (now < state.getYayuPolarCooldownUntil()) {
            player.displayClientMessage(Component.translatable("message.icy_punishing.yayu_switch_cd"), true);
            return;
        }
        if (state.getYayuUltPoints() <= 1) {
            player.displayClientMessage(Component.translatable("message.icy_punishing.yayu_ult_points"), true);
            return;
        }
        int points = Math.min(POLAR_ULT_POINT_CAP, state.getYayuUltPoints());
        castUlt(player, state, points, now);
        SkillUtils.sync(player);
    }

    private void castUlt(ServerPlayer player, SkillState state, int points, long now) {
        boolean maxed = points >= POLAR_ULT_POINT_CAP;
        float ratio = ULT_ICE_RATIO[points - 1] * SkillUpgradeHelper.ultMultiplier(player);
        double radius = maxed ? ULT_RADIUS_MAX : ULT_RADIUS;
        int slowTicks = maxed ? ULT_SLOW_TICKS_MAX : ULT_SLOW_TICKS;
        double px = player.getX(), py = player.getY(), pz = player.getZ();
        float yaw = player.getYRot();

        Vec3 flat = horizontalLook(player);
        Vec3 slamGoal = new Vec3(px + flat.x * ULT_SLAM_DISTANCE, py, pz + flat.z * ULT_SLAM_DISTANCE);
        Vec3 clipped = clampDash(player, new Vec3(px, py, pz), slamGoal);
        final double ix = clipped.x, iy = py, iz = clipped.z;
        state.setYayuPolarCooldownUntil(now + POLAR_SWITCH_COOLDOWN_TICKS);
        state.setSuperArmorTicks(ULT_LOCK_TICKS + ULT_CHARGE_TICKS);
        player.invulnerableTime = Math.max(player.invulnerableTime, ULT_CHARGE_TICKS + 4);

        SkillUtils.sendPgrFx(player, "yy_attack51b", ix, iy, iz, yaw, 0);
        SkillUtils.sendPgrFx(player, "yy_attack51pingmu", ix, iy, iz, yaw, 0);
        if (maxed) {

            SkillUtils.sendPgrFx(player, "yy_attack31bstart", ix, iy, iz, yaw, 0);
        }
        ModSounds.play(player.level(), ix, iy, iz, ModSounds.YY_B_SKILL_ULTIMATE_1.get(),
                1.0f, maxed ? 0.85f : 1.0f);
        SkillUtils.schedule(player, 12, p -> ModSounds.play(p.level(), ix, iy, iz,
                ModSounds.YY_B_SKILL_ULTIMATE_1_FLY.get(), 0.9f, 1.0f));

        player.setDeltaMovement(0.0, player.getDeltaMovement().y, 0.0);
        for (int t = 1; t <= ULT_CHARGE_TICKS; t++) {
            SkillUtils.schedule(player, t, p -> {
                p.setDeltaMovement(0.0, Math.min(0.0, p.getDeltaMovement().y), 0.0);
                p.hurtMarked = true;
            });
        }
        SkillUtils.schedule(player, ULT_CHARGE_TICKS, p -> {
            double sx = ix, sy = iy, sz = iz;
            float syaw = yaw;
            SkillUtils.sendPgrFx(p, "yy_attack52b", sx, sy, sz, syaw, 0);
            SkillUtils.sendPgrFx(p, "yy_attack31bdilie01", sx, sy, sz, syaw, 0);
            SkillUtils.sendPgrFx(p, "yy_attack31b", sx, sy, sz, syaw, 0);
            if (maxed) {

                SkillUtils.sendPgrFx(p, "yy_attack33bdilie01", sx, sy, sz, syaw, 0);
                SkillUtils.sendPgrFx(p, "yy_attack31baoqia", sx, sy, sz, syaw, 0);
                SkillUtils.schedule(p, 3, q -> {
                    SkillUtils.sendPgrFx(q, "yy_attack52b", sx, sy, sz, syaw, 0);
                    SkillUtils.sendPgrFx(q, "yy_attack33bdilie01", sx, sy, sz, syaw, 0);
                });
            }
            ModSounds.play(p.level(), sx, sy, sz, ModSounds.YY_B_SKILL_ULTIMATE_2.get(),
                    1.0f, maxed ? 0.85f : 1.0f);

            Vec3 impact = new Vec3(ix, iy, iz);
            for (LivingEntity target : radiusTargets(p, impact, radius)) {
                dealIce(p, state, target, ratio, false);
                spawnShouji(p, "yy_attack31bshouji", target);
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, slowTicks, 2));
            }
            SkillUtils.schedule(p, 2, q -> ModSounds.play(q.level(), q.getX(), q.getY(), q.getZ(),
                    ModSounds.YY_B_SKILL_ULTIMATE_2_DILIE.get(), 0.9f, 1.0f));

            state.setYayuPolar(false);
            state.setEnergy(0);
            state.setYayuUltPoints(0);
            state.setYayuPolarCooldownUntil(p.level().getGameTime() + POLAR_SWITCH_COOLDOWN_TICKS);
            basicStage.remove(p.getUUID());
            lastBasicTick.remove(p.getUUID());
            SkillUtils.sync(p);
        });
    }

    private void exitPolar(ServerPlayer player, SkillState state) {
        state.setYayuPolar(false);
        if (state.getYayuUltPoints() > NORMAL_ULT_POINT_CAP) {
            state.setYayuUltPoints(NORMAL_ULT_POINT_CAP);
        }
        basicStage.remove(player.getUUID());
        lastBasicTick.remove(player.getUUID());
    }

    @Override
    public void onMeleeHit(ServerPlayer player, LivingEntity target, float dealtDamage, SkillState state) {
        long gameTime = player.level().getGameTime();
        state.setLastCombatGameTime(gameTime);
        boolean polar = state.isYayuPolar();
        if (state.isCombatMode()) {
            if (!polar) {
                state.addEnergy(ENERGY_PER_HIT);
            }
            state.addOrb(SignalOrb.random(player.getRandom()));
        }

        UUID id = player.getUUID();
        Long last = lastBasicTick.get(id);
        int stage = 1;
        if (last != null && gameTime - last <= COMBO_WINDOW) {
            stage = basicStage.getOrDefault(id, 0) + 1;
            if (stage > NORMAL_STAGES) {
                stage = 1;
            }
        }
        basicStage.put(id, stage);
        lastBasicTick.put(id, gameTime);

        castBasicStage(player, state, target, stage, polar);
        SkillUtils.sync(player);
    }

    private void castBasicStage(ServerPlayer player, SkillState state, LivingEntity target, int stage, boolean polar) {
        Vec3 tc = target.position().add(0, target.getBbHeight() * 0.5, 0);
        double px = player.getX(), py = player.getY(), pz = player.getZ();
        float yaw = player.getYRot();
        String shouji;
        if (polar) {
            dealPhys(player, state, target, POLAR_PHYS_RATIO[stage - 1], false);
            dealIce(player, state, target, POLAR_ICE_RATIO[stage - 1], false);
            switch (stage) {
                case 1 -> {
                    SkillUtils.sendPgrFx(player, "yy_attack01b", px, py, pz, yaw, 0);
                    shouji = "yy_attack01bshouji";
                }
                case 2 -> {
                    SkillUtils.sendPgrFx(player, "yy_attack02b", px, py, pz, yaw, 0);
                    shouji = "yy_attack02bshouji";
                }
                case 3 -> {
                    SkillUtils.sendPgrFx(player, "yy_attack03b", px, py, pz, yaw, 0);
                    SkillUtils.sendPgrFx(player, "yy_attack03blifu", px, py, pz, yaw, 0);
                    shouji = "yy_attack03bshouji";
                }
                case 4 -> {
                    SkillUtils.sendPgrFx(player, "yy_attack04b", px, py, pz, yaw, 0);
                    shouji = "yy_attack04bshouji01";
                }
                default -> {
                    SkillUtils.sendPgrFx(player, "yy_attack05b", px, py, pz, yaw, 0);
                    SkillUtils.schedule(player, 2, p -> {
                        SkillUtils.sendPgrFx(p, "yy_attack05bdilie02", p.getX(), p.getY(), p.getZ(), p.getYRot(), 0);
                        ModSounds.play(p.level(), p.getX(), p.getY(), p.getZ(),
                                ModSounds.YY_B_ATK_NM_5_2.get(), 0.9f, 1.0f);
                    });
                    shouji = "yy_attack05bshouji01";
                }
            }
            ModSounds.play(player.level(), px, py, pz, polarNml(stage), 1.0f, 1.0f);
        } else {
            dealPhys(player, state, target, NORMAL_PHYS_RATIO[stage - 1], false);
            switch (stage) {
                case 1 -> {
                    SkillUtils.sendPgrFx(player, "yy_attack01a", px, py, pz, yaw, 0);
                    shouji = "yy_attack01ashouji";
                }
                case 2 -> {
                    SkillUtils.sendPgrFx(player, "yy_attack02a", px, py, pz, yaw, 0);
                    shouji = "yy_attack02ashouji";
                }
                case 3 -> {
                    SkillUtils.sendPgrFx(player, "yy_attack03a", px, py, pz, yaw, 0);
                    shouji = "yy_attack03ashouji";
                }
                case 4 -> {
                    SkillUtils.sendPgrFx(player, "yy_attack04a", px, py, pz, yaw, 0);
                    shouji = "yy_attack04ashouji01";
                }
                default -> {
                    SkillUtils.sendPgrFx(player, "yy_attack05a", px, py, pz, yaw, 0);
                    SkillUtils.schedule(player, 2, p -> SkillUtils.sendPgrFx(p, "yy_attack05a02",
                            p.getX(), p.getY(), p.getZ(), p.getYRot(), 0));
                    shouji = "yy_attack05ashouji01";
                }
            }
            ModSounds.play(player.level(), px, py, pz, ModSounds.yyNml(stage), 1.0f, 1.0f);
        }
        SkillUtils.sendPgrFx(player, shouji, tc.x, tc.y, tc.z, target.getYRot(), 0);
    }

    private static SoundEvent polarNml(int stage) {
        return switch (Math.max(1, Math.min(5, stage))) {
            case 1 -> ModSounds.YY_B_ATK_NM_1.get();
            case 2 -> ModSounds.YY_B_ATK_NM_2.get();
            case 3 -> ModSounds.YY_B_ATK_NM_3.get();
            case 4 -> ModSounds.YY_B_ATK_NM_4.get();
            default -> ModSounds.YY_B_ATK_NM_5_1.get();
        };
    }

    @Override
    public void onDodgeKey(ServerPlayer player, SkillState state) {
        long now = player.level().getGameTime();
        if (now - state.getLastDodgeGameTime() < DODGE_COOLDOWN) {
            return;
        }
        state.setLastDodgeGameTime(now);
        state.setDodgeCooldownTicks((int) DODGE_COOLDOWN);
        boolean polar = state.isYayuPolar();
        com.icylib.dodge.DodgeSystem.activate(player, PERFECT_DODGE_WINDOW, (p, src) -> {
            SkillState st = SkillUtils.state(p);
            castQte(p, st, st.isYayuPolar());
            for (int i = 0; i < PERFECT_DODGE_ORB_REWARD; i++) {
                st.addOrb(SignalOrb.random(p.getRandom()));
            }
            ModSounds.play(p.level(), p.getX(), p.getY(), p.getZ(),
                    st.isYayuPolar() ? ModSounds.YY_B_ACT_FLASH_1.get() : ModSounds.YY_ACT_FLASH_1.get(), 0.9f, 1.0f);
            SkillUtils.sync(p);
        });
        Vec3 look = player.getLookAngle();
        double x = look.x, z = look.z;
        double len = Math.sqrt(x * x + z * z);
        if (len < 1.0E-4) {
            x = 0.0;
            z = -1.0;
            len = 1.0;
        }
        player.setDeltaMovement(x / len * DODGE_SPEED, Math.max(player.getDeltaMovement().y, 0.15),
                z / len * DODGE_SPEED);
        player.hurtMarked = true;
        player.invulnerableTime = DODGE_IFRAMES;
        ModSounds.play(player.level(), player.getX(), player.getY(), player.getZ(),
                polar ? ModSounds.YY_B_ACT_FLASH_2.get() : ModSounds.YY_ACT_FLASH_2.get(), 0.8f, 1.0f);
        SkillUtils.sync(player);
    }

    private void castQte(ServerPlayer player, SkillState state, boolean polar) {
        double px = player.getX(), py = player.getY(), pz = player.getZ();
        float yaw = player.getYRot();
        SkillUtils.sendPgrFx(player, "yy_qte", px, py, pz, yaw, 0);
        ModSounds.play(player.level(), px, py, pz, ModSounds.YY_B_ATK_QTE.get(), 1.0f, 1.0f);
        for (int i = 0; i < 2; i++) {
            SkillUtils.schedule(player, i * 6, p -> {
                for (LivingEntity target : radiusTargets(p, p.position(), QTE_RADIUS)) {
                    dealPhys(p, state, target, QTE_PHYS_RATIO / 2.0f, false);
                    dealIce(p, state, target, QTE_ICE_RATIO / 2.0f, false);
                    spawnShouji(p, "yy_attack31bshouji", target);
                }
            });
        }
    }

    @Override
    public void onPlayerTick(ServerPlayer player, SkillState state) {
        boolean dirty = false;
        UUID id = player.getUUID();
        long now = player.level().getGameTime();

        if (state.isCombatMode() && !state.isYayuDeployInit()) {
            state.setYayuDeployInit(true);
            if (SkillUtils.ascension(player) >= 2) {
                state.setEnergy(SkillState.MAX_ENERGY);
                state.setYayuUltPoints(NORMAL_ULT_POINT_CAP);
            }
            dirty = true;
        } else if (!state.isCombatMode() && state.isYayuDeployInit()) {
            state.setYayuDeployInit(false);
            dirty = true;
        }

        if (state.isYayuPolar() && state.getEnergy() > 0 && now % POLAR_DRAIN_INTERVAL == 0) {
            state.setEnergy(state.getEnergy() - 1);
            dirty = true;
        }

        if (!state.isCombatMode() && state.isYayuPolar()) {
            exitPolar(player, state);
            dirty = true;
        }

        if (state.getYayuIceBuffTicks() > 0) {
            state.setYayuIceBuffTicks(state.getYayuIceBuffTicks() - 1);
            if (state.getYayuIceBuffTicks() == 0) {
                dirty = true;
            }
        }
        if (state.getDodgeCooldownTicks() > 0) {
            state.setDodgeCooldownTicks(state.getDodgeCooldownTicks() - 1);
        }
        if (state.getSuperArmorTicks() > 0) {
            state.setSuperArmorTicks(state.getSuperArmorTicks() - 1);
        }

        MarkData mark = MARKS.get(id);
        if (mark != null && now > mark.expireTick()) {
            MARKS.remove(id);
        }

        if (dirty || now % 5 == 0) {
            SkillUtils.sync(player);
        }
    }

    @Override
    public void onUnequip(ServerPlayer player, SkillState state) {
        UUID id = player.getUUID();
        basicStage.remove(id);
        lastBasicTick.remove(id);
        MARKS.remove(id);
        SkillUtils.clearScheduled(player);
        state.setYayuPolar(false);
        state.setYayuUltPoints(0);
        state.setYayuPolarCooldownUntil(SkillState.NO_TIME);
        state.setYayuIceBuffTicks(0);
        state.setYayuDeployInit(false);
    }

    private static boolean coreActive(ServerPlayer player, SkillState state) {
        return state.isYayuPolar() && state.getEnergy() > 0;
    }

    private static float damageMultiplier(ServerPlayer player, SkillState state, boolean orbSkill, boolean ice) {
        float mult = 1.0f;
        if (state.getYayuIceBuffTicks() > 0) {
            mult *= 1.0f + WEAPON_TRIPLE_BONUS;
        }
        if (ice) {
            mult *= 1.0f + WEAPON_ICE_BONUS;
            if (coreActive(player, state)) {
                mult *= 1.0f + CORE_ICE_BONUS;
                if (SkillUtils.ascension(player) >= 3) {
                    mult *= 1.0f + SSSP_CORE_ICE_BONUS;
                }
            }
        }
        if (orbSkill && coreActive(player, state) && SkillUtils.ascension(player) >= 2) {
            mult *= 1.0f + SSS_POLAR_ORB_BONUS;
        }
        return mult;
    }

    private static float markBonus(ServerPlayer player, LivingEntity target) {
        UUID id = player.getUUID();
        MarkData mark = MARKS.get(id);
        if (mark == null) {
            return 1.0f;
        }
        if (player.level().getGameTime() > mark.expireTick()) {
            MARKS.remove(id);
            return 1.0f;
        }
        return mark.targetId() == target.getId() ? 1.0f + SS_MARK_BONUS : 1.0f;
    }

    private static void markTarget(ServerPlayer player, LivingEntity target) {
        if (SkillUtils.ascension(player) < 1) {
            return;
        }
        MARKS.put(player.getUUID(), new MarkData(target.getId(),
                player.level().getGameTime() + SS_MARK_DURATION));
    }

    private static void dealPhys(ServerPlayer player, SkillState state, LivingEntity target, float ratio,
                                 boolean orbSkill) {
        float actual = ratio * damageMultiplier(player, state, orbSkill, false) * markBonus(player, target);
        SkillCombatHandler.dealBonusPhysical(player, target, actual);
    }

    private static void dealIce(ServerPlayer player, SkillState state, LivingEntity target, float ratio,
                                boolean orbSkill) {
        float actual = ratio * damageMultiplier(player, state, orbSkill, true) * markBonus(player, target);
        SkillCombatHandler.dealBonusIce(player, target, actual);
    }

    private static Vec3 horizontalLook(ServerPlayer player) {
        Vec3 look = player.getLookAngle();
        Vec3 flat = new Vec3(look.x, 0.0, look.z);
        return flat.lengthSqr() < 1.0E-6 ? new Vec3(0.0, 0.0, 1.0) : flat.normalize();
    }

    private static void lunge(ServerPlayer player, Vec3 dir, double speed, double up) {
        player.setDeltaMovement(dir.x * speed, up, dir.z * speed);
        player.hurtMarked = true;
    }

    private static void moveAlong(ServerPlayer player, Vec3 from, Vec3 to, int startTick, int endTick) {
        if (from.distanceToSqr(to) < 1.0E-4) {
            return;
        }
        int span = Math.max(1, endTick - startTick);
        for (int t = 1; t <= span; t++) {
            final float frac = t / (float) span;
            SkillUtils.schedule(player, startTick + t, p -> {
                Vec3 want = from.add(to.subtract(from).scale(frac));
                if (want.distanceToSqr(p.position()) > 1.0E-4) {
                    p.teleportTo(want.x, want.y, want.z);
                    p.setDeltaMovement(0.0, 0.0, 0.0);
                    p.hurtMarked = true;
                }
            });
        }
    }

    private static Vec3 clampDash(ServerPlayer player, Vec3 from, Vec3 goal) {
        Vec3 delta = goal.subtract(from);
        if (delta.lengthSqr() < 1.0E-6) {
            return from;
        }
        var clip = player.level().clip(new net.minecraft.world.level.ClipContext(
                from.add(0, 0.9, 0), goal.add(0, 0.9, 0),
                net.minecraft.world.level.ClipContext.Block.COLLIDER,
                net.minecraft.world.level.ClipContext.Fluid.NONE, player));
        if (clip.getType() != net.minecraft.world.phys.HitResult.Type.MISS) {
            Vec3 hit = clip.getLocation().subtract(0, 0.9, 0);
            Vec3 back = hit.subtract(delta.normalize().scale(0.7));
            double along = back.subtract(from).dot(delta.normalize());
            if (along <= 0.2) {
                return from;
            }
            return from.add(delta.normalize().scale(Math.min(along, delta.length())));
        }
        return goal;
    }

    private static void spawnShouji(ServerPlayer player, String fxId, LivingEntity target) {
        Vec3 tc = target.position().add(0, target.getBbHeight() * 0.5, 0);
        SkillUtils.sendPgrFx(player, fxId, tc.x, tc.y, tc.z, target.getYRot(), 0);
    }

    private static List<LivingEntity> radiusTargets(ServerPlayer player, Vec3 center, double radius) {
        double r = radius + 0.6;
        AABB box = new AABB(center.x - r, center.y - radius - 0.5, center.z - r,
                center.x + r, center.y + radius + 0.5, center.z + r);
        List<LivingEntity> result = new ArrayList<>();
        for (LivingEntity e : player.level().getEntitiesOfClass(LivingEntity.class, box)) {
            if (e == player || !e.isAlive()) {
                continue;
            }
            if (e.getY() + e.getBbHeight() < center.y - radius || e.getY() > center.y + radius) {
                continue;
            }
            double dx = e.getX() - center.x;
            double dz = e.getZ() - center.z;
            double rr = radius + e.getBbWidth() * 0.5;
            if (dx * dx + dz * dz <= rr * rr) {
                result.add(e);
            }
        }
        return result;
    }

    private static List<LivingEntity> corridorTargets(ServerPlayer player, Vec3 origin, Vec3 flat,
                                                      double range, double halfWidth) {
        double pad = range + halfWidth + 1.0;
        AABB box = new AABB(origin.x - pad, origin.y - halfWidth - 1.0, origin.z - pad,
                origin.x + pad, origin.y + halfWidth + 4.0, origin.z + pad);
        Vec3 a = origin.add(0.0, 0.9, 0.0);
        Vec3 b = origin.add(flat.scale(range)).add(0.0, 0.9, 0.0);
        Vec3 seg = b.subtract(a);
        double len2 = seg.lengthSqr();
        List<LivingEntity> result = new ArrayList<>();
        for (LivingEntity e : player.level().getEntitiesOfClass(LivingEntity.class, box)) {
            if (e == player || !e.isAlive()) {
                continue;
            }
            Vec3 c = e.position().add(0, e.getBbHeight() * 0.5, 0);
            double t = len2 < 1.0E-6 ? 0.0 : Math.max(0.0, Math.min(1.0, c.subtract(a).dot(seg) / len2));
            Vec3 axis = a.add(seg.scale(t));
            double dx = Math.max(0.0, Math.abs(c.x - axis.x) - e.getBbWidth() * 0.5);
            double dy = Math.max(0.0, Math.abs(c.y - axis.y) - e.getBbHeight() * 0.5);
            double dz = Math.max(0.0, Math.abs(c.z - axis.z) - e.getBbWidth() * 0.5);
            if (dx * dx + dy * dy + dz * dz <= halfWidth * halfWidth) {
                result.add(e);
            }
        }
        return result;
    }
}
