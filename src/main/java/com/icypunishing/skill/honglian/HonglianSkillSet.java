package com.icypunishing.skill.honglian;

import com.icypunishing.event.SkillCombatHandler;
import com.icypunishing.skill.CharacterSkillSet;
import com.icypunishing.skill.SignalOrb;
import com.icypunishing.skill.SkillState;
import com.icypunishing.skill.SkillUpgradeHelper;
import com.icypunishing.skill.SkillUtils;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import com.icypunishing.registry.ModSounds;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class HonglianSkillSet implements CharacterSkillSet {

    static final float[] RED_RATIO = {2.6672f, 5.3332f, 8.00f};
    static final float[] YELLOW_RATIO = {1.50f, 3.00f, 4.50f};
    static final float[] BLUE_RATIO = {1.00f, 2.00f, 3.00f};
    static final float[] BLUE_FIRE_RATIO = {0.10f, 0.15f, 0.20f};
    static final int[] BLUE_DURATION = {80, 80, 120};

    static final int ENERGY_PER_HIT = 2;
    static final int ENERGY_PER_ORB = 8;

    static final float ULT_SLASH_RATIO = 1.40f;
    static final int ULT_SLASH_COUNT = HonglianUltTimeline.SLASH_TICKS.length - 1;
    static final float ULT_FINAL_RATIO = 10.00f;
    static final byte[] ULT_SLASH_STYLES = {0, 3, 4, 7, 0};

    static final float BURST_HIT_RATIO = 1.35f;
    static final float SS_AIRBORNE_RATIO = 0.20f;
    static final float SSS_BURST_BONUS = 0.15f;

    static final float RAGE_NORMAL_BONUS = 0.10f;
    static final float RAGE_STACK_BONUS = 0.05f;
    static final int RAGE_MAX_STACKS = 5;
    static final int RAGE_DURATION = 40;

    static final long DODGE_COOLDOWN = 30L;
    static final float DODGE_SPEED = 1.15f;
    static final int DODGE_IFRAMES = 12;
    static final long PERFECT_DODGE_WINDOW = 8L;
    static final int HYPER_SPACE_DURATION = 60;
    static final int PERFECT_DODGE_ORB_REWARD = 2;

    private static final String TAG_PROJECTION = "icy_punishing_projection";
    private static final int CORE_FX_INTERVAL = 6;
    private final Map<UUID, ItemStack> stashedOffhand = new ConcurrentHashMap<>();
    private final Map<UUID, UltimateTask> ultimateTasks = new ConcurrentHashMap<>();
    private final Map<UUID, Long> lastCoreFxTick = new ConcurrentHashMap<>();
    private final Map<UUID, Integer> basicStage = new ConcurrentHashMap<>();
    private final Map<UUID, Long> lastBasicTick = new ConcurrentHashMap<>();
    private final Map<UUID, Integer> burstStage = new ConcurrentHashMap<>();
    private final Map<UUID, String> blueWuqi = new ConcurrentHashMap<>();
    private final Map<UUID, Long> weaponRefreshTick = new ConcurrentHashMap<>();
    private final Map<UUID, Long> buffSpawnTick = new ConcurrentHashMap<>();

    @Override
    public String getModelId() {
        return "honglian";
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
        long gameTime = player.level().getGameTime();
        boolean tripleWindow = gameTime - state.getLastTripleGameTime() <= 80;
        if (consumed >= 3) {
            state.setLastTripleGameTime(gameTime);
            tripleWindow = true;
        }
        state.addEnergy(consumed * ENERGY_PER_ORB);

        if (color == SignalOrb.RED && tripleWindow) {
            boolean wasBurst = state.getBurstTicks() > 0;
            state.setBurstTicks(80);
            if (!wasBurst) {
                equipProjection(player);

                spawnBuff(player);
                ModSounds.play(player.level(), player.getX(), player.getY(), player.getZ(),
                        ModSounds.HL_DUALBLADE.get(), 0.9f, 1.0f);
            }
        }

        switch (color) {
            case RED -> castRed(player, state, tier);
            case YELLOW -> castYellow(player, state, tier);
            case BLUE -> castBlue(player, state, tier);
        }
        SkillUtils.sync(player);
    }

    private void applyFireIfActive(ServerPlayer player, LivingEntity target, SkillState state) {
        if (state.getFireBuffTicks() > 0) {
            SkillCombatHandler.dealBonusFire(player, target, state.getFireRatio());
        }
    }

    private void castRed(ServerPlayer player, SkillState state, int tier) {
        Vec3 look = player.getLookAngle().normalize();
        player.setDeltaMovement(look.scale(0.9).add(0, 0.05, 0));
        player.hurtMarked = true;

        SkillUtils.sendPgrFx(player, "r1_attack21",
                player.getX(), player.getY(), player.getZ(), player.getYRot(), 0);
        ModSounds.play(player.level(), player.getX(), player.getY(), player.getZ(),
                tier >= 3 ? ModSounds.HL_RED_3.get() : ModSounds.HL_RED_1.get(), 1.0f, 1.0f);
        String wuqi = tier >= 3 ? "r1_attack23wuqi" : (tier == 2 ? "r1_attack22wuqi" : "r1_attack21wuqi");
        spawnWeaponFx(player, wuqi);

        SkillUtils.schedule(player, 4, p -> {
            List<LivingEntity> targets = SkillUtils.sectorTargets(p, 3.5, 0.5);
            for (LivingEntity target : targets) {
                SkillCombatHandler.dealBonusPhysical(p, target,
                        RED_RATIO[tier - 1] * SkillUpgradeHelper.orbMultiplier(p, SignalOrb.RED));
                applyFireIfActive(p, target, state);
                Vec3 pull = p.position().subtract(target.position()).normalize().scale(0.8).add(0, 0.25, 0);
                target.setDeltaMovement(pull);
                target.hurtMarked = true;
            }
        });
    }

    private void castYellow(ServerPlayer player, SkillState state, int tier) {
        Vec3 look = player.getLookAngle().normalize();
        player.setDeltaMovement(look.scale(0.4));
        player.hurtMarked = true;

        boolean high = tier >= 3;
        SkillUtils.sendPgrFx(player, high ? "r1_attack33" : "r1_attack31",
                player.getX(), player.getY(), player.getZ(), player.getYRot(), 0);
        ModSounds.play(player.level(), player.getX(), player.getY(), player.getZ(),
                high ? ModSounds.HL_YELLOW_3.get() : ModSounds.HL_YELLOW_1.get(), 1.0f, 1.0f);
        SkillUtils.sendPgrFx(player, high ? "r1_attack33dilie" : "r1_attack31dilie",
                player.getX(), player.getY(), player.getZ(), player.getYRot(), 0);

        SkillUtils.schedule(player, 3, p -> {
            List<LivingEntity> targets = SkillUtils.sectorTargets(p, 3.0, 0.5);
            for (LivingEntity target : targets) {
                SkillCombatHandler.dealBonusPhysical(p, target,
                        YELLOW_RATIO[tier - 1] * SkillUpgradeHelper.orbMultiplier(p, SignalOrb.YELLOW));
                applyFireIfActive(p, target, state);
                Vec3 cur = target.getDeltaMovement();
                target.setDeltaMovement(cur.x, 0.6, cur.z);
                target.hurtMarked = true;
            }
            if (!high && !targets.isEmpty()) {
                LivingEntity t = targets.get(0);
                SkillUtils.sendPgrFx(p, "r1_attack31shouji", t.getX(), t.getY(), t.getZ(), t.getYRot(), 0);
            }
            ModSounds.play(p.level(), p.getX(), p.getY(), p.getZ(),
                    high ? ModSounds.HL_YELLOW_3_DILIE.get() : ModSounds.HL_YELLOW_1_DILIE.get(), 0.9f, 1.0f);
        });
    }

    private void castBlue(ServerPlayer player, SkillState state, int tier) {

        String wuqi = (state.getBurstTicks() > 0 && tier >= 3) ? "r1_attack44wuqi"
                : (tier >= 3 ? "r1_attack43wuqi" : (tier == 2 ? "r1_attack42wuqi" : "r1_attack41wuqi"));
        blueWuqi.put(player.getUUID(), wuqi);
        weaponRefreshTick.put(player.getUUID(), player.level().getGameTime());
        spawnWeaponFx(player, wuqi);
        List<LivingEntity> targets = SkillUtils.sectorTargets(player, 3.0, 0.5);
        for (LivingEntity target : targets) {
            SkillCombatHandler.dealBonusPhysical(player, target,
                    BLUE_RATIO[tier - 1] * SkillUpgradeHelper.orbMultiplier(player, SignalOrb.BLUE));
        }
        state.setFireBuffTicks(BLUE_DURATION[tier - 1]);
        state.setFireRatio(BLUE_FIRE_RATIO[tier - 1] * SkillUpgradeHelper.orbMultiplier(player, SignalOrb.BLUE));
        ModSounds.play(player.level(), player.getX(), player.getY(), player.getZ(),
                tier >= 3 ? ModSounds.HL_BLUE_3.get() : ModSounds.HL_BLUE_1.get(), 1.0f, 1.0f);
    }

    @Override
    public void onUltimateKey(ServerPlayer player, SkillState state) {
        if (state.getEnergy() < SkillState.MAX_ENERGY) {
            player.displayClientMessage(Component.translatable("message.icy_punishing.ult_not_ready"), true);
            return;
        }
        if (ultimateTasks.containsKey(player.getUUID())) {
            return;
        }
        state.setEnergy(0);
        UltimateTask task = new UltimateTask();
        task.nextTick = player.level().getGameTime() + HonglianUltTimeline.SLASH_TICKS[0];
        ultimateTasks.put(player.getUUID(), task);

        state.startUltLock(HonglianUltTimeline.LOCK_TICKS, player.getX(), player.getY(), player.getZ());
        player.setDeltaMovement(Vec3.ZERO);
        player.hurtMarked = true;
        SkillUtils.sendUltStart(player, "honglian");

        SkillUtils.sendPgrFx(player, "r1_attack51", player.getX(), player.getY(), player.getZ(),
                player.getYRot(), player.getId());
        SkillUtils.sendPgrFx(player, "r1_attack51start", player.getX(), player.getY(), player.getZ(),
                player.getYRot(), player.getId());
        SkillUtils.sendPgrFx(player, "r1_eye", player.getX(), player.getY(), player.getZ(),
                player.getYRot(), player.getId());
        ModSounds.play(player.level(), player.getX(), player.getY(), player.getZ(), ModSounds.HL_ULT_START.get(), 1.0f, 1.0f);

        SkillUtils.schedule(player, HonglianUltTimeline.SLASH_TICKS[0], p -> ModSounds.play(p.level(),
                p.getX(), p.getY(), p.getZ(), ModSounds.HL_ULT_SWORDARRAY.get(), 0.85f, 1.0f));
        SkillUtils.sync(player);
    }

    @Override
    public void onMeleeHit(ServerPlayer player, LivingEntity target, float dealtDamage, SkillState state) {
        long gameTime = player.level().getGameTime();
        state.setLastCombatGameTime(gameTime);
        int asc = SkillUtils.ascension(player);

        state.setRageStacks(Math.min(RAGE_MAX_STACKS, state.getRageStacks() + 1));
        state.setRageTicks(RAGE_DURATION);

        if (state.isCombatMode()) {
            state.addEnergy(ENERGY_PER_HIT);

            if (state.getBurstTicks() <= 0) {
                state.addOrb(SignalOrb.random(player.getRandom()));
            }
        }

        if (asc >= 1 && !target.onGround()) {
            SkillCombatHandler.dealBonusPhysical(player, target, SS_AIRBORNE_RATIO);
        }

        if (state.getBurstTicks() > 0) {
            float ratio = BURST_HIT_RATIO * (asc >= 2 ? 1.0f + SSS_BURST_BONUS : 1.0f);

            SkillCombatHandler.dealBonusPhysical(player, target, ratio);
            SkillCombatHandler.dealBonusPhysical(player, target, ratio);
            sendDualSlash(player);
        } else {

            Long last = lastBasicTick.get(player.getUUID());
            int stage = (last != null && gameTime - last <= 30)
                    ? basicStage.getOrDefault(player.getUUID(), 0) + 1 : 1;
            if (stage > 6) {
                stage = 1;
            }
            basicStage.put(player.getUUID(), stage);
            lastBasicTick.put(player.getUUID(), gameTime);
            SkillUtils.sendPgrFx(player, String.format("r1_attack0%d", stage),
                    player.getX(), player.getY(), player.getZ(), player.getYRot(), 0);
            ModSounds.play(player.level(), player.getX(), player.getY(), player.getZ(),
                    ModSounds.hlNml(stage), 1.0f, 1.0f);
        }

        if (state.getFireBuffTicks() > 0) {
            SkillCombatHandler.dealBonusFire(player, target, state.getFireRatio());
            target.igniteForSeconds(2);
        }

        SkillUtils.sync(player);
    }

    private void sendDualSlash(ServerPlayer player) {

        long now = player.level().getGameTime();
        Long last = lastCoreFxTick.get(player.getUUID());
        if (last == null || now - last >= CORE_FX_INTERVAL) {
            lastCoreFxTick.put(player.getUUID(), now);

            int st = burstStage.merge(player.getUUID(), 1, Integer::sum);
            String fx = (st & 1) == 1 ? "r1_attack11" : "r1_attack13";
            SkillUtils.sendPgrFx(player, fx,
                    player.getX(), player.getY(), player.getZ(), player.getYRot(), 0);
        }
        ModSounds.play(player.level(), player.getX(), player.getY(), player.getZ(),
                ModSounds.hlDual((int) (player.level().getGameTime() & 3)), 0.8f, 1.0f);
    }

    @Override
    public float modifyNormalAttackDamage(ServerPlayer player, SkillState state, float damage) {

        return damage * (1.0f + RAGE_NORMAL_BONUS + RAGE_STACK_BONUS * state.getRageStacks());
    }

    @Override
    public float modifySkillDamage(ServerPlayer player, SkillState state, float damage) {

        return damage * (1.0f + RAGE_STACK_BONUS * state.getRageStacks());
    }

    @Override
    public void onPlayerTick(ServerPlayer player, SkillState state) {
        boolean dirty = false;
        if (state.getBurstTicks() > 0) {
            state.setBurstTicks(state.getBurstTicks() - 1);
            if (state.getBurstTicks() == 0) {
                restoreOffhand(player);
                dirty = true;
            } else {

                enforceProjection(player);
            }
        }
        if (state.getFireBuffTicks() > 0) {
            state.setFireBuffTicks(state.getFireBuffTicks() - 1);
            if (state.getFireBuffTicks() == 0) {
                dirty = true;
            }
        }
        if (state.getRageTicks() > 0) {
            state.setRageTicks(state.getRageTicks() - 1);
            if (state.getRageTicks() == 0) {
                state.setRageStacks(0);
            }
        }
        if (state.getDodgeCooldownTicks() > 0) {
            state.setDodgeCooldownTicks(state.getDodgeCooldownTicks() - 1);
        }
        long tickNow = player.level().getGameTime();
        if (state.getBurstTicks() > 0) {

            Long lastBuff = buffSpawnTick.get(player.getUUID());
            if (lastBuff == null || tickNow - lastBuff >= 55L) {
                spawnBuff(player);
            }
        } else {
            buffSpawnTick.remove(player.getUUID());
        }

        if (state.getFireBuffTicks() > 0) {
            String w = blueWuqi.get(player.getUUID());
            if (w != null) {
                long last = weaponRefreshTick.getOrDefault(player.getUUID(), 0L);
                long period = (w.endsWith("43wuqi") || w.endsWith("44wuqi")) ? 38L : 30L;
                if (tickNow - last >= period) {
                    weaponRefreshTick.put(player.getUUID(), tickNow);
                    spawnWeaponFx(player, w);
                }
            }
        }
        if (dirty) {
            SkillUtils.sync(player);
        } else if (player.level().getGameTime() % 5 == 0
                && (state.getBurstTicks() > 0 || state.getFireBuffTicks() > 0
                    || state.getRageTicks() > 0 || state.getDodgeCooldownTicks() > 0)) {

            SkillUtils.sync(player);
        }

        UltimateTask task = ultimateTasks.get(player.getUUID());
        if (task != null) {
            long now = player.level().getGameTime();
            if (now >= task.nextTick) {
                if (task.slashes < ULT_SLASH_COUNT) {
                    int step = task.slashes;
                    List<LivingEntity> targets = SkillUtils.sectorTargets(player, 4.0, 0.5);
                    for (LivingEntity target : targets) {
                        SkillCombatHandler.dealBonusPhysical(player, target,
                                ULT_SLASH_RATIO * SkillUpgradeHelper.ultMultiplier(player));
                    }

                    ModSounds.play(player.level(), player.getX(), player.getY(), player.getZ(),
                            ModSounds.HL_ULT_SLASH.get(), 0.95f, 1.0f);
                    player.swing(player.getUsedItemHand(), true);
                    task.slashes++;
                    long next = task.slashes < ULT_SLASH_COUNT
                            ? HonglianUltTimeline.SLASH_TICKS[task.slashes]
                            : HonglianUltTimeline.IMPACT_TICK;
                    task.nextTick = now + (next - HonglianUltTimeline.SLASH_TICKS[step]);
                } else {
                    List<LivingEntity> targets = SkillUtils.sectorTargets(player, 4.5, 0.5);
                    for (LivingEntity target : targets) {
                        SkillCombatHandler.dealBonusPhysical(player, target,
                                ULT_FINAL_RATIO * SkillUpgradeHelper.ultMultiplier(player));
                        Vec3 cur = target.getDeltaMovement();
                        target.setDeltaMovement(cur.x, 0.5, cur.z);
                        target.hurtMarked = true;
                    }

                    SkillUtils.sendPgrFx(player, "r1_jianzhen",
                            player.getX(), player.getY(), player.getZ(), player.getYRot(), player.getId());
                    SkillUtils.sendPgrFx(player, "r1_attack51shouji",
                            player.getX(), player.getY(), player.getZ(), player.getYRot(), player.getId());
                    ModSounds.play(player.level(), player.getX(), player.getY(), player.getZ(), ModSounds.HL_ULT_HOUJI.get(), 1.1f, 1.0f);
                    ultimateTasks.remove(player.getUUID());
                }
            }
            if (!player.isAlive()) {
                ultimateTasks.remove(player.getUUID());
            }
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
            p.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                    com.icypunishing.registry.ModEffects.HYPER_CALCULATION_SPACE,
                    HYPER_SPACE_DURATION, 0, false, false, true));
            for (int i = 0; i < PERFECT_DODGE_ORB_REWARD; i++) {
                state.addOrb(SignalOrb.random(p.getRandom()));
            }
            ModSounds.play(p.level(), p.getX(), p.getY(), p.getZ(), ModSounds.HL_FLASH.get(), 0.9f, 1.0f);
            SkillUtils.sendVfx(p, (byte) 2, p.getX(), p.getY() + 1.0, p.getZ(),
                    0.0f, 3.0f, 1.2f, 0x4AD8FF, 420);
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
        double dx = x / len * DODGE_SPEED;
        double dz = z / len * DODGE_SPEED;
        player.setDeltaMovement(dx, Math.max(player.getDeltaMovement().y, 0.15), dz);
        player.hurtMarked = true;
        player.invulnerableTime = DODGE_IFRAMES;
        ModSounds.play(player.level(), player.getX(), player.getY(), player.getZ(), ModSounds.HL_STATE_DUAL.get(), 0.7f, 1.0f);

        SkillUtils.sendVfx(player, (byte) 9,
                player.getX(), player.getY() + 0.9, player.getZ(),
                0.0f, 2.4f, 0.05f, 0x4AD8FF, 220, (byte) 3);
    }

    private void castQte(ServerPlayer player, SkillState state) {
        final int hits = 8;
        final float per = 11.10f / hits;
        SkillUtils.sendPgrFx(player, "r1_buff",
                player.getX(), player.getY() + 1.0, player.getZ(), player.getYRot(), 0);
        ModSounds.play(player.level(), player.getX(), player.getY(), player.getZ(),
                ModSounds.HL_DUALBLADE.get(), 0.95f, 1.0f);
        for (int i = 0; i < hits; i++) {
            final int idx = i;
            final int tick = 3 + i * 3 + (i == hits - 1 ? 2 : 0);
            SkillUtils.schedule(player, tick, p -> {
                String fx = (idx & 1) == 0 ? "r1_attack11" : "r1_attack13";
                SkillUtils.sendPgrFx(p, fx, p.getX(), p.getY(), p.getZ(), p.getYRot(), 0);
                ModSounds.play(p.level(), p.getX(), p.getY(), p.getZ(),
                        idx == hits - 1 ? ModSounds.HL_ULT_SLASH.get() : ModSounds.hlDual(idx), 0.85f, 1.0f);
                for (LivingEntity target : SkillUtils.sectorTargets(p, 5.0, 0.1)) {
                    SkillCombatHandler.dealBonusPhysical(p, target, per);
                    Vec3 tc = target.position().add(0, target.getBbHeight() * 0.5, 0);
                    SkillUtils.sendPgrFx(p, "r1_attack31shouji", tc.x, tc.y, tc.z, target.getYRot(), 0);
                }
            });
        }
    }

    @Override
    public void onUnequip(ServerPlayer player, SkillState state) {
        state.setRageStacks(0);
        state.setRageTicks(0);
        if (state.getBurstTicks() > 0) {
            state.setBurstTicks(0);
            restoreOffhand(player);
            SkillUtils.sync(player);
        } else {
            ItemStack off = player.getOffhandItem();
            if (isProjection(off)) {
                restoreOffhand(player);
            }
        }
    }

    private boolean isProjection(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        return tag.getBoolean(TAG_PROJECTION);
    }

    private ItemStack createProjection(ServerPlayer player) {
        ItemStack main = player.getMainHandItem();
        if (main.isEmpty()) {
            return ItemStack.EMPTY;
        }
        ItemStack copy = main.copy();
        CompoundTag tag = copy.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        tag.putBoolean(TAG_PROJECTION, true);
        copy.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        copy.setCount(1);
        return copy;
    }

    private void equipProjection(ServerPlayer player) {
        UUID id = player.getUUID();
        ItemStack currentOff = player.getOffhandItem();
        stashedOffhand.put(id, currentOff.copy());
        player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, createProjection(player));
    }

    private void spawnWeaponFx(ServerPlayer player, String fx) {
        SkillUtils.sendPgrFx(player, fx,
                player.getX(), player.getY(), player.getZ(), player.getYRot(), -player.getId());
    }

    private void spawnBuff(ServerPlayer player) {
        buffSpawnTick.put(player.getUUID(), player.level().getGameTime());
        SkillUtils.sendPgrFx(player, "r1_buff",
                player.getX(), player.getY() + 1.0, player.getZ(), player.getYRot(), 0);
    }

    private void enforceProjection(ServerPlayer player) {
        ItemStack off = player.getOffhandItem();
        if (isProjection(off)) {
            return;
        }

        if (!off.isEmpty()) {
            player.getInventory().add(off);
        }
        ItemStack proj = createProjection(player);
        if (!proj.isEmpty()) {
            player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, proj);
        }
    }

    private void restoreOffhand(ServerPlayer player) {
        UUID id = player.getUUID();
        ItemStack stash = stashedOffhand.remove(id);
        ItemStack current = player.getOffhandItem();

        if (isProjection(current)) {
            player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, ItemStack.EMPTY);
        } else if (!current.isEmpty()) {
            player.getInventory().add(current);
            player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, ItemStack.EMPTY);
        }

        if (stash != null && !stash.isEmpty()) {
            if (player.getOffhandItem().isEmpty()) {
                player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, stash);
            } else {
                player.getInventory().add(stash);
            }
        }
    }

    private static final class UltimateTask {
        int slashes;
        long nextTick;
    }
}
