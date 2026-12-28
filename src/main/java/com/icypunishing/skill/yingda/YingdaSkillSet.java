package com.icypunishing.skill.yingda;

import com.icypunishing.event.SkillCombatHandler;
import com.icypunishing.skill.CharacterSkillSet;
import com.icypunishing.skill.SignalOrb;
import com.icypunishing.skill.SkillState;
import com.icypunishing.skill.SkillUpgradeHelper;
import com.icypunishing.skill.SkillUtils;
import com.icypunishing.registry.ModSounds;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

public class YingdaSkillSet implements CharacterSkillSet {

    static final float[] RED_RATIO = {0.40f, 0.80f, 1.44f};
    static final int RED_HITS = 5;
    static final int RED_SUPER_ARMOR_TICKS = 20;

    static final float[] YELLOW_RATIO = {1.00f, 2.00f, 3.00f};
    static final float[] FIELD_RATIO = {0.20f, 0.30f, 0.40f};
    static final int[] FIELD_DURATION = {60, 80, 100};

    static final float[] BLUE_THRUST_RATIO = {0.80f, 1.60f, 2.40f};
    static final float[] BLUE_PULL_RATIO = {0.80f, 1.60f, 2.40f};

    static final float NORMAL_COMBO_BONUS = 1.30f;

    static final int ENERGY_PER_HIT = 2;
    static final int ENERGY_PER_ORB = 8;

    static final int ULT_COST = 50;
    static final int DAWN_BLADE_DURATION = 300;
    static final float DAWN_BLADE_RATIO = 0.25f;

    static final int MARK_MAX = 3;
    static final int MARK_DURATION_TICKS = 160;
    static final float[] MARK_CHANCE = {0.25f, 0.50f, 0.75f};
    static final float THUNDER_RATIO = 0.60f;
    static final int THUNDER_CHARGE_TICKS = 100;

    static final float SS_FIELD_BONUS = 0.20f;
    static final float SSS_THUNDER_BONUS = 0.20f;
    static final float SSS_PLUS_EXTRA = 0.15f;
    static final int SSS_PLUS_DURATION = 200;

    static final int LEAP_RED = 1;
    static final int LEAP_RED_PULL = 9;
    static final int LEAP_RED_FINISHER = 18;
    static final int LEAP_THUNDER = 19;
    static final int LEAP_MARK_UP = 27;
    static final int LEAP_THUNDER_UPGRADE = 36;
    static final int LEAP_ULT_SHADOW = 37;
    static final int LEAP_ULT_REFUND = 45;
    static final int LEAP_BACKLINE = 54;
    static final float LEAP_RED_BONUS = 0.10f;
    static final float LEAP_THUNDER_BONUS = 0.10f;
    static final float LEAP_THUNDER_UPGRADE_BONUS = 0.10f;
    static final float LEAP_FINISHER_RATIO = 3.60f;
    static final float[] MARK_CHANCE_UPGRADED = {0.50f, 0.75f, 1.00f};
    static final int LEAP_REFUND_DURATION = 200;
    static final int LEAP_REFUND_INTERVAL = 20;
    static final int LEAP_REFUND_ENERGY = 2;

    static final float WEAPON_LIGHTNING_STACK = 0.05f;
    static final int WEAPON_LIGHTNING_MAX = 4;
    static final int WEAPON_LIGHTNING_DURATION = 80;
    static final float WEAPON_ULT_EXTRA = 0.10f;
    static final int WEAPON_ULT_DURATION = 200;

    static final int[] RED_SWINGS = {7, 9, 13, 15, 18};

    static final int[] RED_HIT_TICKS_DOUBLE = {4, 9};

    static final int[] RED_HIT_TICKS_TRIPLE = {5, 6, 8, 10, 12};
    static final int YELLOW_SWING = 4;

    static final int YELLOW_CAST_HIT = 9;
    static final int YELLOW_FIELD = 11;

    static final int BLUE_HIT = 4;
    static final int BLUE_PULL = 12;

    static final int FINISHER_HOLD_WINDOW = 45;
    static final int HOLD_MIN_TICKS = 10;
    static final int ULT_OPEN = 11;
    static final int ULT_FINISH = 47;

    static final double FIELD_RADIUS = 4.0;

    static final long DODGE_COOLDOWN = 30L;
    static final float DODGE_SPEED = 1.15f;
    static final int DODGE_IFRAMES = 12;
    static final long PERFECT_DODGE_WINDOW = 8L;
    static final int HYPER_SPACE_DURATION = 60;
    static final int PERFECT_DODGE_ORB_REWARD = 2;

    private static final Map<UUID, MarkData> MARKS = new ConcurrentHashMap<>();
    private static final Map<UUID, ThunderField> FIELDS = new ConcurrentHashMap<>();

    private final Map<UUID, Integer> basicStage = new ConcurrentHashMap<>();
    private final Map<UUID, Long> lastBasicTick = new ConcurrentHashMap<>();

    private final Map<UUID, Long> weaponBuffTick = new ConcurrentHashMap<>();

    private final Map<UUID, Long> finisherUntil = new ConcurrentHashMap<>();
    private final Map<UUID, Long> holdStart = new ConcurrentHashMap<>();
    private final java.util.Set<UUID> holdFired = ConcurrentHashMap.newKeySet();

    @Override
    public String getModelId() {
        return "yingda";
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
        int consumed = state.consumeAt(orbIndex);
        if (consumed <= 0) {
            return;
        }
        int tier = Math.min(consumed, 3);
        state.addEnergy(consumed * ENERGY_PER_ORB);

        if (color == SignalOrb.YELLOW || color == SignalOrb.BLUE) {
            state.setThunderChargeTicks(THUNDER_CHARGE_TICKS);
        }
        switch (color) {
            case RED -> castRed(player, state, tier);
            case YELLOW -> castYellow(player, state, tier);
            case BLUE -> castBlue(player, state, tier);
        }
        SkillUtils.sync(player);
    }

    private void schedule(ServerPlayer player, int delayTicks, Consumer<ServerPlayer> action) {
        SkillUtils.schedule(player, delayTicks, action);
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

    private void castRed(ServerPlayer player, SkillState state, int tier) {
        state.setSuperArmorTicks(RED_SUPER_ARMOR_TICKS);
        Vec3 lungeDir = horizontalLook(player);
        int leap = SkillUtils.leap(player);
        boolean triple = tier >= 3;

        float ratioMult = triple && leap >= LEAP_RED ? 1.0f + LEAP_RED_BONUS : 1.0f;
        boolean pull = triple && leap >= LEAP_RED_PULL;
        boolean dawn = state.getDawnBladeTicks() > 0;
        boolean finisher = triple && leap >= LEAP_RED_FINISHER && dawn;
        boolean lightning = triple;

        String castFx = triple ? (dawn ? "r2_attack13ex" : "r2_attack13") : (dawn ? "r2_attack11ex" : "r2_attack11");
        SkillUtils.sendPgrFx(player, castFx, player.getX(), player.getY(), player.getZ(), player.getYRot(), 0);
        if (triple && dawn) {

            SkillUtils.sendPgrFx(player, "r2_atk13exwind", player.getX(), player.getY(), player.getZ(), player.getYRot(), 0);
        }

        SoundEvent redSnd = dawn ? (triple ? ModSounds.LD_REDEX_3.get() : ModSounds.LD_REDEX_1.get())
                : (triple ? ModSounds.LD_RED_3.get() : ModSounds.LD_RED_1.get());
        ModSounds.play(player.level(), player.getX(), player.getY(), player.getZ(), redSnd, 1.0f, 1.0f);

        lunge(player, lungeDir, 0.42, 0.03);
        schedule(player, 4, p -> lunge(p, lungeDir, 0.20, 0.01));
        schedule(player, 9, p -> lunge(p, lungeDir, 0.12, 0.0));

        float total = RED_RATIO[tier - 1] * ratioMult * SkillUpgradeHelper.orbMultiplier(player, SignalOrb.RED);
        if (lightning) {
            int[] ticks = RED_HIT_TICKS_TRIPLE;
            for (int i = 0; i < ticks.length; i++) {
                final float per = total / ticks.length;
                final boolean first = i == 0;
                final boolean last = i == ticks.length - 1;
                schedule(player, ticks[i], p -> {
                    List<LivingEntity> targets = SkillUtils.sectorTargets(p, 3.5, 0.5);
                    for (LivingEntity target : targets) {
                        dealLightning(p, target, per, state, false);
                        if (first) {
                            applyDawnBlade(p, target, state);
                        }
                        if (last && pull) {
                            Vec3 dir = p.position().subtract(target.position()).normalize().scale(0.6).add(0, 0.2, 0);
                            target.setDeltaMovement(dir);
                            target.hurtMarked = true;
                        }
                    }
                    if (first && !targets.isEmpty()) {
                        spawnShouji11(p, targets.get(0));
                    }
                });
            }
        } else {
            int[] ticks = RED_HIT_TICKS_DOUBLE;
            for (int i = 0; i < ticks.length; i++) {
                final float per = total / ticks.length;
                final boolean first = i == 0;
                schedule(player, ticks[i], p -> {
                    List<LivingEntity> targets = SkillUtils.sectorTargets(p, 3.5, 0.5);
                    for (LivingEntity target : targets) {
                        SkillCombatHandler.dealBonusPhysical(p, target, per);
                        if (first) {
                            applyDawnBlade(p, target, state);
                        }
                    }
                    if (first && !targets.isEmpty()) {
                        spawnShouji11(p, targets.get(0));
                    }
                });
            }
        }
        if (finisher) {

            finisherUntil.put(player.getUUID(), player.level().getGameTime() + FINISHER_HOLD_WINDOW);
        }
    }

    private static void spawnShouji11(ServerPlayer player, LivingEntity target) {
        Vec3 tc = target.position().add(0, target.getBbHeight() * 0.5, 0);
        SkillUtils.sendPgrFx(player, "r2_attack11shouji", tc.x, tc.y, tc.z, target.getYRot(), 0);
    }

    private void castFinisher(ServerPlayer player, SkillState state) {
        Vec3 dir = horizontalLook(player);
        lunge(player, dir, 2.4, 0.12);
        SkillUtils.sendPgrFx(player, "r2_atk06juhedilie", player.getX(), player.getY(), player.getZ(), player.getYRot(), 0);
        ModSounds.play(player.level(), player.getX(), player.getY(), player.getZ(), ModSounds.LD_IAIDO.get(), 1.0f, 1.0f);

        schedule(player, 3, p -> {
            List<LivingEntity> targets = SkillUtils.sectorTargets(p, 5.0, 0.5);
            for (LivingEntity target : targets) {
                dealLightning(p, target, LEAP_FINISHER_RATIO, state, false);
                Vec3 c = target.position().add(0, target.getBbHeight() * 0.5, 0);
                SkillUtils.sendPgrFx(p, "r2_atk06juhehit01", c.x, c.y, c.z, target.getYRot(), 0);
                SkillUtils.sendPgrFx(p, "r2_atk06juhehit", c.x, c.y, c.z, target.getYRot(), 0);
                ModSounds.play(p.level(), c.x, c.y, c.z, ModSounds.LD_IMP_IAIDO_1.get(), 0.7f, 1.0f);
            }
        });
    }

    @Override
    public void onAttackHold(ServerPlayer player, SkillState state, boolean pressed) {
        UUID id = player.getUUID();
        if (pressed) {
            holdStart.put(id, player.level().getGameTime());
            holdFired.remove(id);
        } else {
            holdStart.remove(id);
            holdFired.remove(id);
        }
    }

    private boolean tickFinisherHold(ServerPlayer player, SkillState state) {
        UUID id = player.getUUID();
        Long until = finisherUntil.get(id);
        if (until == null) {
            return false;
        }
        long now = player.level().getGameTime();
        if (now > until) {
            finisherUntil.remove(id);
            return false;
        }
        Long start = holdStart.get(id);
        if (start == null || holdFired.contains(id) || now - start < HOLD_MIN_TICKS) {
            return false;
        }
        if (SkillUtils.leap(player) < LEAP_RED_FINISHER || state.getDawnBladeTicks() <= 0) {
            return false;
        }

        if (start < until - FINISHER_HOLD_WINDOW - 5) {
            return false;
        }
        holdFired.add(id);
        finisherUntil.remove(id);
        castFinisher(player, state);
        return true;
    }

    private void castYellow(ServerPlayer player, SkillState state, int tier) {
        Vec3 look = horizontalLook(player);
        Vec3 center = player.position().add(look.scale(2.0));

        boolean dawn = state.getDawnBladeTicks() > 0;
        boolean high = tier >= 3;
        String castFx = high ? (dawn ? "r2_attack33ex" : "r2_attack33") : (dawn ? "r2_attack31ex" : "r2_attack31");
        SkillUtils.sendPgrFx(player, castFx, player.getX(), player.getY(), player.getZ(), player.getYRot(), 0);

        ModSounds.play(player.level(), player.getX(), player.getY(), player.getZ(),
                dawn ? (high ? ModSounds.LD_YELLOWEX_3.get() : ModSounds.LD_YELLOWEX_1.get())
                     : (high ? ModSounds.LD_YELLOW_3_START.get() : ModSounds.LD_YELLOW_1_START.get()),
                1.0f, 1.0f);

        String fieldFx = tier == 1 ? "r2_attack31dandao" : (tier == 2 ? "r2_attack32dandao" : "r2_attack33dandao");
        schedule(player, YELLOW_SWING, p -> {

            lunge(p, look, 0.22, 0.0);
        });
        schedule(player, YELLOW_FIELD, p -> {
            SkillUtils.sendPgrFx(p, fieldFx, center.x, center.y, center.z, p.getYRot(), 0);

            ModSounds.play(p.level(), center.x, center.y, center.z,
                    dawn ? (high ? ModSounds.LD_YELLOWEX_3.get() : ModSounds.LD_YELLOWEX_1.get())
                         : (high ? ModSounds.LD_YELLOW_3_FIELD.get() : ModSounds.LD_YELLOW_1_FIELD.get()),
                    0.95f, 1.0f);

            FIELDS.put(p.getUUID(), new ThunderField(center.x, center.y, center.z, FIELD_RADIUS,
                    FIELD_DURATION[tier - 1], FIELD_RATIO[tier - 1]));
        });

        schedule(player, YELLOW_CAST_HIT, p -> {
            List<LivingEntity> targets = SkillUtils.sectorTargets(p, 3.0, 0.4);
            for (LivingEntity target : targets) {
                SkillCombatHandler.dealBonusPhysical(p, target,
                        YELLOW_RATIO[tier - 1] * SkillUpgradeHelper.orbMultiplier(p, SignalOrb.YELLOW));
                addMark(p, target, 1);
                applyDawnBlade(p, target, state);
                Vec3 tc = target.position().add(0, target.getBbHeight() * 0.5, 0);
                SkillUtils.sendPgrFx(p, "r2_attack31shouji", tc.x, tc.y, tc.z, target.getYRot(), 0);
            }
        });
    }

    private void castBlue(ServerPlayer player, SkillState state, int tier) {
        boolean dawn = state.getDawnBladeTicks() > 0;
        boolean high = tier >= 3;

        String castFx = high ? (dawn ? "r2_attack23ex" : "r2_attack23") : (dawn ? "r2_attack21ex" : "r2_attack21");
        SkillUtils.sendPgrFx(player, castFx, player.getX(), player.getY(), player.getZ(), player.getYRot(), 0);

        ModSounds.play(player.level(), player.getX(), player.getY(), player.getZ(),
                dawn ? (high ? ModSounds.LD_BLUEEX_3.get() : ModSounds.LD_BLUEEX_1.get())
                     : (high ? ModSounds.LD_BLUE_3.get() : ModSounds.LD_BLUE_1.get()),
                1.0f, 1.0f);

        schedule(player, BLUE_HIT, p -> {
            ModSounds.play(p.level(), p.getX(), p.getY(), p.getZ(), ModSounds.LD_EXELEC.get(), 0.85f, 1.0f);
            List<LivingEntity> targets = SkillUtils.sectorTargets(p, 8.0, 0.5);
            for (LivingEntity target : targets) {
                dealLightning(p, target, BLUE_THRUST_RATIO[tier - 1], state, false);
                addMark(p, target, 1);
                applyDawnBlade(p, target, state);
                Vec3 tc = target.position().add(0, target.getBbHeight() * 0.5, 0);
                SkillUtils.sendPgrFx(p, "r2_attack21shouji02", tc.x, tc.y, tc.z, target.getYRot(), 0);
            }
        });

        schedule(player, BLUE_PULL, p -> {
            List<LivingEntity> targets = SkillUtils.sectorTargets(p, 11.0, 0.5);
            for (LivingEntity target : targets) {
                if (!target.isAlive()) {
                    continue;
                }
                SkillCombatHandler.dealBonusPhysical(p, target,
                        BLUE_PULL_RATIO[tier - 1] * SkillUpgradeHelper.orbMultiplier(p, SignalOrb.BLUE));
                Vec3 pull = p.position().subtract(target.position()).normalize().scale(1.15).add(0, 0.3, 0);
                target.setDeltaMovement(pull);
                target.hurtMarked = true;
            }
        });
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
            lunge(player, horizontalLook(player), 0.45, player.getDeltaMovement().y);
            return;
        }
        schedule(player, 1, p -> dashStep(p, from, end, 0.55f));
        schedule(player, 2, p -> dashStep(p, from, end, 1.0f));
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

    private static void dashStep(ServerPlayer player, Vec3 from, Vec3 arrival, float frac) {
        Vec3 want = from.add(arrival.subtract(from).scale(frac));
        Vec3 cur = player.position();
        if (want.distanceToSqr(cur) < 1.0E-4) {
            return;
        }
        player.teleportTo(want.x, arrival.y, want.z);
        player.setDeltaMovement(0.0, 0.0, 0.0);
        player.hurtMarked = true;
    }

    @Override
    public void onUltimateKey(ServerPlayer player, SkillState state) {
        if (state.getEnergy() < ULT_COST) {
            player.displayClientMessage(net.minecraft.network.chat.Component.translatable(
                    "message.icy_punishing.ult_not_ready"), true);
            return;
        }
        state.setEnergy(state.getEnergy() - ULT_COST);

        state.setDawnBladeTicks(DAWN_BLADE_DURATION);
        int leap = SkillUtils.leap(player);
        if (leap >= LEAP_ULT_SHADOW) {

            state.setUltShadowTicks(WEAPON_ULT_DURATION);
        }
        if (leap >= LEAP_ULT_REFUND) {

            state.setUltRefundTicks(LEAP_REFUND_DURATION);
        }
        if (SkillUtils.ascension(player) >= 3) {
            state.setDawnExtraTicks(SSS_PLUS_DURATION);
        }

        double px = player.getX(), py = player.getY(), pz = player.getZ();
        float yaw = player.getYRot();
        float ultCap = DAWN_BLADE_DURATION / 20.0f;
        SkillUtils.sendPgrFx(player, "r2_attack51", px, py, pz, yaw, player.getId(), ultCap);
        SkillUtils.sendPgrFx(player, "r2_attack52", px, py, pz, yaw, player.getId(), ultCap);

        SkillUtils.sendPgrFx(player, "r2_attack51pingmu", px, py, pz, yaw, player.getId());
        spawnWeaponBuff(player, state.getDawnBladeTicks());

        ModSounds.play(player.level(), px, py, pz, ModSounds.LD_ULT.get(), 1.0f, 1.0f);

        lunge(player, horizontalLook(player), 0.35, 0.2);
        schedule(player, ULT_OPEN, p -> {
            ModSounds.play(p.level(), p.getX(), p.getY(), p.getZ(), ModSounds.LD_ULT_NERF_1.get(), 1.0f, 1.0f);
            lunge(p, horizontalLook(p), 0.2, 0.0);
        });
        schedule(player, ULT_FINISH, p -> {
            ModSounds.play(p.level(), p.getX(), p.getY(), p.getZ(), ModSounds.LD_ULT_NERF_4.get(), 1.05f, 1.0f);
            ModSounds.play(p.level(), p.getX(), p.getY(), p.getZ(), ModSounds.LD_ULT_WINGS.get(), 0.6f, 1.0f);
        });
        SkillUtils.sync(player);
    }

    private void spawnWeaponBuff(ServerPlayer player, int remainingTicks) {
        weaponBuffTick.put(player.getUUID(), player.level().getGameTime());

        float cap = Math.max(0.4f, remainingTicks / 20.0f);
        SkillUtils.sendPgrFx(player, "r2_attack51wuqibuff",
                player.getX(), player.getY(), player.getZ(), player.getYRot(), -player.getId(), cap);
    }

    @Override
    public void onMeleeHit(ServerPlayer player, LivingEntity target, float dealtDamage, SkillState state) {
        long gameTime = player.level().getGameTime();
        state.setLastCombatGameTime(gameTime);

        if (state.isCombatMode()) {
            state.addEnergy(ENERGY_PER_HIT);
            state.addOrb(SignalOrb.random(player.getRandom()));
        }

        SkillCombatHandler.dealBonusPhysical(player, target, NORMAL_COMBO_BONUS);

        Long lastBasic = lastBasicTick.get(player.getUUID());
        int stage = (lastBasic != null && gameTime - lastBasic <= 30)
                ? basicStage.getOrDefault(player.getUUID(), 0) + 1 : 1;
        if (stage > 6) {
            stage = 1;
        }
        basicStage.put(player.getUUID(), stage);
        lastBasicTick.put(player.getUUID(), gameTime);
        String attackFx = String.format("r2_attack0%d", stage);
        if (state.getDawnBladeTicks() > 0 && stage < 6) {

            attackFx = attackFx + "ex";
        }
        SkillUtils.sendPgrFx(player, attackFx, player.getX(), player.getY(), player.getZ(), player.getYRot(), 0);

        ModSounds.play(player.level(), player.getX(), player.getY(), player.getZ(),
                state.getDawnBladeTicks() > 0 ? ModSounds.ldEct(stage) : ModSounds.ldNml(stage), 1.0f, 1.0f);
        Vec3 hitCenter = target.position().add(0, target.getBbHeight() * 0.55, 0);

        String shoujiFx = stage == 2
                ? ((gameTime & 1L) == 0L ? "r2_attack02shouji01" : "r2_attack02shouji02")
                : String.format("r2_attack0%dshouji", stage);
        SkillUtils.sendPgrFx(player, shoujiFx,
                hitCenter.x, hitCenter.y, hitCenter.z, target.getYRot(), 0);

        if (stage >= 6) {
            thrustBehind(player, target);
        } else {
            double stepSpeed = stage == 5 ? 0.50 : 0.26;
            lunge(player, horizontalLook(player), stepSpeed, player.getDeltaMovement().y);
        }

        if (state.getThunderChargeTicks() > 0) {
            thunderStrike(player, target, state);
            state.setThunderChargeTicks(0);
        } else {

            int marks = markStacks(target, gameTime);
            float[] chance = SkillUtils.leap(player) >= LEAP_MARK_UP ? MARK_CHANCE_UPGRADED : MARK_CHANCE;
            if (marks > 0 && player.getRandom().nextFloat() < chance[marks - 1]) {
                thunderStrike(player, target, state);
            }
        }

        applyDawnBlade(player, target, state);
        SkillUtils.sync(player);
    }

    private void applyDawnBlade(ServerPlayer player, LivingEntity target, SkillState state) {
        if (state.getDawnBladeTicks() > 0) {
            dealLightning(player, target, DAWN_BLADE_RATIO * SkillUpgradeHelper.ultMultiplier(player), state, false);
        }
    }

    private void thunderStrike(ServerPlayer player, LivingEntity target, SkillState state) {
        int leap = SkillUtils.leap(player);
        float mult = 1.0f;
        if (leap >= LEAP_THUNDER) {
            mult *= 1.0f + LEAP_THUNDER_BONUS;
        }
        boolean upgraded = leap >= LEAP_THUNDER_UPGRADE;
        if (upgraded) {
            mult *= 1.0f + LEAP_THUNDER_UPGRADE_BONUS;
        }
        dealLightning(player, target, THUNDER_RATIO * mult, state, true);
        Vec3 pos = target.position();
        Vec3 center = pos.add(0, target.getBbHeight() * 0.5, 0);

        SkillUtils.sendPgrFx(player, upgraded ? "r2_beidongex" : "r2_beidong",
                center.x, center.y, center.z, target.getYRot(), 0);
        ModSounds.play(player.level(), center.x, center.y, center.z, ModSounds.CM_LUOLEI.get(), 0.8f, 1.0f);
    }

    private void dealLightning(ServerPlayer player, LivingEntity target, float ratio,
                               SkillState state, boolean thunder) {
        float mult = 1.0f + WEAPON_LIGHTNING_STACK * state.getLightningStacks();
        int asc = SkillUtils.ascension(player);
        if (asc >= 1 && isInsideField(player, target)) {
            mult *= 1.0f + SS_FIELD_BONUS;
        }
        if (thunder && asc >= 2) {
            mult *= 1.0f + SSS_THUNDER_BONUS;
        }
        SkillCombatHandler.dealBonusLightning(player, target, ratio * mult);

        state.setLightningStacks(Math.min(WEAPON_LIGHTNING_MAX, state.getLightningStacks() + 1));
        state.setLightningTicks(WEAPON_LIGHTNING_DURATION);
    }

    @Override
    public float modifyNormalAttackDamage(ServerPlayer player, SkillState state, float damage) {
        return damage * extraMultiplier(state);
    }

    @Override
    public float modifySkillDamage(ServerPlayer player, SkillState state, float damage) {
        return damage * extraMultiplier(state);
    }

    private float extraMultiplier(SkillState state) {
        float mult = 1.0f;
        if (state.getDawnExtraTicks() > 0) {
            mult *= 1.0f + SSS_PLUS_EXTRA;
        }
        if (state.getUltShadowTicks() > 0) {
            mult *= 1.0f + WEAPON_ULT_EXTRA;
        }
        return mult;
    }

    @Override
    public void onPlayerTick(ServerPlayer player, SkillState state) {
        boolean dirty = false;
        int leap = SkillUtils.leap(player);

        if (tickFinisherHold(player, state)) {
            dirty = true;
        }

        boolean backline = leap >= LEAP_BACKLINE && !state.isCombatMode();
        if (state.getDawnBladeTicks() > 0 && !backline) {
            state.setDawnBladeTicks(state.getDawnBladeTicks() - 1);
            if (state.getDawnBladeTicks() == 0) {
                dirty = true;
            }
        }
        if (state.getLightningTicks() > 0) {
            state.setLightningTicks(state.getLightningTicks() - 1);
            if (state.getLightningTicks() == 0) {
                state.setLightningStacks(0);
                dirty = true;
            }
        }
        if (state.getUltShadowTicks() > 0) {
            state.setUltShadowTicks(state.getUltShadowTicks() - 1);
            if (state.getUltShadowTicks() == 0) {
                dirty = true;
            }
        }
        if (state.getDawnExtraTicks() > 0) {
            state.setDawnExtraTicks(state.getDawnExtraTicks() - 1);
            if (state.getDawnExtraTicks() == 0) {
                dirty = true;
            }
        }
        if (state.getThunderChargeTicks() > 0) {
            state.setThunderChargeTicks(state.getThunderChargeTicks() - 1);
        }
        if (state.getUltRefundTicks() > 0) {
            state.setUltRefundTicks(state.getUltRefundTicks() - 1);
            if (state.getUltRefundTicks() % LEAP_REFUND_INTERVAL == 0) {
                state.addEnergy(LEAP_REFUND_ENERGY);
                dirty = true;
            }
        }
        if (state.getDodgeCooldownTicks() > 0) {
            state.setDodgeCooldownTicks(state.getDodgeCooldownTicks() - 1);
        }
        if (state.getSuperArmorTicks() > 0) {
            state.setSuperArmorTicks(state.getSuperArmorTicks() - 1);
        }
        if (state.getDawnBladeTicks() > 0) {

            long nowTick = player.level().getGameTime();
            Long lastBuff = weaponBuffTick.get(player.getUUID());
            if (lastBuff == null || nowTick - lastBuff >= 130L) {
                spawnWeaponBuff(player, state.getDawnBladeTicks());
            }
        } else {
            weaponBuffTick.remove(player.getUUID());
        }

        if (tickField(player, state)) {
            dirty = true;
        }

        if (dirty) {
            SkillUtils.sync(player);
        } else if (player.level().getGameTime() % 5 == 0
                && (state.getDawnBladeTicks() > 0 || state.getLightningTicks() > 0
                    || state.getUltShadowTicks() > 0 || state.getDawnExtraTicks() > 0
                    || state.getDodgeCooldownTicks() > 0)) {
            SkillUtils.sync(player);
        }
    }

    private boolean tickField(ServerPlayer player, SkillState state) {
        ThunderField field = FIELDS.get(player.getUUID());
        if (field == null) {
            return false;
        }
        field.ticksLeft--;
        field.pulseTicks--;

        if (field.pulseTicks <= 0) {
            field.pulseTicks = 20;
            if (field.ticksLeft >= 0) {
                pulseField(player, field, state);
            }
        }
        if (field.ticksLeft <= 0) {
            FIELDS.remove(player.getUUID());
            return true;
        }
        return false;
    }

    private void pulseField(ServerPlayer player, ThunderField field, SkillState state) {
        AABB box = new AABB(field.x - field.radius, field.y - 1.5, field.z - field.radius,
                field.x + field.radius, field.y + 2.5, field.z + field.radius);
        List<LivingEntity> targets = player.level().getEntitiesOfClass(LivingEntity.class, box);
        for (LivingEntity target : targets) {
            if (target == player || !target.isAlive()) {
                continue;
            }
            if (target.position().distanceToSqr(field.x, field.y, field.z) > field.radius * field.radius) {
                continue;
            }
            dealLightning(player, target, field.ratio, state, false);
            addMark(player, target, 1);

            Vec3 tc = target.position().add(0, target.getBbHeight() * 0.5, 0);
            SkillUtils.sendPgrFx(player, "r2_attack31shouji", tc.x, tc.y, tc.z, target.getYRot(), 0);
        }
    }

    private boolean isInsideField(ServerPlayer player, LivingEntity target) {
        ThunderField field = FIELDS.get(player.getUUID());
        if (field == null) {
            return false;
        }
        return target.position().distanceToSqr(field.x, field.y, field.z) <= field.radius * field.radius;
    }

    private void addMark(ServerPlayer player, LivingEntity target, int stacks) {
        long now = target.level().getGameTime();
        MarkData old = MARKS.get(target.getUUID());
        int oldStacks = old != null && old.expireTime > now ? old.stacks : 0;
        long oldExpire = old != null && old.expireTime > now ? old.expireTime : 0L;
        int value = Math.min(MARK_MAX, oldStacks + stacks);
        MARKS.put(target.getUUID(), new MarkData(value, now + MARK_DURATION_TICKS));
        if (value != oldStacks || oldExpire - now <= 70L) {
            Vec3 c = target.position().add(0, target.getBbHeight() * 0.75, 0);

            SkillUtils.sendPgrFx(player, "r2_biaoji0" + value, c.x, c.y, c.z, target.getYRot(),
                    com.icypunishing.client.pgrfx.PgrFxInstance.FOLLOW_ENTITY_BASE + target.getId());
        }
    }

    private int markStacks(LivingEntity target, long now) {
        MarkData data = MARKS.get(target.getUUID());
        if (data == null) {
            return 0;
        }
        if (data.expireTime <= now) {
            MARKS.remove(target.getUUID());
            return 0;
        }
        return Math.min(MARK_MAX, data.stacks);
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
            p.addEffect(new MobEffectInstance(
                    com.icypunishing.registry.ModEffects.HYPER_CALCULATION_SPACE,
                    HYPER_SPACE_DURATION, 0, false, false, true));
            for (int i = 0; i < PERFECT_DODGE_ORB_REWARD; i++) {
                state.addOrb(SignalOrb.random(p.getRandom()));
            }
            ModSounds.play(p.level(), p.getX(), p.getY(), p.getZ(), ModSounds.LD_FLASH.get(), 0.9f, 1.0f);
            SkillUtils.sendPgrFx(p, "r2_move2", p.getX(), p.getY(), p.getZ(), p.getYRot(), 0);
            castQte(p, state);
            SkillUtils.sync(p);
        });
        Vec3 look = player.getLookAngle();
        double x = look.x;
        double z = look.z;
        double len = Math.sqrt(x * x + z * z);
        if (len < 1.0E-4) {
            x = 0.0f;
            z = -1.0f;
            len = 1.0f;
        }
        player.setDeltaMovement(x / len * DODGE_SPEED, Math.max(player.getDeltaMovement().y, 0.15),
                z / len * DODGE_SPEED);
        player.hurtMarked = true;
        player.invulnerableTime = DODGE_IFRAMES;
        ModSounds.play(player.level(), player.getX(), player.getY(), player.getZ(), ModSounds.LD_FLASH.get(), 0.7f, 0.92f);
        SkillUtils.sendPgrFx(player, "r2_move1", player.getX(), player.getY(), player.getZ(), player.getYRot(), 0);
    }

    private void castQte(ServerPlayer player, SkillState state) {
        Vec3 center = player.position();
        float yaw = player.getYRot();
        double px = center.x, py = center.y, pz = center.z;
        SkillUtils.sendPgrFx(player, "r2_qte", px, py, pz, yaw, 0);
        SkillUtils.sendPgrFx(player, "r2_qteguadianswordcase", px, py, pz, yaw, 0);
        ModSounds.play(player.level(), px, py, pz, ModSounds.LD_QTE.get(), 1.0f, 1.0f);
        SkillUtils.schedule(player, 20, p -> ModSounds.play(p.level(), px, py, pz,
                ModSounds.LD_QTE_WUQI.get(), 0.75f, 1.0f));

        int[] waveTicks = {4, 20, 46};
        String[] waveFx = {"r2_qteshouji01", "r2_qteshouji02", "r2_qteshouji03"};
        for (int w = 0; w < waveTicks.length; w++) {
            final int wave = w;
            SkillUtils.schedule(player, waveTicks[w], p -> {
                if (wave == 0) {
                    ModSounds.play(p.level(), center.x, center.y, center.z,
                            ModSounds.LD_QTE_SHOUJI_1.get(), 0.6f, 1.0f);
                } else if (wave == 1) {
                    ModSounds.play(p.level(), center.x, center.y, center.z,
                            ModSounds.LD_QTE_SHOUJI_2.get(), 0.85f, 1.0f);
                } else {
                    ModSounds.play(p.level(), center.x, center.y, center.z,
                            ModSounds.LD_QTE_SHOUJI_3.get(), 0.95f, 1.0f);
                }
                for (LivingEntity target : qteTargets(p, center, 5.5)) {
                    SkillCombatHandler.dealBonusPhysical(p, target, 0.70f);
                    dealLightning(p, target, 1.90f, state, false);
                    Vec3 tc = target.position().add(0, target.getBbHeight() * 0.5, 0);
                    SkillUtils.sendPgrFx(p, waveFx[wave], tc.x, tc.y, tc.z, target.getYRot(), 0);
                }
            });
        }
    }

    private static List<LivingEntity> qteTargets(ServerPlayer player, Vec3 center, double radius) {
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

    @Override
    public void onUnequip(ServerPlayer player, SkillState state) {
        FIELDS.remove(player.getUUID());
        basicStage.remove(player.getUUID());
        lastBasicTick.remove(player.getUUID());
        weaponBuffTick.remove(player.getUUID());
        finisherUntil.remove(player.getUUID());
        holdStart.remove(player.getUUID());
        holdFired.remove(player.getUUID());
        SkillUtils.clearScheduled(player);
        state.setLightningStacks(0);
        state.setLightningTicks(0);
        state.setDawnBladeTicks(0);
        state.setUltShadowTicks(0);
        state.setDawnExtraTicks(0);
        state.setThunderChargeTicks(0);
        state.setUltRefundTicks(0);
        SkillUtils.sync(player);
    }

    private record MarkData(int stacks, long expireTime) {
    }

    private static final class ThunderField {
        final double x;
        final double y;
        final double z;
        final double radius;
        final float ratio;
        int ticksLeft;
        int pulseTicks = 20;

        ThunderField(double x, double y, double z, double radius, int ticksLeft, float ratio) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.radius = radius;
            this.ticksLeft = ticksLeft;
            this.ratio = ratio;
        }
    }
}
