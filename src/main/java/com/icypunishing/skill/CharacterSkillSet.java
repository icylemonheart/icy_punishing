package com.icypunishing.skill;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

public interface CharacterSkillSet {
    String getModelId();

    void onOrbConsumeKey(ServerPlayer player, int orbIndex, SkillState state);

    void onUltimateKey(ServerPlayer player, SkillState state);

    void onMeleeHit(ServerPlayer player, LivingEntity target, float dealtDamage, SkillState state);

    void onPlayerTick(ServerPlayer player, SkillState state);

    default void onAttackHold(ServerPlayer player, SkillState state, boolean pressed) {
    }

    default void onDodgeKey(ServerPlayer player, SkillState state) {
    }

    default int ultimateEnergyCost() {
        return SkillState.MAX_ENERGY;
    }

    default float sssPlusNormalBonus() {
        return 0.15f;
    }

    default void onUnequip(ServerPlayer player, SkillState state) {
    }

    default float modifyNormalAttackDamage(ServerPlayer player, SkillState state, float damage) {
        return damage;
    }

    default float modifySkillDamage(ServerPlayer player, SkillState state, float damage) {
        return damage;
    }
}
