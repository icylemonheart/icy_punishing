package com.icypunishing.skill.hongying;

import com.icypunishing.event.SkillCombatHandler;
import com.icypunishing.skill.CharacterSkillSet;
import com.icypunishing.skill.SignalOrb;
import com.icypunishing.skill.SkillState;
import com.icypunishing.skill.SkillUpgradeHelper;
import com.icypunishing.skill.SkillUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import com.icypunishing.registry.ModSounds;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class HongyingSkillSet implements CharacterSkillSet {

    static final float[] RED_RATIO = {0.25f, 0.50f, 0.75f};
    static final float RED_TRIPLE_EXTRA = 0.75f;

    static final double[][] RED_WAYPOINTS = {{-2.34, 2.46}, {-1.51, 4.32}, {2.79, 2.91}};

    static final int[] RED_HIT_TICKS = {4, 8, 13};
    static final int RED_SUPER_ARMOR_TICKS = 16;
    static final int SWORD_SUPER_ARMOR_TICKS = 14;

    static final float[] YELLOW_RATIO = {2.50f, 5.00f, 7.50f};

    static final double YELLOW_DASH_DIST = 5.65;
    static final int YELLOW_HIT_TICK = 8;
    static final double YELLOW_PATH_RADIUS = 1.6;

    static final double YELLOW_END_RADIUS = 3.5;

    static final float[] BLUE_SPEED = {0.20f, 0.30f, 0.50f};
    static final int BLUE_DURATION = 100;
    static final int BLUE_DURATION_UPGRADED = 200;
    static final float[] ENHANCE_EXTRA = {0.04f, 0.08f, 0.12f};
    static final float[] ENHANCE_SWORD_EXTRA = {0.08f, 0.16f, 0.24f};

    static final float SWORD_ORB_RATIO = 3.40f;

    static final int SWORD_HIT_TICK = 4;
    static final float SWORD_FLY_TIME = 0.9f;
    static final int SWORD_BANDS = 4;
    static final double SWORD_BAND_LEN = 3.0;
    static final double SWORD_PATH_RADIUS = 1.6;

    static final int ENERGY_PER_ORB = 8;
    static final int ENERGY_PER_HIT = 2;

    static final int ULT_COST = 85;
    static final float ULT_SLASH_RATIO = 2.50f;
    static final float ULT_FINISH_RATIO = 11.00f;

    static final float ULT_VISUAL_SCALE = 1.7f;
    static final double ULT_CUT_RADIUS = 7.0;
    static final double ULT_FINISH_RADIUS = 9.5;

    static final double QIANZHAN_BURST_RANGE = 14.0;

    private static int ultFxFollowId() {
        return com.icypunishing.client.pgrfx.PgrFxInstance.FOLLOW_SCALE_BASE + Math.round(ULT_VISUAL_SCALE * 100f);
    }

    static final int ULT_LOCK_TICKS = UltTimeline.END_TICK + 4;

    static final int AURA_DURATION = 100;
    static final int AURA_DURATION_UPGRADED = 200;
    static final int BLUE_TRIPLE_WINDOW = 160;
    static final int MAX_SWORD_STACKS = 2;

    static final float CRIMSON_BONUS = 0.10f;
    static final int CRIMSON_DURATION = 80;
    static final int CRIMSON_DURATION_UPGRADED = 160;
    static final float SSS_EXTRA_BONUS = 1.05f;
    static final float SSS_PLUS_BLUE_BONUS = 0.20f;
    static final float SSS_PLUS_BLUE_BONUS_UPGRADED = 0.30f;

    static final int ORB_BUFF_MAX = 10;
    static final float ORB_BUFF_BONUS = 0.02f;
    static final int ORB_BUFF_DURATION = 100;
    static final int AURA_ORB_COOLDOWN = 200;

    static final int LEAP_RUSH = 1;
    static final int LEAP_BLUE_DURATION = 9;
    static final int LEAP_RUSH_UPGRADE = 18;
    static final int LEAP_NAITO = 19;
    static final int LEAP_AURA_ENERGY = 27;
    static final int LEAP_NAITO_UPGRADE = 36;
    static final int LEAP_ULT_SWORD = 37;
    static final int LEAP_ULT_SWORD_UPGRADE = 45;
    static final int LEAP_BACKLINE_UPGRADE = 54;
    static final float RUSH_RATIO = 3.00f;
    static final float NAITO_RATIO = 6.00f;
    static final float ULT_SWORD_RATIO = 3.50f;
    static final float ULT_SWORD_EXTRA = 0.50f;
    static final float ULT_SWORD_EXTRA_UPGRADED = 1.00f;
    static final int LEAP_AURA_ENERGY_VALUE = 15;
    static final int LEAP_DEPLOY_ENERGY = 35;

    static final double RUSH_DASH_DIST = 3.2;
    static final int RUSH_HIT_TICK = 10;

    static final int NAITO_HIT_TICK = 9;

    static final int HOLD_MIN_TICKS = 10;
    static final int HOLD_NAITO_WINDOW = 12;
    static final int ULT_SWORD_WINDOW = 200;

    static final int QIANZHAN_FX_TICK = UltTimeline.FINISH_TICK;
    static final int QIANZHAN_BURST_HIT_TICK = UltTimeline.FINISH_TICK + 33;

    static final int ULT_SWORD_LOCK_TICKS = 118;

    static final int AURA_BACKSTEP_DELAY = 14;
    static final double AURA_BACKSTEP_DIST = 3.2;

    static final long DODGE_COOLDOWN = 10L;
    static final int PERFECT_DODGE_WINDOW = 10;
    static final int PERFECT_DODGE_ORB_REWARD = 2;
    static final float DODGE_SPEED = 1.15f;
    static final int DODGE_IFRAMES = 12;

    static final int COMBO_WINDOW = 30;

    private static final net.minecraft.resources.ResourceLocation ENHANCE_SPEED_ID =
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("icy_punishing", "hongying_enhance_speed");

    private static final Map<UUID, Long> HOLD_START = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> NAITO_READY = new ConcurrentHashMap<>();
    private static final Set<UUID> HOLD_FIRED = ConcurrentHashMap.newKeySet();

    private static final Map<UUID, Long> ULT_START = new ConcurrentHashMap<>();

    private static final Set<UUID> QIANZHAN_ACTIVE = ConcurrentHashMap.newKeySet();

    private final Map<UUID, Integer> basicStage = new ConcurrentHashMap<>();
    private final Map<UUID, Long> lastBasicTick = new ConcurrentHashMap<>();

    @Override
    public String getModelId() {
        return "hongying";
    }

    @Override
    public int ultimateEnergyCost() {
        return ULT_COST;
    }

    private static net.minecraft.resources.ResourceLocation speedId() {
        return ENHANCE_SPEED_ID;
    }

    @Override
    public void onOrbConsumeKey(ServerPlayer player, int orbIndex, SkillState state) {
        SignalOrb color = state.orbAt(orbIndex);
        if (color == null) {
            return;
        }

        int consumed = color == SignalOrb.SWORD ? state.consumeOne(orbIndex) : state.consumeAt(orbIndex);
        if (consumed <= 0) {
            return;
        }
        int tier = Math.min(consumed, 3);
        state.addEnergy(consumed * ENERGY_PER_ORB);

        state.setOrbBuffStacks(Math.min(ORB_BUFF_MAX, state.getOrbBuffStacks() + consumed));
        state.setOrbBuffTicks(ORB_BUFF_DURATION);

        boolean enterAura = tier >= 3 && state.getBlueTripleTicks() > 0;
        if (color == SignalOrb.BLUE && tier >= 3) {
            state.setBlueTripleTicks(BLUE_TRIPLE_WINDOW);
        }
        if (enterAura) {
            enterSwordAura(player, state);
        }

        switch (color) {
            case RED -> castRed(player, state, tier);
            case YELLOW -> castYellow(player, state, tier);
            case BLUE -> castBlue(player, state, tier);
            case SWORD -> castSwordOrb(player, state);
        }
        SkillUtils.sync(player);
    }

    @Override
    public void onDodgeKey(ServerPlayer player, SkillState state) {
        long now = player.level().getGameTime();
        if (now - state.getLastDodgeGameTime() < DODGE_COOLDOWN) {
            return;
        }
        state.setLastDodgeGameTime(now);
        state.setDodgeCooldownTicks((int) DODGE_COOLDOWN);
        boolean aura = state.getSwordAuraTicks() > 0;
        com.icylib.dodge.DodgeSystem.activate(player, PERFECT_DODGE_WINDOW, (p, src) -> {
            SkillState st = SkillUtils.state(p);
            for (int i = 0; i < PERFECT_DODGE_ORB_REWARD; i++) {
                st.addOrb(aura ? SignalOrb.SWORD : SignalOrb.random(p.getRandom()));
            }
            ModSounds.play(p.level(), p.getX(), p.getY(), p.getZ(), ModSounds.HY_ACT_FLASH1.get(), 0.9f, 1.0f);
            SkillUtils.sendPgrFx(p, "r3_attackglow", p.getX(), p.getY(), p.getZ(), p.getYRot(), -p.getId());
            castQte(p, st);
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
                ModSounds.HY_ACT_FLASH2.get(), 0.8f, 1.0f);
        SkillUtils.sync(player);
    }

    private void castQte(ServerPlayer player, SkillState state) {
        Vec3 center = player.position();
        float yaw = player.getYRot();
        double px = center.x, py = center.y, pz = center.z;
        SkillUtils.sendPgrFx(player, "r3_qte", px, py, pz, yaw, 0);
        ModSounds.play(player.level(), px, py, pz, ModSounds.HY_QTE.get(), 1.0f, 1.0f);
        int[] hitTicks = {5, 10, 18, 23, 26, 32, 38, 42};
        final float per = 6.00f / hitTicks.length;
        for (int i = 0; i < hitTicks.length; i++) {
            final int idx = i;
            SkillUtils.schedule(player, hitTicks[i], p -> {
                boolean finisher = idx == hitTicks.length - 1;
                if (finisher) {
                    SkillUtils.sendPgrFx(p, "r3_qtedilie", px, py, pz, yaw, 0);
                    ModSounds.play(p.level(), px, py, pz, ModSounds.HY_QTE_DILIE.get(), 0.95f, 1.0f);
                }
                for (LivingEntity target : qteAreaTargets(p, center, 4.8, idx)) {
                    SkillCombatHandler.dealBonusPhysical(p, target, per);

                    Vec3 cur = target.getDeltaMovement();
                    target.setDeltaMovement(cur.x * 0.5, Math.max(cur.y, 0.28 + idx * 0.03), cur.z * 0.5);
                    target.hurtMarked = true;
                    Vec3 tc = target.position().add(0, target.getBbHeight() * 0.5, 0);
                    SkillUtils.sendPgrFx(p, "r3_qteshouji01", tc.x, tc.y, tc.z, target.getYRot(), 0);
                    ModSounds.play(p.level(), tc.x, tc.y, tc.z, ModSounds.HY_IMP_QTE.get(), 0.7f, 1.0f);
                }
            });
        }
    }

    private static List<LivingEntity> qteAreaTargets(ServerPlayer player, Vec3 center, double radius, int hitIndex) {
        double lift = hitIndex * 0.12;
        double bottom = center.y - radius;
        double top = center.y + radius + lift;
        AABB box = new AABB(center.x - radius - 0.6, bottom - 0.5, center.z - radius - 0.6,
                center.x + radius + 0.6, top + 0.5, center.z + radius + 0.6);
        List<LivingEntity> result = new ArrayList<>();
        for (LivingEntity e : player.level().getEntitiesOfClass(LivingEntity.class, box)) {
            if (e == player || !e.isAlive()) {
                continue;
            }
            if (e.getY() + e.getBbHeight() < bottom || e.getY() > top) {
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

    @Override
    public void onUltimateKey(ServerPlayer player, SkillState state) {
        if (state.getEnergy() < ULT_COST) {
            player.displayClientMessage(Component.translatable("message.icy_punishing.ult_not_ready"), true);
            return;
        }
        state.setEnergy(state.getEnergy() - ULT_COST);
        int leap = SkillUtils.leap(player);

        if (state.getSwordAuraTicks() > 0 && leap >= LEAP_ULT_SWORD) {
            state.setUltSwordTicks(ULT_SWORD_WINDOW);
        }

        double fx = player.getX(), fy = player.getY(), fz = player.getZ();
        float yaw = player.getYRot();

        state.startUltLock(ULT_LOCK_TICKS, fx, fy, fz);
        player.setDeltaMovement(Vec3.ZERO);
        player.hurtMarked = true;
        SkillUtils.sendUltStart(player, "r3:Attack51");
        ULT_START.put(player.getUUID(), player.level().getGameTime());

        SkillUtils.sendPgrFx(player, "r3_attack51", fx, fy, fz, yaw, ultFxFollowId());
        SkillUtils.sendPgrFx(player, "r3_attack51wuqi", fx, fy, fz, yaw, -player.getId());

        ModSounds.play(player.level(), fx, fy, fz, ModSounds.HY_ULT.get(), 1.0f, 1.0f);
        ModSounds.play(player.level(), fx, fy, fz, ModSounds.HY_ULT_BUFF.get(), 0.65f, 1.0f);
        SkillUtils.schedule(player, UltTimeline.SLASH_TICKS[0], p -> ModSounds.play(p.level(),
                p.getX(), p.getY(), p.getZ(), ModSounds.HY_ULT_WEAPON.get(), 0.95f, 1.0f));

        for (int i = 0; i < UltTimeline.SLASH_TICKS.length; i++) {
            final int index = i;
            SkillUtils.schedule(player, UltTimeline.SLASH_TICKS[i], p -> fireUltSlash(p, index));
        }

        SkillUtils.schedule(player, UltTimeline.FINISH_TICK, p -> {
            for (LivingEntity target : radiusTargets(p, ULT_FINISH_RADIUS)) {
                SkillCombatHandler.dealBonusPhysical(p, target,
                        ULT_FINISH_RATIO * SkillUpgradeHelper.ultMultiplier(p));
                spawnUltShouji(p, target, 2);
                Vec3 push = target.position().subtract(p.position()).normalize().scale(0.8);
                target.setDeltaMovement(push.x, 0.55, push.z);
                target.hurtMarked = true;
            }
            ModSounds.play(p.level(), p.getX(), p.getY(), p.getZ(), ModSounds.HY_ULT_HIT2.get(), 1.25f, 1.0f);
        });

        SkillUtils.schedule(player, UltTimeline.END_TICK, p -> {

            if (!QIANZHAN_ACTIVE.contains(p.getUUID())) {
                SkillUtils.state(p).clearUltLock();
            }
        });
        SkillUtils.sync(player);
    }

    private void fireUltSlash(ServerPlayer player, int index) {
        float ratio = ULT_SLASH_RATIO * SkillUpgradeHelper.ultMultiplier(player);
        for (LivingEntity target : radiusTargets(player, ULT_CUT_RADIUS)) {
            SkillCombatHandler.dealBonusPhysical(player, target, ratio);
            spawnUltShouji(player, target, index);
        }
        ModSounds.play(player.level(), player.getX(), player.getY(), player.getZ(),
                ModSounds.HY_ULT_HIT1.get(), 0.85f, 1.0f + index * 0.03f);
    }

    private static List<LivingEntity> radiusTargets(ServerPlayer player, double radius) {
        double r = radius + 0.6;
        Vec3 c0 = player.position();
        AABB box = new AABB(c0.x - r, c0.y - radius - 0.5, c0.z - r,
                c0.x + r, c0.y + radius + 0.5, c0.z + r);
        List<LivingEntity> result = new ArrayList<>();
        for (LivingEntity e : player.level().getEntitiesOfClass(LivingEntity.class, box)) {
            if (e == player || !e.isAlive()) {
                continue;
            }

            if (e.getY() + e.getBbHeight() < c0.y - radius || e.getY() > c0.y + radius) {
                continue;
            }
            double dx = e.getX() - c0.x;
            double dz = e.getZ() - c0.z;
            double rr = radius + e.getBbWidth() * 0.5;
            if (dx * dx + dz * dz <= rr * rr) {
                result.add(e);
            }
        }
        return result;
    }

    private static void spawnUltShouji(ServerPlayer player, LivingEntity target, int index) {
        Vec3 tc = target.position().add(0, target.getBbHeight() * 0.5, 0);
        SkillUtils.sendPgrFx(player, (index & 1) == 0 ? "r3_attack51shouji01" : "r3_attack51shouji02",
                tc.x, tc.y, tc.z, target.getYRot(), 0);
    }

    @Override
    public void onMeleeHit(ServerPlayer player, LivingEntity target, float dealtDamage, SkillState state) {
        long gameTime = player.level().getGameTime();
        state.setLastCombatGameTime(gameTime);
        if (state.isCombatMode()) {
            state.addEnergy(ENERGY_PER_HIT);

            state.addOrb(state.getSwordAuraTicks() > 0
                    ? SignalOrb.SWORD
                    : SignalOrb.random(player.getRandom()));
        }
        if (state.getEnhanceTicks() > 0) {

            int tier = Math.max(1, Math.min(3, state.getEnhanceTier()));
            for (int i = 0; i < 2; i++) {
                SkillCombatHandler.dealBonusPhysical(player, target, ENHANCE_EXTRA[tier - 1]);
            }
            Vec3 tc = target.position().add(0, target.getBbHeight() * 0.5, 0);
            SkillUtils.sendPgrFx(player, "r3_attack21shouji", tc.x, tc.y, tc.z, target.getYRot(), 0);
        }

        UUID id = player.getUUID();
        Long last = lastBasicTick.get(id);
        int stage = (last != null && gameTime - last <= COMBO_WINDOW)
                ? basicStage.getOrDefault(id, 0) + 1 : 1;
        if (stage > 5) {
            stage = 1;
        }
        basicStage.put(id, stage);
        lastBasicTick.put(id, gameTime);
        castNormalStage(player, target, stage, gameTime);
        SkillUtils.sync(player);
    }

    private void castNormalStage(ServerPlayer player, LivingEntity target, int stage, long gameTime) {
        Vec3 tc = target.position().add(0, target.getBbHeight() * 0.5, 0);
        double px = player.getX(), py = player.getY(), pz = player.getZ();
        float yaw = player.getYRot();
        ModSounds.play(player.level(), px, py, pz, ModSounds.hyNml(stage), 1.0f, 1.0f);
        switch (stage) {
            case 1 -> {
                SkillUtils.sendUltStart(player, "r3:Attack01");
                SkillUtils.sendPgrFx(player, "r3_attack01", px, py, pz, yaw, 0);
                SkillUtils.sendPgrFx(player, "r3_attack01shouji01", tc.x, tc.y, tc.z, target.getYRot(), 0);
                lunge(player, horizontalLook(player), 0.22, player.getDeltaMovement().y);
            }
            case 2 -> {

                SkillUtils.sendUltStart(player, "r3:Attack02");
                SkillUtils.sendPgrFx(player, "r3_attack0201", px, py, pz, yaw, 0);
                SkillUtils.schedule(player, 3, p -> {
                    SkillUtils.sendPgrFx(p, "r3_attack0202", p.getX(), p.getY(), p.getZ(), p.getYRot(), 0);
                    bonusSectorHit(p, 3.4, 0.50f);
                });
                SkillUtils.sendPgrFx(player, (gameTime & 1L) == 0L ? "r3_attack02shouji01" : "r3_attack02shouji02",
                        tc.x, tc.y, tc.z, target.getYRot(), 0);
                lunge(player, horizontalLook(player), 0.25, player.getDeltaMovement().y);
            }
            case 3 -> {

                SkillUtils.sendUltStart(player, "r3:Attack03");
                SkillUtils.sendPgrFx(player, "r3_attack03", px, py, pz, yaw, 0);
                SkillUtils.sendPgrFx(player, "r3_attack0301dilie", px, py, pz, yaw, 0);
                int pick = (int) (Math.floorMod(gameTime, 3L)) + 1;
                SkillUtils.sendPgrFx(player, "r3_attack03shouji0" + pick, tc.x, tc.y, tc.z, target.getYRot(), 0);
                lunge(player, horizontalLook(player), 0.28, player.getDeltaMovement().y);
            }
            case 4 -> {

                SkillUtils.sendUltStart(player, "r3:Attack04");
                SkillUtils.sendPgrFx(player, "r3_attack04", px, py, pz, yaw, 0);
                SkillUtils.sendPgrFx(player, "r3_attack04shouji", tc.x, tc.y, tc.z, target.getYRot(), 0);
                lunge(player, horizontalLook(player), 0.30, player.getDeltaMovement().y);
                SkillUtils.schedule(player, 1, p -> bonusSectorHit(p, 3.4, 0.80f));
                SkillUtils.schedule(player, 3, p -> bonusSectorHit(p, 3.4, 0.80f));
                SkillUtils.schedule(player, 11, p -> bonusSectorHit(p, 3.6, 0.80f));
            }
            default -> {

                SkillUtils.sendUltStart(player, "r3:Attack05");
                SkillUtils.sendPgrFx(player, "r3_attack05", px, py, pz, yaw, 0);
                SkillUtils.sendPgrFx(player, "r3_attack05shouji0" + ((gameTime & 1L) == 0L ? 1 : 2),
                        tc.x, tc.y, tc.z, target.getYRot(), 0);
                SkillUtils.sendPgrFx(player, "r3_attack0501", tc.x, tc.y, tc.z, target.getYRot(), 0);
                thrustBehind(player, target);

                SkillUtils.schedule(player, 4, p -> bonusAreaHit(p, tc, 2.6, 0.90f));
                SkillUtils.schedule(player, 8, p -> {
                    SkillUtils.sendUltStart(p, "r3:Attack06");
                    SkillUtils.sendPgrFx(p, "r3_attack06", p.getX(), p.getY(), p.getZ(), p.getYRot(), 0);
                    ModSounds.play(p.level(), p.getX(), p.getY(), p.getZ(), ModSounds.HY_NML_6.get(), 1.0f, 1.0f);
                });
                SkillUtils.schedule(player, 15, p -> bonusAreaHit(p, tc, 2.8, 0.90f));
            }
        }
    }

    private static void bonusSectorHit(ServerPlayer player, double range, float ratio) {
        for (LivingEntity t : SkillUtils.sectorTargets(player, range, 0.35)) {
            SkillCombatHandler.dealBonusPhysical(player, t, ratio);
        }
    }

    private static void bonusAreaHit(ServerPlayer player, Vec3 center, double radius, float ratio) {
        AABB box = new AABB(center.x - radius, center.y - radius, center.z - radius,
                center.x + radius, center.y + radius, center.z + radius);
        for (LivingEntity t : player.level().getEntitiesOfClass(LivingEntity.class, box)) {
            if (t == player || !t.isAlive()) {
                continue;
            }
            if (t.position().distanceToSqr(center) <= radius * radius + 1.0) {
                SkillCombatHandler.dealBonusPhysical(player, t, ratio);
            }
        }
    }

    @Override
    public void onAttackHold(ServerPlayer player, SkillState state, boolean pressed) {
        UUID id = player.getUUID();
        long now = player.level().getGameTime();
        if (pressed) {
            HOLD_START.put(id, now);
            HOLD_FIRED.remove(id);
            NAITO_READY.remove(id);
            return;
        }
        HOLD_START.remove(id);
        boolean fired = HOLD_FIRED.remove(id);
        Long ready = NAITO_READY.remove(id);

        if (fired && ready != null
                && state.getSwordAuraTicks() > 0 && state.getSwordStacks() > 0
                && SkillUtils.leap(player) >= LEAP_NAITO) {
            castNaito(player, state, SkillUtils.leap(player));
            SkillUtils.sync(player);
        }
    }

    private boolean tickHoldActions(ServerPlayer player, SkillState state, int leap) {
        UUID id = player.getUUID();
        Long start = HOLD_START.get(id);
        if (start == null || HOLD_FIRED.contains(id)) {
            return false;
        }
        long now = player.level().getGameTime();
        if (now - start < HOLD_MIN_TICKS) {
            return false;
        }
        HOLD_FIRED.add(id);

        Long ultStart = ULT_START.get(id);
        long elapsed = ultStart != null ? now - ultStart : Long.MAX_VALUE;
        if (state.getUltSwordTicks() > 0 && state.getSwordAuraTicks() > 0
                && state.getSwordStacks() >= MAX_SWORD_STACKS && leap >= LEAP_ULT_SWORD
                && elapsed <= QIANZHAN_FX_TICK) {
            if (castQianZhan(player, state, leap, elapsed)) {
                return true;
            }
        }
        if (leap >= LEAP_RUSH && state.getSwordStacks() > 0) {
            boolean aura = state.getSwordAuraTicks() > 0;
            castRushSlash(player, state, leap);
            if (aura && leap >= LEAP_NAITO && state.getSwordStacks() > 0) {
                NAITO_READY.put(id, now + HOLD_NAITO_WINDOW);
            } else if (!aura) {

                state.addOrb(SignalOrb.random(player.getRandom()));
                state.sortGrouped();
            }
        }
        return true;
    }

    @Override
    public void onPlayerTick(ServerPlayer player, SkillState state) {
        boolean dirty = false;
        int leap = SkillUtils.leap(player);

        if (tickHoldActions(player, state, leap)) {
            dirty = true;
        }

        if (state.getSwordAuraTicks() > 0) {
            state.setSwordAuraTicks(state.getSwordAuraTicks() - 1);
            if (state.getSwordAuraTicks() == 0) {
                exitSwordAura(player, state, leap);
                dirty = true;
            }
        }
        if (state.getEnhanceTicks() > 0) {
            state.setEnhanceTicks(state.getEnhanceTicks() - 1);
            if (state.getEnhanceTicks() == 0) {
                removeSpeed(player);
                dirty = true;
            }
        }
        if (state.getCrimsonTicks() > 0) {
            state.setCrimsonTicks(state.getCrimsonTicks() - 1);
        }
        if (state.getSuperArmorTicks() > 0) {
            state.setSuperArmorTicks(state.getSuperArmorTicks() - 1);
        }
        if (state.getOrbBuffTicks() > 0) {
            state.setOrbBuffTicks(state.getOrbBuffTicks() - 1);
            if (state.getOrbBuffTicks() == 0) {
                state.setOrbBuffStacks(0);
                dirty = true;
            }
        }
        if (state.getUltSwordTicks() > 0) {
            state.setUltSwordTicks(state.getUltSwordTicks() - 1);
        }
        if (state.getBlueTripleTicks() > 0) {
            state.setBlueTripleTicks(state.getBlueTripleTicks() - 1);
        }

        if (leap >= LEAP_RUSH_UPGRADE && state.isCombatMode() && !state.isDeployEnergyGranted()) {
            state.addEnergy(LEAP_DEPLOY_ENERGY);
            state.setDeployEnergyGranted(true);
            dirty = true;
        }
        if (dirty || player.tickCount % 5 == 0) {
            SkillUtils.sync(player);
        }
    }

    @Override
    public float modifyNormalAttackDamage(ServerPlayer player, SkillState state, float damage) {
        return damage * physicalMultiplier(player, state);
    }

    @Override
    public float modifySkillDamage(ServerPlayer player, SkillState state, float damage) {
        float mult = physicalMultiplier(player, state);

        if (SkillUtils.ascension(player) >= 2) {
            mult *= SSS_EXTRA_BONUS;
        }
        return damage * mult;
    }

    @Override
    public void onUnequip(ServerPlayer player, SkillState state) {
        UUID id = player.getUUID();
        HOLD_START.remove(id);
        HOLD_FIRED.remove(id);
        NAITO_READY.remove(id);
        ULT_START.remove(id);
        QIANZHAN_ACTIVE.remove(id);
        basicStage.remove(id);
        lastBasicTick.remove(id);
        removeSpeed(player);
        state.setSwordAuraTicks(0);
        state.setSwordStacks(0);
        state.setEnhanceTicks(0);
        state.setEnhanceTier(0);
        state.setCrimsonTicks(0);
        state.setOrbBuffStacks(0);
        state.setOrbBuffTicks(0);
        state.setUltSwordTicks(0);
        state.setBlueTripleTicks(0);
        state.setDeployEnergyGranted(false);
    }

    private float physicalMultiplier(ServerPlayer player, SkillState state) {
        float mult = 1.0f + ORB_BUFF_BONUS * state.getOrbBuffStacks();
        if (state.getCrimsonTicks() > 0) {
            mult += CRIMSON_BONUS;
        }
        int asc = SkillUtils.ascension(player);
        if (asc >= 3 && state.getEnhanceTicks() > 0) {
            int leap = SkillUtils.leap(player);
            mult += leap >= LEAP_ULT_SWORD_UPGRADE ? SSS_PLUS_BLUE_BONUS_UPGRADED : SSS_PLUS_BLUE_BONUS;
        }
        return mult;
    }

    private static Vec3 horizontalLook(ServerPlayer player) {
        Vec3 look = player.getLookAngle();
        Vec3 flat = new Vec3(look.x, 0.0, look.z);
        return flat.lengthSqr() < 1.0E-6 ? new Vec3(0.0, 0.0, 1.0) : flat.normalize();
    }

    private static Vec3 rightOf(Vec3 flat) {
        return new Vec3(-flat.z, 0.0, flat.x);
    }

    private static void lunge(ServerPlayer player, Vec3 dir, double speed, double up) {
        player.setDeltaMovement(dir.x * speed, up, dir.z * speed);
        player.hurtMarked = true;
    }

    private Vec3 clampDash(ServerPlayer player, Vec3 from, Vec3 goal) {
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

    private static List<LivingEntity> pathTargets(ServerPlayer player, Vec3 from, Vec3 to,
                                                  double radius, double endRadius) {
        double pad = Math.max(radius, endRadius) + 1.0;
        double minX = Math.min(from.x, to.x) - pad, maxX = Math.max(from.x, to.x) + pad;
        double minY = Math.min(from.y, to.y) - pad, maxY = Math.max(from.y, to.y) + pad;
        double minZ = Math.min(from.z, to.z) - pad, maxZ = Math.max(from.z, to.z) + pad;
        List<LivingEntity> result = new ArrayList<>();
        Vec3 seg = to.subtract(from);
        double len2 = seg.lengthSqr();
        for (LivingEntity entity : player.level().getEntitiesOfClass(LivingEntity.class,
                new AABB(minX, minY, minZ, maxX, maxY, maxZ))) {
            if (entity == player || !entity.isAlive()) {
                continue;
            }
            Vec3 c = entity.position().add(0, entity.getBbHeight() * 0.5, 0);
            double t = len2 < 1.0E-6 ? 0.0 : Math.max(0.0, Math.min(1.0, c.subtract(from).dot(seg) / len2));
            Vec3 axisPoint = from.add(seg.scale(t));
            double r = radius + (endRadius - radius) * t;
            double dx = Math.max(0.0, Math.abs(c.x - axisPoint.x) - entity.getBbWidth() * 0.5);
            double dy = Math.max(0.0, Math.abs(c.y - axisPoint.y) - entity.getBbHeight() * 0.5);
            double dz = Math.max(0.0, Math.abs(c.z - axisPoint.z) - entity.getBbWidth() * 0.5);
            if (dx * dx + dy * dy + dz * dz <= r * r) {
                result.add(entity);
            }
        }
        return result;
    }

    private void thrustBehind(ServerPlayer player, LivingEntity target) {
        Vec3 from = player.position();
        Vec3 to = target.position().subtract(from);
        Vec3 flat = new Vec3(to.x, 0.0, to.z);
        Vec3 dir = flat.lengthSqr() < 1.0E-4 ? horizontalLook(player) : flat.normalize();
        Vec3 goal = target.position().add(dir.scale(1.1));
        goal = new Vec3(goal.x, from.y, goal.z);
        Vec3 end = clampDash(player, from, goal);
        if (end.distanceToSqr(from) < 0.25) {
            lunge(player, horizontalLook(player), 0.55, player.getDeltaMovement().y);
            return;
        }
        moveAlong(player, from, end, 0, 4);
    }

    private void castRed(ServerPlayer player, SkillState state, int tier) {

        state.setSuperArmorTicks(RED_SUPER_ARMOR_TICKS);
        boolean triple = tier >= 3;
        Vec3 origin = player.position();
        float yaw = player.getYRot();
        Vec3 flat = horizontalLook(player);
        Vec3 right = rightOf(flat);

        SkillUtils.sendUltStart(player, "r3:Attack11");
        SkillUtils.sendPgrFx(player, triple ? "r3_attack13" : "r3_attack11",
                origin.x, origin.y, origin.z, yaw, 0);
        ModSounds.play(player.level(), origin.x, origin.y, origin.z,
                triple ? ModSounds.HY_SKILL_13.get() : ModSounds.HY_SKILL_11.get(), 1.0f, 1.0f);

        Vec3 p1 = origin.add(right.scale(RED_WAYPOINTS[0][0])).add(flat.scale(RED_WAYPOINTS[0][1]));
        Vec3 p2 = origin.add(right.scale(RED_WAYPOINTS[1][0])).add(flat.scale(RED_WAYPOINTS[1][1]));
        Vec3 p3 = origin.add(right.scale(RED_WAYPOINTS[2][0])).add(flat.scale(RED_WAYPOINTS[2][1]));
        Vec3 e1 = clampDash(player, origin, p1);
        Vec3 e2 = clampDash(player, e1, p2);
        Vec3 e3 = clampDash(player, e2, p3);
        moveAlong(player, origin, e1, 0, RED_HIT_TICKS[0]);
        moveAlong(player, e1, e2, RED_HIT_TICKS[0], RED_HIT_TICKS[1]);
        moveAlong(player, e2, e3, RED_HIT_TICKS[1], RED_HIT_TICKS[2]);

        float perHit = RED_RATIO[tier - 1] * SkillUpgradeHelper.orbMultiplier(player, SignalOrb.RED);
        for (int i = 0; i < RED_HIT_TICKS.length; i++) {
            final int index = i;
            SkillUtils.schedule(player, RED_HIT_TICKS[i], p -> {
                for (LivingEntity target : SkillUtils.sectorTargets(p, 4.0, 0.25)) {
                    SkillCombatHandler.dealBonusPhysical(p, target, perHit);
                    Vec3 tc = target.position().add(0, target.getBbHeight() * 0.5, 0);
                    SkillUtils.sendPgrFx(p, (index & 1) == 0 ? "r3_attack11shouji01" : "r3_attack11shouji02",
                            tc.x, tc.y, tc.z, target.getYRot(), 0);
                }
            });
        }

        if (triple) {
            SkillUtils.schedule(player, RED_HIT_TICKS[2] + 1, p -> {
                SkillUtils.sendPgrFx(p, "r3_attack13zha", p.getX(), p.getY(), p.getZ(), p.getYRot(), 0);
                for (LivingEntity target : SkillUtils.sectorTargets(p, 4.5, 0.25)) {
                    SkillCombatHandler.dealBonusPhysical(p, target,
                            RED_TRIPLE_EXTRA * SkillUpgradeHelper.orbMultiplier(p, SignalOrb.RED));
                    target.setDeltaMovement(target.getDeltaMovement().add(0, 0.75, 0));
                    target.hurtMarked = true;
                }
                ModSounds.play(p.level(), p.getX(), p.getY(), p.getZ(), ModSounds.HY_SKILL_13ZHA.get(), 1.0f, 1.0f);
                triggerCrimson(p, state);
            });
            if (SkillUtils.leap(player) >= LEAP_RUSH) {
                state.setSwordStacks(state.getSwordStacks() + 1);
            }
        }
        SkillUtils.sync(player);
    }

    private void castYellow(ServerPlayer player, SkillState state, int tier) {
        boolean high = tier >= 3;
        Vec3 origin = player.position();
        float yaw = player.getYRot();
        Vec3 flat = horizontalLook(player);

        SkillUtils.sendUltStart(player, "r3:Attack31");
        SkillUtils.sendPgrFx(player, high ? "r3_attack33" : "r3_attack31",
                origin.x, origin.y, origin.z, yaw, 0);
        ModSounds.play(player.level(), origin.x, origin.y, origin.z,
                high ? ModSounds.HY_SKILL_33.get() : ModSounds.HY_SKILL_31.get(), 1.0f, 1.0f);
        Vec3 goal = clampDash(player, origin, origin.add(flat.scale(YELLOW_DASH_DIST)));
        moveAlong(player, origin, goal, 0, YELLOW_HIT_TICK);
        float ratio = YELLOW_RATIO[tier - 1] * SkillUpgradeHelper.orbMultiplier(player, SignalOrb.YELLOW);
        SkillUtils.schedule(player, YELLOW_HIT_TICK, p -> {
            for (LivingEntity target : pathTargets(p, origin, goal, YELLOW_PATH_RADIUS, YELLOW_END_RADIUS)) {
                SkillCombatHandler.dealBonusPhysical(p, target, ratio);
                Vec3 tc = target.position().add(0, target.getBbHeight() * 0.5, 0);
                SkillUtils.sendPgrFx(p, "r3_attack31shouji0" + (((tc.hashCode() & 1) == 0) ? 1 : 2),
                        tc.x, tc.y, tc.z, target.getYRot(), 0);
            }
        });

        if (high) {
            if (SkillUtils.leap(player) >= LEAP_RUSH_UPGRADE) {
                triggerCrimson(player, state);
            }
            if (SkillUtils.leap(player) >= LEAP_RUSH) {
                state.setSwordStacks(state.getSwordStacks() + 1);
            }
        }
        SkillUtils.sync(player);
    }

    private void castBlue(ServerPlayer player, SkillState state, int tier) {
        int leap = SkillUtils.leap(player);
        int duration = leap >= LEAP_BLUE_DURATION ? BLUE_DURATION_UPGRADED : BLUE_DURATION;
        state.setEnhanceTicks(duration);
        state.setEnhanceTier(tier);
        applySpeed(player, BLUE_SPEED[tier - 1]);

        SkillUtils.sendUltStart(player, "r3:Attack21");
        SkillUtils.sendPgrFx(player, "r3_attack21", player.getX(), player.getY(), player.getZ(), player.getYRot(), 0);
        spawnWeaponFlame(player, duration);
        SkillUtils.schedule(player, 6, p -> ModSounds.play(p.level(), p.getX(), p.getY(), p.getZ(),
                ModSounds.HY_SKILL_21.get(), 1.0f, 1.0f));
        SkillUtils.sync(player);
    }

    private void spawnWeaponFlame(ServerPlayer player, int ticks) {
        float cap = Math.max(0.6f, ticks / 20.0f);
        SkillUtils.sendPgrFx(player, "r3_buff01",
                player.getX(), player.getY(), player.getZ(), player.getYRot(), -player.getId(), cap);
    }

    private void castSwordOrb(ServerPlayer player, SkillState state) {
        state.setSuperArmorTicks(SWORD_SUPER_ARMOR_TICKS);
        Vec3 flat = horizontalLook(player);
        player.setDeltaMovement(flat.scale(0.35).add(0.0, 0.03, 0.0));
        player.hurtMarked = true;
        boolean enhance = state.getEnhanceTicks() > 0;
        int enhanceTier = Math.max(1, Math.min(3, state.getEnhanceTier()));
        Vec3 origin = player.position();
        double px = origin.x, py = origin.y, pz = origin.z;
        float yaw = player.getYRot();
        float pitch = player.getXRot();

        Vec3 aimOrigin = new Vec3(player.getX(), player.getEyeY() - 0.25, player.getZ());
        Vec3 aimDir = player.getLookAngle().normalize();

        SkillUtils.sendUltStart(player, "r3:Attack4" + (enhance ? enhanceTier + 1 : 1));
        SkillUtils.sendPgrFx(player, "r3_attack41", px, py, pz, yaw, 0);
        SkillUtils.sendPgrFx(player, "r3_attack41dandao", aimOrigin.x, aimOrigin.y, aimOrigin.z, yaw, pitch,
                com.icypunishing.client.pgrfx.PgrFxInstance.FOLLOW_FORWARD, SWORD_FLY_TIME);
        if (enhance) {

            String id = "r3_attack4" + (enhanceTier + 1);
            SkillUtils.sendPgrFx(player, id, px, py, pz, yaw, 0);
            SkillUtils.sendPgrFx(player, id + "dandao", aimOrigin.x, aimOrigin.y, aimOrigin.z, yaw, pitch,
                    com.icypunishing.client.pgrfx.PgrFxInstance.FOLLOW_FORWARD, SWORD_FLY_TIME);
        }

        int swordSwing = enhance ? enhanceTier + 1 : 1;
        ModSounds.play(player.level(), px, py, pz, ModSounds.hyAtk(40 + swordSwing), 0.95f, 1.0f);
        SkillUtils.schedule(player, 2, p -> ModSounds.play(p.level(), p.getX(), p.getY(), p.getZ(),
                ModSounds.hyDandao(40 + swordSwing), 0.95f, 1.0f));

        float ratio = SWORD_ORB_RATIO;
        float extraRatio = enhance ? ENHANCE_SWORD_EXTRA[enhanceTier - 1] : 0f;
        for (int band = 0; band < SWORD_BANDS; band++) {
            final int b = band;
            SkillUtils.schedule(player, SWORD_HIT_TICK + band * 4, p -> {
                for (LivingEntity target : bandTargets(p, aimOrigin, aimDir,
                        b * SWORD_BAND_LEN, (b + 1) * SWORD_BAND_LEN, SWORD_PATH_RADIUS, b == 0, b == SWORD_BANDS - 1)) {
                    SkillCombatHandler.dealBonusPhysical(p, target, ratio);
                    if (enhance) {
                        SkillCombatHandler.dealBonusPhysical(p, target, extraRatio);
                    }
                    Vec3 tc = target.position().add(0, target.getBbHeight() * 0.5, 0);
                    SkillUtils.sendPgrFx(p, "r3_attack41shouji", tc.x, tc.y, tc.z, target.getYRot(), 0);
                }
            });
        }
    }

    private static List<LivingEntity> bandTargets(ServerPlayer player, Vec3 origin, Vec3 dir,
                                                  double d0, double d1, double radius, boolean first, boolean last) {
        double pad = d1 + radius + 1.0;
        AABB box = new AABB(origin.x - pad, origin.y - pad, origin.z - pad,
                origin.x + pad, origin.y + pad, origin.z + pad);
        List<LivingEntity> result = new ArrayList<>();
        for (LivingEntity entity : player.level().getEntitiesOfClass(LivingEntity.class, box)) {
            if (entity == player || !entity.isAlive()) {
                continue;
            }
            Vec3 c = entity.position().add(0, entity.getBbHeight() * 0.5, 0);
            Vec3 rel = c.subtract(origin);
            double along = rel.dot(dir);
            double lo = first ? -radius * 0.5 : d0;
            if (along < lo || along > d1 || (!last && along >= d1)) {
                continue;
            }
            double perpSq = Math.max(0.0, rel.lengthSqr() - along * along);
            double perp = Math.sqrt(perpSq);
            if (perp <= radius + entity.getBbWidth() * 0.5) {
                result.add(entity);
            }
        }
        return result;
    }

    private void enterSwordAura(ServerPlayer player, SkillState state) {
        int leap = SkillUtils.leap(player);
        state.setSwordAuraTicks(leap >= LEAP_BLUE_DURATION ? AURA_DURATION_UPGRADED : AURA_DURATION);
        state.convertAllOrbs(SignalOrb.SWORD);
        state.addOrb(SignalOrb.SWORD);
        state.addOrb(SignalOrb.SWORD);
        if (leap >= LEAP_AURA_ENERGY) {

            state.addEnergy(LEAP_AURA_ENERGY_VALUE);
        }

        long now = player.level().getGameTime();
        if (now >= state.getAuraOrbReadyTime()) {
            state.addOrb(SignalOrb.SWORD);
            state.setAuraOrbReadyTime(now + AURA_ORB_COOLDOWN);
        }

        SkillUtils.sendPgrFx(player, "r3_attackglow",
                player.getX(), player.getY(), player.getZ(), player.getYRot(), -player.getId());
        ModSounds.play(player.level(), player.getX(), player.getY(), player.getZ(), ModSounds.HY_BUFF01.get(), 0.85f, 1.0f);

        SkillUtils.schedule(player, AURA_BACKSTEP_DELAY, p -> {
            Vec3 from = p.position();
            Vec3 back = horizontalLook(p).scale(-1.0);
            Vec3 goal = clampDash(p, from, from.add(back.scale(AURA_BACKSTEP_DIST)));
            moveAlong(p, from, goal, 0, 5);
        });
    }

    private void exitSwordAura(ServerPlayer player, SkillState state, int leap) {
        if (leap >= LEAP_NAITO_UPGRADE) {
            state.addOrb(SignalOrb.BLUE);
            state.addOrb(SignalOrb.BLUE);
        } else if (SkillUtils.ascension(player) >= 2) {
            state.addOrb(SignalOrb.random(player.getRandom()));
            state.addOrb(SignalOrb.random(player.getRandom()));
        }
        SkillUtils.sendPgrFx(player, "r3_shoudao",
                player.getX(), player.getY(), player.getZ(), player.getYRot(), 0);
    }

    private void triggerCrimson(ServerPlayer player, SkillState state) {
        if (SkillUtils.ascension(player) < 1) {
            return;
        }
        int leap = SkillUtils.leap(player);
        state.setCrimsonTicks(leap >= LEAP_RUSH_UPGRADE ? CRIMSON_DURATION_UPGRADED : CRIMSON_DURATION);
    }

    private void castRushSlash(ServerPlayer player, SkillState state, int leap) {
        state.setSwordStacks(state.getSwordStacks() - 1);
        float ratio = RUSH_RATIO * (leap >= LEAP_RUSH_UPGRADE ? 2.0f : 1.0f);
        Vec3 origin = player.position();
        float yaw = player.getYRot();
        Vec3 flat = horizontalLook(player);
        SkillUtils.sendUltStart(player, "r3:Attack65");
        SkillUtils.sendPgrFx(player, "r3_attack65", origin.x, origin.y, origin.z, yaw, 0);
        SkillUtils.sendPgrFx(player, "r3_attack65dandao", origin.x, origin.y, origin.z, yaw, 0);
        ModSounds.play(player.level(), origin.x, origin.y, origin.z, ModSounds.HY_EX_1.get(), 1.0f, 1.0f);
        Vec3 goal = clampDash(player, origin, origin.add(flat.scale(RUSH_DASH_DIST)));
        moveAlong(player, origin, goal, 0, 5);
        SkillUtils.schedule(player, RUSH_HIT_TICK, p -> {
            for (LivingEntity target : pathTargets(p, origin, goal, 1.8, 2.6)) {
                SkillCombatHandler.dealBonusPhysical(p, target, ratio);
                Vec3 tc = target.position().add(0, target.getBbHeight() * 0.5, 0);
                SkillUtils.sendPgrFx(p, "r3_attack41shouji", tc.x, tc.y, tc.z, target.getYRot(), 0);
            }
        });
    }

    private void castNaito(ServerPlayer player, SkillState state, int leap) {
        int stacks = state.getSwordStacks();
        state.setSwordStacks(0);
        float ratio = NAITO_RATIO * (leap >= LEAP_NAITO_UPGRADE ? 2.0f : 1.0f) * Math.max(1, stacks);
        double px = player.getX(), py = player.getY(), pz = player.getZ();
        float yaw = player.getYRot();
        SkillUtils.sendUltStart(player, "r3:Attack66");
        SkillUtils.sendPgrFx(player, "r3_attack66", px, py, pz, yaw, 0);
        SkillUtils.sendPgrFx(player, "r3_attack66dandao", px, py, pz, yaw, 0);
        player.invulnerableTime = 10;
        SkillUtils.schedule(player, NAITO_HIT_TICK, p -> {
            for (LivingEntity target : SkillUtils.sectorTargets(p, 4.5, 0.25)) {
                SkillCombatHandler.dealBonusPhysical(p, target, ratio);
                Vec3 tc = target.position().add(0, target.getBbHeight() * 0.5, 0);
                SkillUtils.sendPgrFx(p, "r3_attack41shouji", tc.x, tc.y, tc.z, target.getYRot(), 0);
            }
            ModSounds.play(p.level(), p.getX(), p.getY(), p.getZ(), ModSounds.HY_EX_NATO.get(), 1.05f, 1.0f);
        });
    }

    private boolean castQianZhan(ServerPlayer player, SkillState state, int leap, long elapsedTicks) {
        int swordOrbs = 0;
        var orbs = state.getOrbs();
        for (int i = orbs.size() - 1; i >= 0; i--) {
            if (orbs.get(i) == SignalOrb.SWORD) {
                orbs.remove(i);
                swordOrbs++;
            }
        }
        if (swordOrbs <= 0) {
            return false;
        }
        state.setSwordStacks(state.getSwordStacks() - MAX_SWORD_STACKS);
        state.setUltSwordTicks(0);
        float extra = leap >= LEAP_ULT_SWORD_UPGRADE ? ULT_SWORD_EXTRA_UPGRADED : ULT_SWORD_EXTRA;
        float ratio = ULT_SWORD_RATIO + extra * (swordOrbs - 1);
        double px = state.getUltLockX(), py = state.getUltLockY(), pz = state.getUltLockZ();
        float yaw = player.getYRot();
        UUID id = player.getUUID();
        QIANZHAN_ACTIVE.add(id);

        state.startUltLock((int) Math.max(1, ULT_SWORD_LOCK_TICKS - elapsedTicks), px, py, pz);
        int dFx = (int) Math.max(0, QIANZHAN_FX_TICK - elapsedTicks);
        int dHit = (int) Math.max(0, QIANZHAN_BURST_HIT_TICK - elapsedTicks);
        int dUnlock = (int) Math.max(1, ULT_SWORD_LOCK_TICKS - elapsedTicks);
        boolean alt = ((player.level().getGameTime() / 20L) & 1L) == 0L;

        SkillUtils.schedule(player, dFx, p -> {
            int fxId = ultFxFollowId();
            SkillUtils.sendPgrFx(p, "r3_attack5101", px, py, pz, yaw, fxId);
            SkillUtils.sendPgrFx(p, "r3_attack5102", px, py, pz, yaw, fxId);
            SkillUtils.sendPgrFx(p, "r3_attack5105", px, py, pz, yaw, fxId);
            SkillUtils.sendPgrFx(p, alt ? "r3_attack6701" : "r3_attack6702", px, py, pz, yaw, fxId);
            ModSounds.play(p.level(), p.getX(), p.getY(), p.getZ(), ModSounds.HY_EX_3.get(), 1.05f, 1.0f);
        });

        SkillUtils.schedule(player, dHit, p -> {
            for (LivingEntity target : SkillUtils.sectorTargets(p, QIANZHAN_BURST_RANGE, 0.15)) {
                SkillCombatHandler.dealBonusPhysical(p, target, ratio * SkillUpgradeHelper.ultMultiplier(p));
                spawnUltShouji(p, target, 1);
            }
            ModSounds.play(p.level(), p.getX(), p.getY(), p.getZ(), ModSounds.HY_ULT_HIT2.get(), 1.25f, 1.0f);
        });
        SkillUtils.schedule(player, dUnlock, p -> {
            QIANZHAN_ACTIVE.remove(id);
            SkillUtils.state(p).clearUltLock();
        });
        ULT_START.remove(id);
        return true;
    }

    private void applySpeed(ServerPlayer player, float bonus) {
        var instance = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (instance == null) {
            return;
        }
        var id = speedId();
        instance.removeModifier(id);
        instance.addTransientModifier(new AttributeModifier(id, bonus,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    }

    private void removeSpeed(ServerPlayer player) {
        var instance = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (instance != null && instance.getModifier(speedId()) != null) {
            instance.removeModifier(speedId());
        }
    }
}
