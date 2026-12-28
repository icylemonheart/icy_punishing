package com.icypunishing.command;

import com.icypunishing.IcyPunishing;
import com.icypunishing.item.ObjKatanaItem;
import com.icypunishing.skill.SkillState;
import com.icypunishing.skill.SkillUtils;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

@EventBusSubscriber(modid = IcyPunishing.MODID, bus = EventBusSubscriber.Bus.GAME)
public final class PgrFxCommand {

    private PgrFxCommand() {
    }

    @SubscribeEvent
    public static void onRegister(RegisterCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("pgrfx")
                        .then(Commands.argument("id", StringArgumentType.string())
                                .executes(ctx -> spawn(ctx.getSource(),
                                        StringArgumentType.getString(ctx, "id")))));
        event.getDispatcher().register(
                Commands.literal("pgrult")
                        .executes(ctx -> fillUltEnergy(ctx.getSource())));
        event.getDispatcher().register(
                Commands.literal("pgrleap")
                        .then(Commands.argument("level", IntegerArgumentType.integer(0, ObjKatanaItem.MAX_LEAP))
                                .executes(ctx -> setLeap(ctx.getSource(),
                                        IntegerArgumentType.getInteger(ctx, "level")))));
    }

    private static int setLeap(CommandSourceStack source, int level) {
        ServerPlayer player = source.getPlayer();
        if (player == null) {
            source.sendFailure(Component.literal("该命令只能由玩家执行"));
            return 0;
        }
        ItemStack stack = player.getMainHandItem();
        if (!(stack.getItem() instanceof ObjKatanaItem katana)) {
            source.sendFailure(Component.literal("主手需要持有太刀"));
            return 0;
        }
        katana.setLeap(stack, level);
        source.sendSuccess(() -> Component.literal("跃升等级已设置: " + level + "/" + ObjKatanaItem.MAX_LEAP), false);
        return 1;
    }

    private static int fillUltEnergy(CommandSourceStack source) {
        ServerPlayer player = source.getPlayer();
        if (player == null) {
            source.sendFailure(Component.literal("该命令只能由玩家执行"));
            return 0;
        }
        SkillState state = SkillUtils.state(player);
        state.setEnergy(SkillState.MAX_ENERGY);
        SkillUtils.sync(player);
        source.sendSuccess(() -> Component.literal("大招能量已充满: " + state.getEnergy()
                + "/" + SkillState.MAX_ENERGY), false);
        return 1;
    }

    private static int spawn(CommandSourceStack source, String effectId) {
        ServerPlayer player = source.getPlayer();
        if (player == null) {
            source.sendFailure(Component.literal("该命令只能由玩家执行"));
            return 0;
        }

        Vec3 eye = player.getEyePosition();
        Vec3 dir = player.getLookAngle().normalize();
        SkillUtils.sendPgrFx(player, effectId,
                eye.x + dir.x * 3.0, eye.y + dir.y * 3.0, eye.z + dir.z * 3.0,
                player.getYRot(), 0);
        source.sendSuccess(() -> Component.literal("播放 PGR 特效: " + effectId), false);
        return 1;
    }
}
