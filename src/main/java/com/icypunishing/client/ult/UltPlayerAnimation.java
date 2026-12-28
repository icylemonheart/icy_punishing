package com.icypunishing.client.ult;

import com.icypunishing.skill.PoseKey;
import com.icypunishing.skill.honglian.HonglianUltTimeline;
import com.icypunishing.skill.hongying.UltTimeline;
import com.mojang.math.Axis;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class UltPlayerAnimation {

    private static final float LOOK_COMPENSATION = 0.45f;
    private static final float LOOK_LIMIT = 35.0f;

    @FunctionalInterface
    public interface Sampler {
        PoseKey sample(float t);
    }

    public record Timeline(float length, Sampler sampler) {
    }

    private static final Map<String, Timeline> TIMELINES = Map.of(
            "hongying", new Timeline(UltTimeline.LENGTH, UltTimeline::sample),
            "honglian", new Timeline(HonglianUltTimeline.LENGTH, HonglianUltTimeline::sample));

    private static final Map<UUID, Active> ACTIVE = new HashMap<>();

    private record Active(long startNanos, Timeline timeline) {
    }

    private UltPlayerAnimation() {
    }

    public static void start(UUID playerId, String timelineId) {

        if (timelineId != null && timelineId.startsWith("r3:")) {
            return;
        }
        Timeline timeline = TIMELINES.get(timelineId);
        if (timeline != null) {
            ACTIVE.put(playerId, new Active(System.nanoTime(), timeline));
        }
    }

    public static void stop(UUID playerId) {
        ACTIVE.remove(playerId);
        PgrActionAnimator.stop(playerId);
    }

    public static void onRenderPlayerPre(RenderPlayerEvent.Pre event) {
        if (event.isCanceled()) {
            return;
        }
        if (PgrActionAnimator.applyRenderYaw(event)) {
            return;
        }
        Player player = event.getEntity();
        PoseKey key = currentKey(player);
        if (key == null || Math.abs(key.body()) < 0.05f) {
            return;
        }
        event.getPoseStack().mulPose(Axis.YP.rotationDegrees(key.body()));
    }

    public static void apply(HumanoidModel<?> model, Player player) {
        if (PgrActionAnimator.apply(model, player)) {
            return;
        }
        PoseKey key = currentKey(player);
        if (key == null) {
            return;
        }
        float crouch = key.crouch();

        float drop = crouch * 1.6f;

        model.rightArm.xRot = Mth.DEG_TO_RAD * key.rx();
        model.rightArm.yRot = 0.0f;
        model.rightArm.zRot = Mth.DEG_TO_RAD * key.rz();
        model.rightArm.y = 2.0f + drop;

        model.leftArm.y = 2.0f + drop;

        float legX = Math.min(60.0f, crouch * 10.0f);
        model.rightLeg.xRot = Mth.DEG_TO_RAD * legX;
        model.leftLeg.xRot = Mth.DEG_TO_RAD * legX;

        float look = Mth.clamp(player.getXRot(), -LOOK_LIMIT, LOOK_LIMIT) * LOOK_COMPENSATION;
        model.body.xRot = Mth.DEG_TO_RAD * look;
        model.head.xRot = Mth.DEG_TO_RAD * (key.head() + look);
        model.head.yRot = 0.0f;
        model.head.y = drop;

        model.body.y = drop;

        model.hat.copyFrom(model.head);
        if (model instanceof PlayerModel<?> playerModel) {
            playerModel.jacket.copyFrom(playerModel.body);
            playerModel.leftSleeve.copyFrom(playerModel.leftArm);
            playerModel.rightSleeve.copyFrom(playerModel.rightArm);
            playerModel.leftPants.copyFrom(playerModel.leftLeg);
            playerModel.rightPants.copyFrom(playerModel.rightLeg);
        }
    }

    private static PoseKey currentKey(Player player) {
        Active active = ACTIVE.get(player.getUUID());
        if (active == null) {
            return null;
        }
        float t = (System.nanoTime() - active.startNanos()) / 1_000_000_000.0f;
        if (t > active.timeline().length()) {
            ACTIVE.remove(player.getUUID());
            return null;
        }
        return active.timeline().sampler().sample(t);
    }
}
