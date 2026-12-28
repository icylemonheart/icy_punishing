package com.icypunishing.client.obj;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;

import java.util.List;
import java.util.Map;

public class ObjKatanaRenderer extends BlockEntityWithoutLevelRenderer {

    private static final Matrix4f HONGLIAN_RIGHT = new Matrix4f();
    private static long honglianRightNanos;
    private static boolean honglianRightValid;
    private static final Matrix4f HONGLIAN_LEFT = new Matrix4f();
    private static long honglianLeftNanos;
    private static boolean honglianLeftValid;

    private final ResourceLocation modelLoc;
    private final ResourceLocation textureLoc;
    private final ResourceLocation lumTextureLoc;
    private final boolean holdCenter;
    private final boolean trackHonglian;
    private float guiCx, guiCy, guiCz;
    private boolean guiCenterReady;

    public ObjKatanaRenderer(ResourceLocation modelLoc, ResourceLocation textureLoc) {
        this(modelLoc, textureLoc, false, null);
    }

    public ObjKatanaRenderer(ResourceLocation modelLoc, ResourceLocation textureLoc, boolean holdCenter) {
        this(modelLoc, textureLoc, holdCenter, null);
    }

    public ObjKatanaRenderer(ResourceLocation modelLoc, ResourceLocation textureLoc, boolean holdCenter,
                             ResourceLocation lumTextureLoc) {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(),
                Minecraft.getInstance().getEntityModels());
        this.modelLoc = modelLoc;
        this.textureLoc = textureLoc;
        this.lumTextureLoc = lumTextureLoc;
        this.holdCenter = holdCenter;
        String modelPath = modelLoc != null ? modelLoc.getPath() : "";

        this.trackHonglian = modelPath.endsWith("honglian_blade.obj") || modelPath.endsWith("hongying_blade.obj");
    }

    public static Matrix4f honglianModelToView(long maxAgeNanos) {
        long now = System.nanoTime();
        if (honglianRightValid && now - honglianRightNanos <= maxAgeNanos) {
            return HONGLIAN_RIGHT;
        }
        if (honglianLeftValid && now - honglianLeftNanos <= maxAgeNanos) {
            return HONGLIAN_LEFT;
        }
        return null;
    }

    private static boolean isHandContext(ItemDisplayContext ctx) {
        return ctx == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND || ctx == ItemDisplayContext.FIRST_PERSON_LEFT_HAND
                || ctx == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND || ctx == ItemDisplayContext.THIRD_PERSON_LEFT_HAND;
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext ctx, PoseStack pose,
                             MultiBufferSource buf, int light, int overlay) {
        ObjModel model = ObjModel.get(modelLoc);

        pose.pushPose();

        if (ctx == ItemDisplayContext.GUI) {

            computeGuiCenter(model);
            pose.translate(0.5F, 0.5F, 0.5F);
            pose.scale(0.55F, 0.55F, 0.55F);
            pose.mulPose(Axis.ZP.rotationDegrees(-45.0F));
            pose.translate(-guiCx, -guiCy, -guiCz);
        } else {

            pose.translate(0.5F, 0.51F, 0.5F);
            if (holdCenter) {

                computeGuiCenter(model);
                pose.translate(0.0F, -guiCy, 0.0F);
            }
            if (trackHonglian && isHandContext(ctx)) {

                boolean left = ctx == ItemDisplayContext.FIRST_PERSON_LEFT_HAND
                        || ctx == ItemDisplayContext.THIRD_PERSON_LEFT_HAND;
                long stamp = System.nanoTime();
                if (left) {
                    HONGLIAN_LEFT.set(pose.last().pose());
                    honglianLeftNanos = stamp;
                    honglianLeftValid = true;
                } else {
                    HONGLIAN_RIGHT.set(pose.last().pose());
                    honglianRightNanos = stamp;
                    honglianRightValid = true;
                }
            }
        }

        renderLayer(model, pose, buf, RenderType.entityCutoutNoCull(textureLoc), light, overlay,
                lumTextureLoc != null);
        if (lumTextureLoc != null) {

            renderLuminousGroup(model, pose, buf, RenderType.entityTranslucentEmissive(lumTextureLoc), overlay);
        }

        pose.popPose();

        if (buf instanceof MultiBufferSource.BufferSource bs) {
            bs.endBatch();
        }
    }

    private void renderLayer(ObjModel model, PoseStack pose, MultiBufferSource buf,
                             RenderType rt, int light, int overlay, boolean skipLuminous) {
        VertexConsumer vc = buf.getBuffer(rt);
        for (Map.Entry<String, List<ObjModel.Face>> entry : model.groups.entrySet()) {
            String group = entry.getKey();

            if ("item_blade".equalsIgnoreCase(group)) continue;

            boolean luminous = "blade_luminous".equalsIgnoreCase(group);
            if (luminous && skipLuminous) continue;
            int useLight = luminous ? 0xF000F0 : light;

            for (ObjModel.Face f : entry.getValue()) {
                int n = f.count;
                if (n == 4) {
                    writeVertex(vc, pose, f, 0, useLight, overlay);
                    writeVertex(vc, pose, f, 1, useLight, overlay);
                    writeVertex(vc, pose, f, 2, useLight, overlay);
                    writeVertex(vc, pose, f, 3, useLight, overlay);
                } else {
                    writeVertex(vc, pose, f, 0, useLight, overlay);
                    writeVertex(vc, pose, f, 1, useLight, overlay);
                    writeVertex(vc, pose, f, 2, useLight, overlay);
                    writeVertex(vc, pose, f, 2, useLight, overlay);
                }
            }
        }
    }

    private void renderLuminousGroup(ObjModel model, PoseStack pose, MultiBufferSource buf,
                                     RenderType rt, int overlay) {
        for (Map.Entry<String, List<ObjModel.Face>> entry : model.groups.entrySet()) {
            if (!"blade_luminous".equalsIgnoreCase(entry.getKey())) continue;
            VertexConsumer vc = buf.getBuffer(rt);
            for (ObjModel.Face f : entry.getValue()) {
                int n = f.count;
                if (n == 4) {
                    writeVertex(vc, pose, f, 0, 0xF000F0, overlay);
                    writeVertex(vc, pose, f, 1, 0xF000F0, overlay);
                    writeVertex(vc, pose, f, 2, 0xF000F0, overlay);
                    writeVertex(vc, pose, f, 3, 0xF000F0, overlay);
                } else {
                    writeVertex(vc, pose, f, 0, 0xF000F0, overlay);
                    writeVertex(vc, pose, f, 1, 0xF000F0, overlay);
                    writeVertex(vc, pose, f, 2, 0xF000F0, overlay);
                    writeVertex(vc, pose, f, 2, 0xF000F0, overlay);
                }
            }
            return;
        }
    }

    private void computeGuiCenter(ObjModel model) {
        if (guiCenterReady) return;
        float minX = Float.MAX_VALUE, minY = Float.MAX_VALUE, minZ = Float.MAX_VALUE;
        float maxX = -Float.MAX_VALUE, maxY = -Float.MAX_VALUE, maxZ = -Float.MAX_VALUE;
        for (Map.Entry<String, List<ObjModel.Face>> entry : model.groups.entrySet()) {
            if ("item_blade".equalsIgnoreCase(entry.getKey())) continue;
            for (ObjModel.Face f : entry.getValue()) {
                for (int i = 0; i < f.count; i++) {
                    minX = Math.min(minX, f.pos[i][0]); maxX = Math.max(maxX, f.pos[i][0]);
                    minY = Math.min(minY, f.pos[i][1]); maxY = Math.max(maxY, f.pos[i][1]);
                    minZ = Math.min(minZ, f.pos[i][2]); maxZ = Math.max(maxZ, f.pos[i][2]);
                }
            }
        }
        guiCx = (minX + maxX) * 0.5F;
        guiCy = (minY + maxY) * 0.5F;
        guiCz = (minZ + maxZ) * 0.5F;
        guiCenterReady = true;
    }

    private static void writeVertex(VertexConsumer vc, PoseStack pose, ObjModel.Face f, int i,
                                    int light, int overlay) {
        float x = f.pos[i][0];
        float y = f.pos[i][1];
        float z = f.pos[i][2];
        float u = f.uv[i][0];
        float v = f.uv[i][1];
        float nx = f.normal[i][0];
        float ny = f.normal[i][1];
        float nz = f.normal[i][2];

        vc.addVertex(pose.last(), x, y, z)
                .setColor(255, 255, 255, 255)
                .setUv(u, v)
                .setOverlay(overlay)
                .setLight(light)
                .setNormal(pose.last(), nx, ny, nz);
    }
}
