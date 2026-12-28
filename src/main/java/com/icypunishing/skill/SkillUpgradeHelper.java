package com.icypunishing.skill;

import com.icypunishing.item.ObjKatanaItem;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public final class SkillUpgradeHelper {
    public static final int SKILL_RED = 0;
    public static final int SKILL_YELLOW = 1;
    public static final int SKILL_BLUE = 2;
    public static final int SKILL_ULT = 3;
    public static final int SKILL_PASSIVE = 4;
    public static final int SKILL_LEAP_1 = 5;
    public static final int SKILL_LEAP_2 = 6;
    public static final int SKILL_LEAP_3 = 7;

    private SkillUpgradeHelper() {
    }

    public static float skillMultiplier(ServerPlayer player, int skillIndex) {
        ItemStack stack = player.getMainHandItem();
        if (stack.getItem() instanceof ObjKatanaItem katana) {
            return katana.skillMultiplier(stack, skillIndex);
        }
        return 1.0f;
    }

    public static float orbMultiplier(ServerPlayer player, SignalOrb orb) {
        return switch (orb) {
            case RED -> skillMultiplier(player, SKILL_RED);
            case YELLOW -> skillMultiplier(player, SKILL_YELLOW);
            case BLUE -> skillMultiplier(player, SKILL_BLUE);
            case SWORD -> 1.0f;
        };
    }

    public static float ultMultiplier(ServerPlayer player) {
        return skillMultiplier(player, SKILL_ULT);
    }

    public static float leapMultiplier(ServerPlayer player) {
        return 1.0f + 0.02f * SkillUtils.leap(player);
    }
}
