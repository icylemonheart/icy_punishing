package com.icypunishing.skill.vera;

import com.icypunishing.client.pgrfx.PgrFxInstance;
import com.icypunishing.event.SkillCombatHandler;
import com.icypunishing.registry.ModSounds;
import com.icypunishing.skill.CharacterSkillSet;
import com.icypunishing.skill.SignalOrb;
import com.icypunishing.skill.SkillState;
import com.icypunishing.skill.SkillUpgradeHelper;
import com.icypunishing.skill.SkillUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class VeraSkillSet implements CharacterSkillSet {

    static final float[] RED_RATIO = {1.80f, 3.60f, 5.40f};

    static final int[] RED_HIT_TICKS = {0, 3, 6, 9, 12};
    static final int RED_SUPER_ARMOR_TICKS = 16;
    static final double RED_RANGE = 3.4;

    static final String[] RED_FX_SINGLE = {"vl_attack1101", "vl_attack1102", "vl_attack1103", "vl_attack1104", "vl_attack1104"};
    static final String[] RED_FX_TRIPLE = {"vl_attack1301", "vl_attack1102", "vl_attack1103", "vl_attack1304", "vl_attack1104"};

    static final float[] YELLOW_WAVE_RATIO = {1.00f, 2.00f, 3.00f};
    static final float[] YELLOW_DASH_RATIO = {0.10f, 0.20f, 0.30f};
    static final int YELLOW_WAVE_TICK = 6;
    static final int YELLOW_DASH_START = 8;
    static final int YELLOW_DASH_HITS = 5;
    static final int YELLOW_DASH_INTERVAL = 2;
    static final double YELLOW_WAVE_RANGE = 9.0;
    static final double YELLOW_WAVE_HALF_WIDTH = 1.8;
    static final double YELLOW_DASH_DIST = 2.4;
    static final double YELLOW_DASH_RANGE = 3.4;

    static final float[] BLUE_RATIO = {1.00f, 2.00f, 3.00f};
    static final float[] BRAND_PULSE_RATIO = {0.20f, 0.40f, 0.60f};
    static final float[] BRAND_HEAL_RATIO = {0.10f, 0.20f, 0.30f};
    static final int BLUE_HIT_TICK = 4;
    static final int BLUE_DASH_TICKS = 4;
    static final double BLUE_DASH_DIST = 2.0;
    static final double BLUE_RANGE = 3.6;
    static final int BRAND_DURATION = 100;
    static final double BRAND_RADIUS = 3.5;
    static final float LEAP_BLUE_BONUS = 0.20f;

    static final float NORMAL_COMBO_BONUS = 0.55f;
    static final float NORMAL_FINISHER_BONUS = 0.80f;
    static final int COMBO_WINDOW = 30;

    static final int ENERGY_PER_ORB = 8;
    static final int ENERGY_PER_HIT = 2;
    static final int[] OVERLOAD_PER_CONSUME = {3, 7, 12};
    static final int OVERLOAD_AUTO_PER_SEC = 2;

    static final int CORE_COST = 12;
    static final float[] CORE_DARK_RATIO = {3.00f, 2.90f, 2.90f, 2.90f, 3.12f};
    static final float[] CORE_PHYS_RATIO = {0.20f, 0.40f, 0.20f, 0.20f, 0.40f};
    static final int CORE_ENERGY = 6;
    static final double CORE_RADIUS = 4.2;
    static final double CORE_MELEE_RADIUS = 2.2;
    static final int CORE_CHAIN_WINDOW = 45;
    static final int HOLD_MIN_TICKS = 6;
    static final float SS_ATK_STACK_BONUS = 0.05f;
    static final int SS_ATK_DURATION = 100;

    static final int ULT_COST = 100;
    static final float ULT_CAST_RATIO = 3.20f;
    static final float ULT_FIELD_RATIO = 0.80f;
    static final float ULT_HEAL_RATIO = 0.16f;
    static final int ULT_FIELD_DURATION = 120;
    static final int SSSP_FIELD_EXTRA = 80;
    static final double ULT_FIELD_RADIUS = 4.5;
    static final float RADIATION_BONUS = 0.10f;
    static final float RADIATION_BONUS_SSS = 0.20f;
    static final int RADIATION_QTE_DURATION = 100;
    static final float FIELD_SPEED_BONUS = 0.20f;

    static final float QTE_RATIO = 4.00f;
    static final float QTE_HEAL_RATIO = 1.00f;
    static final double QTE_RADIUS = 5.0;

    static final float WEAPON_DARK_BONUS = 0.15f;
    static final float WEAPON_SHADOW_CHANCE = 0.15f;
    static final float WEAPON_SHADOW_RATIO = 0.75f;
    static final int WEAPON_SHADOW_COOLDOWN = 10;

    static final long DODGE_COOLDOWN = 30L;
    static final float DODGE_SPEED = 1.15f;
    static final int DODGE_IFRAMES = 12;
    static final long PERFECT_DODGE_WINDOW = 8L;
    static final int PERFECT_DODGE_ORB_REWARD = 1;

    static final int LEAP_NODE1 = 1;
    static final int LEAP_BRAND_EXPLODE = 18;
    static final int LEAP_POLAR = 19;
    static final int LEAP_DEPLOY = 27;
    static final int LEAP_FINALE_FIELD = 36;
    static final int LEAP_POLAR_SLASH = 37;
    static final int LEAP_POLAR_CHAIN = 45;
    static final int LEAP_FINALE_ORB = 54;
    static final int LEAP_DEPLOY_ENERGY = 80;
    static final float POLAR_CAST_RATIO = 4.80f;
    static final float POLAR_FIELD_RATIO = 1.20f;
    static final int POLAR_DURATION = 120;
    static final float POLAR_SLASH_RATIO = 6.00f;
    static final double POLAR_SLASH_RANGE = 10.0;
    static final float FINALE_RATIO = 8.00f;
    static final float[] POLAR_CHAIN_BONUS = {0.0f, 0.25f, 0.50f, 0.75f};
    static final int POLAR_CHAIN_WINDOW = 80;
    static final float FINALE_ORB_BONUS = 0.50f;
    static final int FINALE_ORB_MAX = 4;

    private static final ResourceLocation FIELD_SPEED_ID =
            ResourceLocation.fromNamespaceAndPath("icy_punishing", "vera_field_speed");
    private static final ResourceLocation CORE_ATK_ID =
            ResourceLocation.fromNamespaceAndPath("icy_punishing", "vera_core_attack");

    private static final Map<UUID, BrandData> BRANDS = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> WEAPON_PROC_READY = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> HOLD_START = new ConcurrentHashMap<>();
    private static final Set<UUID> HOLD_FIRED = ConcurrentHashMap.newKeySet();
    private static final Map<UUID, Long> CORE_CHAIN_UNTIL = new ConcurrentHashMap<>();
    private static final Map<UUID, Integer> CORE_CHAIN_NEXT = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> POLAR_CHAIN_UNTIL = new ConcurrentHashMap<>();
    private static final Map<UUID, Integer> POLAR_CONSUMED = new ConcurrentHashMap<>();

    private final Map<UUID, Integer> basicStage = new ConcurrentHashMap<>();
    private final Map<UUID, Long> lastBasicTick = new ConcurrentHashMap<>();

    @Override
    public String getModelId() {
        return "sarariel_c1";
    }

    @Override
    public int ultimateEnergyCost() {
        return ULT_COST;
    }

    @Override
    public float sssPlusNormalBonus() {

        return 0.0f;
    }

    @Override
    public void onOrbConsumeKey(ServerPlayer player, int orbIndex, SkillState state) {
        SignalOrb color = state.orbAt(orbIndex);
        if (color == null) {
            return;
        }
        if (color == SignalOrb.SWORD) {

            if (state.getPolarTicks() > 0 && SkillUtils.leap(player) >= LEAP_POLAR_SLASH) {
                state.consumeOne(orbIndex);
                castPolarSlash(player, state);
                SkillUtils.sync(player);
            }
            return;
        }
        int consumed = state.consumeAt(orbIndex);
        if (consumed <= 0) {
            return;
        }
        int tier = Math.min(consumed, 3);
        gainEnergy(state, consumed * ENERGY_PER_ORB);
        gainOverload(state, OVERLOAD_PER_CONSUME[tier - 1]);
        switch (color) {
            case RED -> castRed(player, state, tier);
            case YELLOW -> castYellow(player, state, tier);
            case BLUE -> castBlue(player, state, tier);
            default -> {
            }
        }
        SkillUtils.sync(player);
    }

    private void castRed(ServerPlayer player, SkillState state, int tier) {
        boolean triple = tier >= 3;
        float mult = SkillUpgradeHelper.orbMultiplier(player, SignalOrb.RED);
        float total = RED_RATIO[tier - 1] * mult;
        float per = total / RED_HIT_TICKS.length;
        Vec3 flat = horizontalLook(player);
        state.setSuperArmorTicks(RED_SUPER_ARMOR_TICKS);
        ModSounds.play(player.level(), player.getX(), player.getY(), player.getZ(),
                triple ? ModSounds.VL_RED_3.get() : ModSounds.VL_RED_1.get(), 1.0f, 1.0f);
        String[] fxIds = triple ? RED_FX_TRIPLE : RED_FX_SINGLE;
        for (int i = 0; i < RED_HIT_TICKS.length; i++) {
            final int idx = i;
            SkillUtils.schedule(player, RED_HIT_TICKS[i], p -> {
                Vec3 cur = p.position();
                SkillUtils.sendPgrFx(p, fxIds[idx], cur.x, cur.y, cur.z, p.getYRot(), 0);
                if (idx < RED_HIT_TICKS.length - 1) {
                    lunge(p, flat, 0.40, p.getDeltaMovement().y);
                }
                for (LivingEntity target : SkillUtils.sectorTargets(p, RED_RANGE, 0.25)) {
                    if (triple) {
                        dealDark(p, state, target, per);
                    } else {
                        SkillCombatHandler.dealBonusPhysical(p, target, per);
                    }
                    spawnShouji(p, "vl_attack11shouji", target);
                }
            });
        }
    }

    private void castYellow(ServerPlayer player, SkillState state, int tier) {
        boolean triple = tier >= 3;
        float mult = SkillUpgradeHelper.orbMultiplier(player, SignalOrb.YELLOW);
        Vec3 origin = player.position();
        float yaw = player.getYRot();
        Vec3 flat = horizontalLook(player);
        state.setSuperArmorTicks(RED_SUPER_ARMOR_TICKS);
        SkillUtils.sendPgrFx(player, triple ? "vl_attack33" : "vl_attack31", origin.x, origin.y, origin.z, yaw, 0);
        SkillUtils.sendPgrFx(player, "vl_attack31dandao", origin.x, origin.y, origin.z, yaw,
                PgrFxInstance.FOLLOW_FORWARD, 1.0f);
        ModSounds.play(player.level(), origin.x, origin.y, origin.z,
                triple ? ModSounds.VL_YELLOW_3.get() : ModSounds.VL_YELLOW_1.get(), 1.0f, 1.0f);
        SkillUtils.schedule(player, 2, p -> ModSounds.play(p.level(), p.getX(), p.getY(), p.getZ(),
                ModSounds.VL_YELLOW_DANDAO.get(), 0.9f, 1.0f));

        float waveRatio = YELLOW_WAVE_RATIO[tier - 1] * mult;
        SkillUtils.schedule(player, YELLOW_WAVE_TICK, p -> {
            for (LivingEntity target : corridorTargets(p, origin, flat, YELLOW_WAVE_RANGE, YELLOW_WAVE_HALF_WIDTH)) {
                dealDark(p, state, target, waveRatio);
                spawnShouji(p, "vl_attack31dandaoshouji", target);
            }
        });

        Vec3 goal = clampDash(player, origin, origin.add(flat.scale(YELLOW_DASH_DIST)));
        moveAlong(player, origin, goal, YELLOW_DASH_START, YELLOW_DASH_START + 8);
        float per = YELLOW_DASH_RATIO[tier - 1] * mult;
        for (int i = 0; i < YELLOW_DASH_HITS; i++) {
            final int tick = YELLOW_DASH_START + i * YELLOW_DASH_INTERVAL;
            SkillUtils.schedule(player, tick, p -> {
                for (LivingEntity target : SkillUtils.sectorTargets(p, YELLOW_DASH_RANGE, 0.2)) {
                    if (triple) {
                        dealDark(p, state, target, per);
                    } else {
                        SkillCombatHandler.dealBonusPhysical(p, target, per);
                    }
                    spawnShouji(p, "vl_attack31shouji", target);
                }
            });
        }
    }

    private void castBlue(ServerPlayer player, SkillState state, int tier) {
        boolean triple = tier >= 3;
        float mult = SkillUpgradeHelper.orbMultiplier(player, SignalOrb.BLUE);
        float leapMult = SkillUtils.leap(player) >= LEAP_NODE1 ? 1.0f + LEAP_BLUE_BONUS : 1.0f;
        Vec3 origin = player.position();
        float yaw = player.getYRot();
        Vec3 flat = horizontalLook(player);
        SkillUtils.sendPgrFx(player, triple ? "vl_attack23" : "vl_attack21", origin.x, origin.y, origin.z, yaw, 0);
        SkillUtils.sendPgrFx(player, "vl_attack21dilie", origin.x, origin.y, origin.z, yaw, 0);
        SkillUtils.sendPgrFx(player, "vl_attack21dandao", origin.x, origin.y, origin.z, yaw,
                PgrFxInstance.FOLLOW_FORWARD, 0.5f);
        ModSounds.play(player.level(), origin.x, origin.y, origin.z,
                triple ? ModSounds.VL_BLUE_3.get() : ModSounds.VL_BLUE_1.get(), 1.0f, 1.0f);
        SkillUtils.schedule(player, 2, p -> ModSounds.play(p.level(), p.getX(), p.getY(), p.getZ(),
                triple ? ModSounds.VL_BLUE_DANDAO_EX.get() : ModSounds.VL_BLUE_DANDAO.get(), 0.9f, 1.0f));

        Vec3 goal = clampDash(player, origin, origin.add(flat.scale(BLUE_DASH_DIST)));
        moveAlong(player, origin, goal, 0, BLUE_DASH_TICKS);
        float ratio = BLUE_RATIO[tier - 1] * mult * leapMult;
        SkillUtils.schedule(player, BLUE_HIT_TICK, p -> {
            List<LivingEntity> targets = SkillUtils.sectorTargets(p, BLUE_RANGE, 0.25);
            if (targets.isEmpty()) {
                return;
            }
            targets.sort(Comparator.comparingDouble(e -> e.distanceToSqr(p)));
            for (LivingEntity target : targets) {
                if (triple) {
                    dealDark(p, state, target, ratio);
                } else {
                    SkillCombatHandler.dealBonusPhysical(p, target, ratio);
                }
                spawnShouji(p, "vl_attack21shouji", target);
            }
            applyBrand(p, state, targets.get(0), tier);
        });
    }

    private void applyBrand(ServerPlayer player, SkillState state, LivingEntity target, int tier) {
        long now = player.level().getGameTime();
        BRANDS.put(player.getUUID(), new BrandData(target.getId(), tier, now + BRAND_DURATION));
        state.setBrandTicks(BRAND_DURATION);
        state.setBrandTier(tier);
        Vec3 c = target.position().add(0, target.getBbHeight() * 0.5, 0);
        SkillUtils.sendPgrFx(player, "vl_beidong", c.x, c.y, c.z, target.getYRot(), 0);
    }

    private void clearBrand(ServerPlayer player, SkillState state) {
        BRANDS.remove(player.getUUID());
        state.setBrandTicks(0);
        state.setBrandTier(0);
    }

    private void tickBrand(ServerPlayer player, SkillState state) {
        BrandData brand = BRANDS.get(player.getUUID());
        if (brand == null) {
            if (state.getBrandTicks() > 0) {
                state.setBrandTicks(0);
                state.setBrandTier(0);
            }
            return;
        }
        long now = player.level().getGameTime();
        if (now > brand.expireTick) {
            clearBrand(player, state);
            return;
        }
        var entity = player.serverLevel().getEntity(brand.targetId);
        if (!(entity instanceof LivingEntity target) || !target.isAlive()) {
            clearBrand(player, state);
            return;
        }
        state.setBrandTicks((int) Math.max(0, brand.expireTick - now));
        state.setBrandTier(brand.tier);
        long remain = brand.expireTick - now;
        if (remain % 20 == 0) {
            pulseBrand(player, state, target, brand);
        }
    }

    private void pulseBrand(ServerPlayer player, SkillState state, LivingEntity target, BrandData brand) {
        float leapMult = SkillUtils.leap(player) >= LEAP_NODE1 ? 1.0f + LEAP_BLUE_BONUS : 1.0f;
        float darkRatio = BRAND_PULSE_RATIO[brand.tier - 1] * leapMult;
        float healRatio = BRAND_HEAL_RATIO[brand.tier - 1] * leapMult;
        Vec3 c = target.position();
        for (LivingEntity t : radiusTargets(player, c, BRAND_RADIUS)) {
            dealDark(player, state, t, darkRatio);
            spawnShouji(player, "vl_beidongshouji", t);
        }
        healAllies(player, c, BRAND_RADIUS, SkillUtils.attackOf(player) * healRatio);
        SkillUtils.sendPgrFx(player, "vl_beidong", c.x, c.y + target.getBbHeight() * 0.5, c.z, target.getYRot(), 0);
    }

    private boolean tryDetonateBrand(ServerPlayer player, SkillState state, LivingEntity hit) {
        if (SkillUtils.leap(player) < LEAP_BRAND_EXPLODE) {
            return false;
        }
        if (state.getUltFieldTicks() <= 0 && state.getPolarTicks() <= 0) {
            return false;
        }
        BrandData brand = BRANDS.get(player.getUUID());
        if (brand == null || brand.targetId != hit.getId()) {
            return false;
        }
        float leapMult = 1.0f + LEAP_BLUE_BONUS;
        Vec3 c = hit.position();
        SkillUtils.sendPgrFx(player, "vl_attack21kuosan", c.x, c.y, c.z, hit.getYRot(), 0);
        for (LivingEntity t : radiusTargets(player, c, BRAND_RADIUS)) {
            dealDark(player, state, t, BRAND_PULSE_RATIO[2] * leapMult);
        }
        healAllies(player, c, BRAND_RADIUS + 2.0, SkillUtils.attackOf(player) * BRAND_HEAL_RATIO[2] * leapMult);

        List<LivingEntity> others = radiusTargets(player, c, BRAND_RADIUS + 2.5);
        others.removeIf(t -> t == hit || !t.isAlive());
        if (!others.isEmpty()) {
            LivingEntity next = others.get(player.getRandom().nextInt(others.size()));
            long now = player.level().getGameTime();
            BRANDS.put(player.getUUID(), new BrandData(next.getId(), 3, now + BRAND_DURATION));
            state.setBrandTicks(BRAND_DURATION);
            state.setBrandTier(3);
            Vec3 nc = next.position().add(0, next.getBbHeight() * 0.5, 0);
            SkillUtils.sendPgrFx(player, "vl_beidong", nc.x, nc.y, nc.z, next.getYRot(), 0);
        } else {
            clearBrand(player, state);
        }
        return true;
    }

    @Override
    public void onAttackHold(ServerPlayer player, SkillState state, boolean pressed) {
        UUID id = player.getUUID();
        long now = player.level().getGameTime();
        if (pressed) {
            Long chainUntil = CORE_CHAIN_UNTIL.get(id);
            Integer nextStage = CORE_CHAIN_NEXT.get(id);
            boolean canCore = state.getPolarTicks() > 0
                    ? SkillUtils.leap(player) >= LEAP_POLAR_SLASH
                    : state.getOverload() >= CORE_COST;
            if (canCore && chainUntil != null && now <= chainUntil && nextStage != null) {

                castCoreStage(player, state, nextStage);
                HOLD_START.remove(id);
                HOLD_FIRED.remove(id);
                return;
            }
            HOLD_START.put(id, now);
            HOLD_FIRED.remove(id);
            return;
        }
        HOLD_START.remove(id);
        HOLD_FIRED.remove(id);
    }

    private boolean tickHoldActions(ServerPlayer player, SkillState state) {
        UUID id = player.getUUID();
        Long start = HOLD_START.get(id);
        if (start == null || HOLD_FIRED.contains(id)) {
            return false;
        }
        long now = player.level().getGameTime();
        if (now - start < HOLD_MIN_TICKS) {
            return false;
        }
        if (state.getPolarTicks() > 0) {
            if (SkillUtils.leap(player) < LEAP_POLAR_SLASH) {
                return false;
            }
            HOLD_FIRED.add(id);

            state.convertAllOrbs(SignalOrb.SWORD);
            castCoreStage(player, state, 1);
            return true;
        }
        if (state.getOverload() < CORE_COST) {
            return false;
        }
        HOLD_FIRED.add(id);
        castCoreStage(player, state, 1);
        return true;
    }

    private void castCoreStage(ServerPlayer player, SkillState state, int stage) {
        int idx = Math.max(0, Math.min(4, stage - 1));
        boolean polar = state.getPolarTicks() > 0;
        if (!polar) {
            if (state.getOverload() < CORE_COST) {
                return;
            }
            state.setOverload(state.getOverload() - CORE_COST);
            gainEnergy(state, CORE_ENERGY);
        }

        if (SkillUtils.ascension(player) >= 1) {
            state.setCoreAtkStacks(state.getCoreAtkStacks() + 1);
            state.setCoreAtkTicks(SS_ATK_DURATION);
            applyCoreAtk(player, state);
        }
        double px = player.getX(), py = player.getY(), pz = player.getZ();
        float yaw = player.getYRot();
        switch (stage) {
            case 1 -> {
                SkillUtils.sendPgrFx(player, "vl_attack41", px, py, pz, yaw, 0);
                ModSounds.play(player.level(), px, py, pz, ModSounds.VL_ATK_1.get(), 1.0f, 1.0f);
                SkillUtils.schedule(player, 4, p -> {
                    ModSounds.play(p.level(), p.getX(), p.getY(), p.getZ(), ModSounds.VL_ATK_1_DANDAO.get(), 0.85f, 1.0f);
                    coreHit(p, state, 0, 1.0f, 0);
                });
            }
            case 2 -> {
                SkillUtils.sendPgrFx(player, "vl_attack4201", px, py, pz, yaw, 0);
                SkillUtils.schedule(player, 3, p -> SkillUtils.sendPgrFx(p, "vl_attack4202",
                        p.getX(), p.getY(), p.getZ(), p.getYRot(), 0));
                ModSounds.play(player.level(), px, py, pz, ModSounds.VL_ATK_2.get(), 1.0f, 1.0f);
                SkillUtils.schedule(player, 3, p -> ModSounds.play(p.level(), p.getX(), p.getY(), p.getZ(),
                        ModSounds.VL_ATK_2_DANDAO1.get(), 0.85f, 1.0f));
                SkillUtils.schedule(player, 8, p -> ModSounds.play(p.level(), p.getX(), p.getY(), p.getZ(),
                        ModSounds.VL_ATK_2_DANDAO2.get(), 0.85f, 1.0f));
                SkillUtils.schedule(player, 4, p -> coreHit(p, state, 1, 0.5f, 0));
                SkillUtils.schedule(player, 9, p -> coreHit(p, state, 1, 0.5f, 1));
            }
            case 3 -> {
                SkillUtils.sendPgrFx(player, "vl_attack43", px, py, pz, yaw, 0);
                ModSounds.play(player.level(), px, py, pz, ModSounds.VL_ATK_3.get(), 1.0f, 1.0f);
                SkillUtils.schedule(player, 4, p -> {
                    ModSounds.play(p.level(), p.getX(), p.getY(), p.getZ(), ModSounds.VL_ATK_3_DANDAO.get(), 0.85f, 1.0f);
                    coreHit(p, state, 2, 1.0f, 0);
                });
            }
            case 4 -> {
                SkillUtils.sendPgrFx(player, "vl_attack44", px, py, pz, yaw, 0);
                ModSounds.play(player.level(), px, py, pz, ModSounds.VL_ATK_4.get(), 1.0f, 1.0f);
                SkillUtils.schedule(player, 4, p -> {
                    ModSounds.play(p.level(), p.getX(), p.getY(), p.getZ(), ModSounds.VL_ATK_4_DANDAO.get(), 0.85f, 1.0f);
                    coreHit(p, state, 3, 1.0f, 0);
                });
            }
            default -> {
                SkillUtils.sendPgrFx(player, "vl_attack4501", px, py, pz, yaw, 0);
                SkillUtils.schedule(player, 3, p -> SkillUtils.sendPgrFx(p, "vl_attack4502",
                        p.getX(), p.getY(), p.getZ(), p.getYRot(), 0));
                ModSounds.play(player.level(), px, py, pz, ModSounds.VL_ATK_5.get(), 1.0f, 1.0f);
                SkillUtils.schedule(player, 3, p -> ModSounds.play(p.level(), p.getX(), p.getY(), p.getZ(),
                        ModSounds.VL_ATK_5_DANDAO1.get(), 0.85f, 1.0f));
                SkillUtils.schedule(player, 8, p -> ModSounds.play(p.level(), p.getX(), p.getY(), p.getZ(),
                        ModSounds.VL_ATK_5_DANDAO2.get(), 0.85f, 1.0f));
                SkillUtils.schedule(player, 4, p -> coreHit(p, state, 4, 0.5f, 0));
                SkillUtils.schedule(player, 9, p -> coreHit(p, state, 4, 0.5f, 1));
            }
        }
        UUID id = player.getUUID();
        if (stage < 5) {
            CORE_CHAIN_NEXT.put(id, stage + 1);
            CORE_CHAIN_UNTIL.put(id, player.level().getGameTime() + CORE_CHAIN_WINDOW);
        } else {
            CORE_CHAIN_NEXT.remove(id);
            CORE_CHAIN_UNTIL.remove(id);
        }
    }

    private void coreHit(ServerPlayer player, SkillState state, int stageIdx, float ratioScale, int sub) {
        boolean any = false;
        Vec3 center = player.position();
        for (LivingEntity target : radiusTargets(player, center, CORE_RADIUS)) {
            any = true;
            dealDark(player, state, target, CORE_DARK_RATIO[stageIdx] * ratioScale);
            spawnShouji(player, coreShouji(stageIdx, sub), target);
            if (target.position().distanceToSqr(center) <= CORE_MELEE_RADIUS * CORE_MELEE_RADIUS) {
                SkillCombatHandler.dealBonusPhysical(player, target, CORE_PHYS_RATIO[stageIdx] * ratioScale);
            }
            tryDetonateBrand(player, state, target);
        }
        if (any) {
            SkillUtils.sync(player);
        }
    }

    private static String coreShouji(int stageIdx, int sub) {
        return switch (stageIdx) {
            case 0 -> "vl_attack41shouji";
            case 1 -> sub == 0 ? "vl_attack42shouji01" : "vl_attack42shouji02";
            case 2 -> "vl_attack43shouji";
            case 3 -> "vl_attack44shouji";
            default -> sub == 0 ? "vl_attack45shouji01" : "vl_attack45shouji02";
        };
    }

    private static boolean isCoreChainActive(ServerPlayer player, long now) {
        Long until = CORE_CHAIN_UNTIL.get(player.getUUID());
        return until != null && now <= until;
    }

    @Override
    public void onUltimateKey(ServerPlayer player, SkillState state) {
        int leap = SkillUtils.leap(player);

        if (state.getPolarTicks() > 0) {
            if (leap >= LEAP_POLAR) {
                castFinale(player, state, leap);
                SkillUtils.sync(player);
            }
            return;
        }
        if (state.getEnergy() < ULT_COST) {
            player.displayClientMessage(Component.translatable("message.icy_punishing.ult_not_ready"), true);
            return;
        }
        state.setEnergy(state.getEnergy() - ULT_COST);
        if (leap >= LEAP_POLAR && state.getOverload() >= SkillState.MAX_OVERLOAD) {
            castPolar(player, state, leap);
        } else {
            castField(player, state);
        }
        SkillUtils.sync(player);
    }

    private void castField(ServerPlayer player, SkillState state) {
        double px = player.getX(), py = player.getY(), pz = player.getZ();
        float yaw = player.getYRot();
        SkillUtils.sendPgrFx(player, "vl_attack51", px, py, pz, yaw, 0);
        ModSounds.play(player.level(), px, py, pz, ModSounds.VL_ULT.get(), 1.0f, 1.0f);
        startField(player, state);
        float ratio = ULT_CAST_RATIO * SkillUpgradeHelper.ultMultiplier(player);
        for (LivingEntity target : radiusTargets(player, player.position(), ULT_FIELD_RADIUS)) {
            dealDark(player, state, target, ratio);
            spawnShouji(player, "vl_attack51shouji", target);
        }
    }

    private void startField(ServerPlayer player, SkillState state) {
        int duration = SkillUtils.ascension(player) >= 3 ? ULT_FIELD_DURATION + SSSP_FIELD_EXTRA : ULT_FIELD_DURATION;
        state.setUltFieldTicks(duration);
        int followId = PgrFxInstance.FOLLOW_ENTITY_BASE + player.getId();
        float cap = duration / 20.0f;

        SkillUtils.sendPgrFx(player, "vl_attack51dandao", player.getX(), player.getY(), player.getZ(),
                player.getYRot(), followId, cap);
        SkillUtils.sendPgrFx(player, "vl_attack52buff", player.getX(), player.getY(), player.getZ(),
                player.getYRot(), followId, cap);
        ModSounds.play(player.level(), player.getX(), player.getY(), player.getZ(),
                ModSounds.VL_ULT_DANDAO.get(), 0.75f, 1.0f);
    }

    private void pulseField(ServerPlayer player, SkillState state) {
        Vec3 c = player.position();
        for (LivingEntity target : radiusTargets(player, c, ULT_FIELD_RADIUS)) {
            dealDark(player, state, target, ULT_FIELD_RATIO);
            spawnShouji(player, "vl_attack51shouji", target);
        }
        healAllies(player, c, ULT_FIELD_RADIUS, SkillUtils.attackOf(player) * ULT_HEAL_RATIO);
    }

    private void castPolar(ServerPlayer player, SkillState state, int leap) {
        state.setOverload(0);
        state.setPolarTicks(POLAR_DURATION);
        state.setPolarChain(0);
        POLAR_CONSUMED.put(player.getUUID(), 0);
        POLAR_CHAIN_UNTIL.remove(player.getUUID());
        double px = player.getX(), py = player.getY(), pz = player.getZ();
        float yaw = player.getYRot();
        SkillUtils.sendPgrFx(player, "vl_attack51", px, py, pz, yaw, 0);
        int followId = PgrFxInstance.FOLLOW_ENTITY_BASE + player.getId();
        float cap = POLAR_DURATION / 20.0f;

        SkillUtils.sendPgrFx(player, "vl_attack52dandaoex", px, py, pz, yaw, followId, cap);
        SkillUtils.sendPgrFx(player, "vl_attack52buff", px, py, pz, yaw, followId, cap);
        ModSounds.play(player.level(), px, py, pz, ModSounds.VL_ULT_DANDAO_EX.get(), 1.0f, 1.0f);
        ModSounds.play(player.level(), px, py, pz, ModSounds.VL_ULT.get(), 0.8f, 0.92f);
        float ratio = POLAR_CAST_RATIO * SkillUpgradeHelper.ultMultiplier(player);
        for (LivingEntity target : radiusTargets(player, player.position(), ULT_FIELD_RADIUS)) {
            dealDark(player, state, target, ratio);
            spawnShouji(player, "vl_attack51shouji", target);
        }
    }

    private void pulsePolarField(ServerPlayer player, SkillState state) {
        for (LivingEntity target : radiusTargets(player, player.position(), ULT_FIELD_RADIUS)) {
            dealDark(player, state, target, POLAR_FIELD_RATIO);
            spawnShouji(player, "vl_beidongshouji", target);
        }
    }

    private void castPolarSlash(ServerPlayer player, SkillState state) {
        int leap = SkillUtils.leap(player);
        long now = player.level().getGameTime();
        int chain = state.getPolarChain();
        float chainBonus = leap >= LEAP_POLAR_CHAIN ? POLAR_CHAIN_BONUS[Math.min(3, chain)] : 0.0f;
        float ratio = POLAR_SLASH_RATIO * (1.0f + chainBonus);
        if (leap >= LEAP_POLAR_CHAIN) {
            state.setPolarChain(chain + 1);
            POLAR_CHAIN_UNTIL.put(player.getUUID(), now + POLAR_CHAIN_WINDOW);
        }

        LivingEntity locked = findPolarTarget(player, POLAR_SLASH_RANGE);
        Vec3 fxPos = locked != null ? locked.position() : player.position();
        float fxYaw = locked != null ? yawTo(player.position(), locked.position()) : player.getYRot();
        if (locked != null) {

            Vec3 from = player.position();
            Vec3 flat = new Vec3(locked.getX() - from.x, 0.0, locked.getZ() - from.z);
            if (flat.lengthSqr() > 1.0E-4) {
                Vec3 dir = flat.normalize();
                Vec3 goal = new Vec3(locked.getX() - dir.x * 1.8, from.y, locked.getZ() - dir.z * 1.8);
                Vec3 end = clampDash(player, from, goal);
                moveAlong(player, from, end, 0, 2);
            }
        }
        final Vec3 fxCenter = fxPos;
        final float fxFace = fxYaw;
        SkillUtils.sendPgrFx(player, "vl_attack4601", fxCenter.x, fxCenter.y, fxCenter.z, fxFace, 0);
        SkillUtils.schedule(player, 3, p -> SkillUtils.sendPgrFx(p, "vl_attack46dandao01",
                fxCenter.x, fxCenter.y, fxCenter.z, fxFace, 0));
        SkillUtils.schedule(player, 9, p -> SkillUtils.sendPgrFx(p, "vl_attack46dandao02",
                fxCenter.x, fxCenter.y, fxCenter.z, fxFace, 0));
        ModSounds.play(player.level(), player.getX(), player.getY(), player.getZ(),
                ModSounds.VL_ATK_EX_5.get(), 1.0f, 1.0f);
        SkillUtils.schedule(player, 3, p -> ModSounds.play(p.level(), fxCenter.x, fxCenter.y, fxCenter.z,
                ModSounds.VL_ATK_EX_5_DANDAO1.get(), 0.85f, 1.0f));
        SkillUtils.schedule(player, 9, p -> ModSounds.play(p.level(), fxCenter.x, fxCenter.y, fxCenter.z,
                ModSounds.VL_ATK_EX_5_DANDAO2.get(), 0.85f, 1.0f));

        com.icylib.dodge.DodgeSystem.activate(player, PERFECT_DODGE_WINDOW, (p, src) -> {
            SkillState st = SkillUtils.state(p);
            st.addOrb(SignalOrb.SWORD);
            st.addOrb(SignalOrb.SWORD);
            ModSounds.play(p.level(), p.getX(), p.getY(), p.getZ(), ModSounds.VL_ACT_FLASH1.get(), 0.9f, 1.0f);
            SkillUtils.sync(p);
        });
        player.invulnerableTime = Math.max(player.invulnerableTime, DODGE_IFRAMES);
        final int lockedId = locked != null ? locked.getId() : -1;
        SkillUtils.schedule(player, 4, p -> polarSlashHit(p, state, ratio * 0.5f, lockedId, fxCenter));
        SkillUtils.schedule(player, 10, p -> polarSlashHit(p, state, ratio * 0.5f, lockedId, fxCenter));
        POLAR_CONSUMED.merge(player.getUUID(), 1, Integer::sum);
    }

    private void polarSlashHit(ServerPlayer player, SkillState state, float ratio, int lockedId, Vec3 center) {
        LivingEntity locked = null;
        if (lockedId >= 0) {
            var entity = player.serverLevel().getEntity(lockedId);
            if (entity instanceof LivingEntity living && living.isAlive()) {
                locked = living;
            }
        }
        if (locked != null) {
            dealDark(player, state, locked, ratio);
            spawnShouji(player, "vl_beidongshouji", locked);
            tryDetonateBrand(player, state, locked);
            for (LivingEntity t : radiusTargets(player, locked.position(), 2.5)) {
                if (t == locked) {
                    continue;
                }
                dealDark(player, state, t, ratio * 0.5f);
            }
        } else if (lockedId < 0) {

            for (LivingEntity target : radiusTargets(player, player.position(), CORE_RADIUS)) {
                dealDark(player, state, target, ratio);
                spawnShouji(player, "vl_beidongshouji", target);
                tryDetonateBrand(player, state, target);
            }
        } else {

            for (LivingEntity target : radiusTargets(player, center, CORE_RADIUS)) {
                dealDark(player, state, target, ratio * 0.5f);
                spawnShouji(player, "vl_beidongshouji", target);
                tryDetonateBrand(player, state, target);
            }
        }
    }

    private static LivingEntity findPolarTarget(ServerPlayer player, double range) {
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        LivingEntity best = null;
        double bestScore = Double.MAX_VALUE;
        for (LivingEntity e : player.level().getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(range))) {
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

    private static float yawTo(Vec3 from, Vec3 to) {
        double dx = to.x - from.x;
        double dz = to.z - from.z;
        return (float) Math.toDegrees(Math.atan2(-dx, dz));
    }

    private void castFinale(ServerPlayer player, SkillState state, int leap) {
        int consumed = POLAR_CONSUMED.getOrDefault(player.getUUID(), 0);
        float orbMult = leap >= LEAP_FINALE_ORB
                ? 1.0f + FINALE_ORB_BONUS * Math.min(FINALE_ORB_MAX, consumed) : 1.0f;
        float ratio = FINALE_RATIO * orbMult;
        double px = player.getX(), py = player.getY(), pz = player.getZ();
        float yaw = player.getYRot();
        SkillUtils.sendPgrFx(player, "vl_attack4701", px, py, pz, yaw, 0);
        SkillUtils.sendPgrFx(player, "vl_attack47dandao", px, py, pz, yaw, 0);
        ModSounds.play(player.level(), px, py, pz, ModSounds.VL_ATK_EX_6.get(), 1.0f, 1.0f);
        SkillUtils.schedule(player, 4, p -> ModSounds.play(p.level(), p.getX(), p.getY(), p.getZ(),
                ModSounds.VL_ATK_EX_6_DANDAO.get(), 0.9f, 1.0f));
        SkillUtils.schedule(player, 8, p -> ModSounds.play(p.level(), p.getX(), p.getY(), p.getZ(),
                ModSounds.VL_ATK_EX_6_BUFF.get(), 0.85f, 1.0f));
        SkillUtils.schedule(player, 6, p -> {
            for (LivingEntity target : radiusTargets(p, p.position(), ULT_FIELD_RADIUS)) {
                dealDark(p, state, target, ratio * SkillUpgradeHelper.ultMultiplier(p));
                spawnShouji(p, "vl_attack51shouji", target);
            }
        });
        int polarOrbs = countPolarOrbs(state);
        exitPolar(player, state, leap >= LEAP_DEPLOY ? Math.min(3, polarOrbs) : 0);

        if (leap >= LEAP_FINALE_FIELD) {
            startField(player, state);
        }
    }

    private static int countPolarOrbs(SkillState state) {
        int count = 0;
        for (SignalOrb orb : state.getOrbs()) {
            if (orb == SignalOrb.SWORD) {
                count++;
            }
        }
        return count;
    }

    private void exitPolar(ServerPlayer player, SkillState state, int blueCount) {
        UUID id = player.getUUID();
        state.setPolarTicks(0);
        state.setPolarChain(0);
        POLAR_CHAIN_UNTIL.remove(id);
        POLAR_CONSUMED.remove(id);
        CORE_CHAIN_UNTIL.remove(id);
        CORE_CHAIN_NEXT.remove(id);
        HOLD_START.remove(id);
        HOLD_FIRED.remove(id);
        var orbs = state.getOrbs();
        int blue = blueCount;
        for (int i = 0; i < orbs.size(); i++) {
            if (orbs.get(i) == SignalOrb.SWORD) {
                if (blue > 0) {
                    orbs.set(i, SignalOrb.BLUE);
                    blue--;
                } else {
                    orbs.set(i, SignalOrb.random(player.getRandom()));
                }
            }
        }
    }

    @Override
    public void onMeleeHit(ServerPlayer player, LivingEntity target, float dealtDamage, SkillState state) {
        long gameTime = player.level().getGameTime();
        state.setLastCombatGameTime(gameTime);
        if (state.isCombatMode()) {
            gainEnergy(state, ENERGY_PER_HIT);
        }

        if (state.getPolarTicks() > 0 || isCoreChainActive(player, gameTime)) {
            tryWeaponProc(player, target, state, gameTime);
            SkillUtils.sync(player);
            return;
        }
        if (state.isCombatMode()) {
            state.addOrb(SignalOrb.random(player.getRandom()));
        }
        UUID id = player.getUUID();
        Long last = lastBasicTick.get(id);
        int stage = (last != null && gameTime - last <= COMBO_WINDOW)
                ? basicStage.getOrDefault(id, 0) + 1 : 1;
        if (stage > 6) {
            stage = 1;
        }
        basicStage.put(id, stage);
        lastBasicTick.put(id, gameTime);
        castNormalStage(player, target, stage, gameTime);
        tryWeaponProc(player, target, state, gameTime);
        SkillUtils.sync(player);
    }

    private void castNormalStage(ServerPlayer player, LivingEntity target, int stage, long gameTime) {
        Vec3 tc = target.position().add(0, target.getBbHeight() * 0.5, 0);
        double px = player.getX(), py = player.getY(), pz = player.getZ();
        float yaw = player.getYRot();
        Vec3 flat = horizontalLook(player);
        String shouji;
        SkillCombatHandler.dealBonusPhysical(player, target,
                stage >= 6 ? NORMAL_FINISHER_BONUS : NORMAL_COMBO_BONUS);
        switch (stage) {
            case 1 -> {
                SkillUtils.sendPgrFx(player, "vl_attack01", px, py, pz, yaw, 0);
                shouji = "vl_attack01shouji";
                lunge(player, flat, 0.20, player.getDeltaMovement().y);
            }
            case 2 -> {
                SkillUtils.sendPgrFx(player, "vl_attack0201", px, py, pz, yaw, 0);
                shouji = (gameTime & 1L) == 0L ? "vl_attack0201shouji" : "vl_attack0202shouji";
                lunge(player, flat, 0.22, player.getDeltaMovement().y);
                SkillUtils.schedule(player, 3, p -> bonusSectorHit(p, 3.2, 0.50f));
            }
            case 3 -> {
                SkillUtils.sendPgrFx(player, "vl_attack0301", px, py, pz, yaw, 0);
                SkillUtils.sendPgrFx(player, "vl_attack0301dilie", px, py, pz, yaw, 0);
                SkillUtils.schedule(player, 2, p -> SkillUtils.sendPgrFx(p, "vl_attack0302",
                        p.getX(), p.getY(), p.getZ(), p.getYRot(), 0));
                shouji = (gameTime & 1L) == 0L ? "vl_attack0301shouji" : "vl_attack0302shouji";
                lunge(player, flat, 0.24, player.getDeltaMovement().y);
            }
            case 4 -> {
                SkillUtils.sendPgrFx(player, "vl_attack0401", px, py, pz, yaw, 0);
                SkillUtils.schedule(player, 2, p -> SkillUtils.sendPgrFx(p, "vl_attack0402",
                        p.getX(), p.getY(), p.getZ(), p.getYRot(), 0));
                shouji = (gameTime & 1L) == 0L ? "vl_attack0402shouji" : "vl_attack0403shouji";
                lunge(player, flat, 0.26, player.getDeltaMovement().y);
                SkillUtils.schedule(player, 4, p -> bonusSectorHit(p, 3.2, 0.55f));
            }
            case 5 -> {
                SkillUtils.sendPgrFx(player, "vl_attack0501", px, py, pz, yaw, 0);
                SkillUtils.schedule(player, 2, p -> SkillUtils.sendPgrFx(p, "vl_attack0502",
                        p.getX(), p.getY(), p.getZ(), p.getYRot(), 0));
                shouji = (gameTime & 1L) == 0L ? "vl_attack0501shouji" : "vl_attack0502shouji";
                lunge(player, flat, 0.30, player.getDeltaMovement().y);
            }
            default -> {
                SkillUtils.sendPgrFx(player, "vl_attack1001", px, py, pz, yaw, 0);
                shouji = "vl_attack0502shouji";
                lunge(player, flat, 0.35, player.getDeltaMovement().y);
                SkillUtils.schedule(player, 4, p -> bonusSectorHit(p, 3.4, 0.70f));
            }
        }
        ModSounds.play(player.level(), player.getX(), player.getY(), player.getZ(), ModSounds.vlNml(stage), 1.0f, 1.0f);
        SkillUtils.sendPgrFx(player, shouji, tc.x, tc.y, tc.z, target.getYRot(), 0);
    }

    private void tryWeaponProc(ServerPlayer player, LivingEntity target, SkillState state, long gameTime) {
        Long ready = WEAPON_PROC_READY.get(player.getUUID());
        if (ready != null && gameTime < ready) {
            return;
        }
        if (player.getRandom().nextFloat() >= WEAPON_SHADOW_CHANCE) {
            return;
        }
        WEAPON_PROC_READY.put(player.getUUID(), gameTime + WEAPON_SHADOW_COOLDOWN);
        dealDark(player, state, target, WEAPON_SHADOW_RATIO);
        Vec3 c = target.position().add(0, target.getBbHeight() * 0.5, 0);
        SkillUtils.sendPgrFx(player, "vl_beidong", c.x, c.y, c.z, target.getYRot(), 0);
    }

    private static void bonusSectorHit(ServerPlayer player, double range, float ratio) {
        for (LivingEntity target : SkillUtils.sectorTargets(player, range, 0.35)) {
            SkillCombatHandler.dealBonusPhysical(player, target, ratio);
        }
    }

    @Override
    public void onDodgeKey(ServerPlayer player, SkillState state) {
        long now = player.level().getGameTime();
        if (now - state.getLastDodgeGameTime() < DODGE_COOLDOWN) {
            return;
        }
        state.setLastDodgeGameTime(now);
        state.setDodgeCooldownTicks((int) DODGE_COOLDOWN);
        com.icylib.dodge.DodgeSystem.activate(player, PERFECT_DODGE_WINDOW, (p, src) -> {
            SkillState st = SkillUtils.state(p);
            castQte(p, st);
            for (int i = 0; i < PERFECT_DODGE_ORB_REWARD; i++) {
                st.addOrb(SignalOrb.random(p.getRandom()));
            }
            ModSounds.play(p.level(), p.getX(), p.getY(), p.getZ(), ModSounds.VL_ACT_FLASH1.get(), 0.9f, 1.0f);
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
        ModSounds.play(player.level(), player.getX(), player.getY(), player.getZ(), ModSounds.VL_ACT_FLASH2.get(), 0.8f, 1.0f);
        SkillUtils.sync(player);
    }

    private void castQte(ServerPlayer player, SkillState state) {
        double px = player.getX(), py = player.getY(), pz = player.getZ();
        float yaw = player.getYRot();
        SkillUtils.sendPgrFx(player, "vl_qte", px, py, pz, yaw, 0);
        ModSounds.play(player.level(), px, py, pz, ModSounds.VL_ATK_QTE.get(), 1.0f, 1.0f);
        for (LivingEntity target : radiusTargets(player, player.position(), QTE_RADIUS)) {
            dealDark(player, state, target, QTE_RATIO);
            spawnShouji(player, "vl_attack21shouji", target);
        }
        healAllies(player, player.position(), QTE_RADIUS, SkillUtils.attackOf(player) * QTE_HEAL_RATIO);
        state.setRadiationTicks(RADIATION_QTE_DURATION);
    }

    @Override
    public void onPlayerTick(ServerPlayer player, SkillState state) {
        boolean dirty = false;
        int leap = SkillUtils.leap(player);
        UUID id = player.getUUID();
        long now = player.level().getGameTime();

        if (tickHoldActions(player, state)) {
            dirty = true;
        }
        Long chainUntil = CORE_CHAIN_UNTIL.get(id);
        if (chainUntil != null && now > chainUntil) {
            CORE_CHAIN_UNTIL.remove(id);
            CORE_CHAIN_NEXT.remove(id);
        }

        if (state.isCombatMode() && state.getPolarTicks() == 0 && now % 20 == 0
                && state.getOverload() < SkillState.MAX_OVERLOAD) {
            state.setOverload(state.getOverload() + OVERLOAD_AUTO_PER_SEC);
            dirty = true;
        }

        if (leap >= LEAP_DEPLOY && state.isCombatMode() && !state.isDeployEnergyGranted()) {
            gainEnergy(state, LEAP_DEPLOY_ENERGY);
            state.addOrb(SignalOrb.random(player.getRandom()));
            state.setDeployEnergyGranted(true);
            dirty = true;
        }

        if (state.getUltFieldTicks() > 0) {
            int remain = state.getUltFieldTicks();
            if (remain % 20 == 0) {
                pulseField(player, state);
            }
            state.setUltFieldTicks(remain - 1);
            state.setRadiationTicks(Math.max(state.getRadiationTicks(), 15));
            applyFieldSpeed(player);
            if (state.getUltFieldTicks() == 0) {
                removeFieldSpeed(player);
                dirty = true;
            }
        }

        if (state.getPolarTicks() > 0) {
            int remain = state.getPolarTicks();
            if (remain % 20 == 0) {
                pulsePolarField(player, state);
            }
            state.setPolarTicks(remain - 1);
            Long pcUntil = POLAR_CHAIN_UNTIL.get(id);
            if (pcUntil != null && now > pcUntil) {
                POLAR_CHAIN_UNTIL.remove(id);
                state.setPolarChain(0);
            }
            if (state.getPolarTicks() == 0) {
                exitPolar(player, state, 0);
                dirty = true;
            }
        }

        if (BRANDS.containsKey(id) || state.getBrandTicks() > 0) {
            tickBrand(player, state);
        }

        if (state.getRadiationTicks() > 0) {
            state.setRadiationTicks(state.getRadiationTicks() - 1);
        }
        if (state.getCoreAtkTicks() > 0) {
            state.setCoreAtkTicks(state.getCoreAtkTicks() - 1);
            if (state.getCoreAtkTicks() == 0) {
                state.setCoreAtkStacks(0);
                removeCoreAtk(player);
                dirty = true;
            }
        }
        if (state.getDodgeCooldownTicks() > 0) {
            state.setDodgeCooldownTicks(state.getDodgeCooldownTicks() - 1);
        }
        if (state.getSuperArmorTicks() > 0) {
            state.setSuperArmorTicks(state.getSuperArmorTicks() - 1);
        }

        if (dirty || now % 5 == 0) {
            SkillUtils.sync(player);
        }
    }

    @Override
    public void onUnequip(ServerPlayer player, SkillState state) {
        UUID id = player.getUUID();
        BRANDS.remove(id);
        WEAPON_PROC_READY.remove(id);
        HOLD_START.remove(id);
        HOLD_FIRED.remove(id);
        CORE_CHAIN_UNTIL.remove(id);
        CORE_CHAIN_NEXT.remove(id);
        POLAR_CHAIN_UNTIL.remove(id);
        POLAR_CONSUMED.remove(id);
        basicStage.remove(id);
        lastBasicTick.remove(id);
        SkillUtils.clearScheduled(player);
        removeFieldSpeed(player);
        removeCoreAtk(player);
        state.setOverload(0);
        state.setUltFieldTicks(0);
        state.setPolarTicks(0);
        state.setRadiationTicks(0);
        state.setBrandTicks(0);
        state.setBrandTier(0);
        state.setCoreAtkStacks(0);
        state.setCoreAtkTicks(0);
        state.setPolarChain(0);
        state.setDeployEnergyGranted(false);
        var orbs = state.getOrbs();
        for (int i = 0; i < orbs.size(); i++) {
            if (orbs.get(i) == SignalOrb.SWORD) {
                orbs.set(i, SignalOrb.random(player.getRandom()));
            }
        }
    }

    private static void gainEnergy(SkillState state, int amount) {
        if (state.getPolarTicks() > 0) {
            return;
        }
        state.addEnergy(amount);
    }

    private static void gainOverload(SkillState state, int amount) {
        if (state.getPolarTicks() > 0) {
            return;
        }
        state.setOverload(state.getOverload() + amount);
    }

    private static float darkBonus(ServerPlayer player, SkillState state) {
        float bonus = WEAPON_DARK_BONUS;
        if (state.getRadiationTicks() > 0) {
            bonus += SkillUtils.ascension(player) >= 2 ? RADIATION_BONUS_SSS : RADIATION_BONUS;
        }
        return bonus;
    }

    private static void dealDark(ServerPlayer player, SkillState state, LivingEntity target, float ratio) {
        SkillCombatHandler.dealBonusShadow(player, target, ratio * (1.0f + darkBonus(player, state)));
    }

    private static void healAllies(ServerPlayer player, Vec3 center, double radius, float amount) {
        if (amount <= 0.0f) {
            return;
        }
        double r2 = radius * radius;
        if (player.distanceToSqr(center) <= r2 || player.position().distanceToSqr(center) <= r2 + 4.0) {
            player.heal(amount);
        }
        for (ServerPlayer other : player.serverLevel().players()) {
            if (other != player && other.isAlive() && other.distanceToSqr(center) <= r2) {
                other.heal(amount);
            }
        }
    }

    private static void applyFieldSpeed(ServerPlayer player) {
        var attr = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (attr == null) {
            return;
        }
        attr.removeModifier(FIELD_SPEED_ID);
        attr.addTransientModifier(new AttributeModifier(FIELD_SPEED_ID, FIELD_SPEED_BONUS,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    }

    private static void removeFieldSpeed(ServerPlayer player) {
        var attr = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (attr != null && attr.getModifier(FIELD_SPEED_ID) != null) {
            attr.removeModifier(FIELD_SPEED_ID);
        }
    }

    private static void applyCoreAtk(ServerPlayer player, SkillState state) {
        var attr = player.getAttribute(Attributes.ATTACK_DAMAGE);
        if (attr == null) {
            return;
        }
        attr.removeModifier(CORE_ATK_ID);
        int stacks = state.getCoreAtkStacks();
        if (stacks > 0 && state.getCoreAtkTicks() > 0) {
            attr.addTransientModifier(new AttributeModifier(CORE_ATK_ID, SS_ATK_STACK_BONUS * stacks,
                    AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        }
    }

    private static void removeCoreAtk(ServerPlayer player) {
        var attr = player.getAttribute(Attributes.ATTACK_DAMAGE);
        if (attr != null && attr.getModifier(CORE_ATK_ID) != null) {
            attr.removeModifier(CORE_ATK_ID);
        }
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

    private record BrandData(int targetId, int tier, long expireTick) {
    }
}
