package com.icypunishing.client;

import com.icypunishing.IcyPunishing;
import com.icypunishing.skill.SignalOrb;
import com.icypunishing.skill.SkillState;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

import java.util.List;

@EventBusSubscriber(modid = IcyPunishing.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class SignalOrbHUD {

    private static final ResourceLocation LAYER_ID =
            ResourceLocation.fromNamespaceAndPath(IcyPunishing.MODID, "signal_orb_hud");

    private static final ResourceLocation ICON_RED = skillIcon("honglian/red");
    private static final ResourceLocation ICON_YELLOW = skillIcon("honglian/yellow");
    private static final ResourceLocation ICON_BLUE = skillIcon("honglian/blue");
    private static final ResourceLocation ICON_ULT = skillIcon("honglian/ult");
    private static final ResourceLocation ICON_DAWN_RED = skillIcon("yingda/red");
    private static final ResourceLocation ICON_DAWN_YELLOW = skillIcon("yingda/yellow");
    private static final ResourceLocation ICON_DAWN_BLUE = skillIcon("yingda/blue");
    private static final ResourceLocation ICON_DAWN_ULT = skillIcon("yingda/ult");
    private static final ResourceLocation ICON_ABYSS_RED = skillIcon("hongying/red");
    private static final ResourceLocation ICON_ABYSS_YELLOW = skillIcon("hongying/yellow");
    private static final ResourceLocation ICON_ABYSS_BLUE = skillIcon("hongying/blue");
    private static final ResourceLocation ICON_ABYSS_SWORD = skillIcon("hongying/sword");
    private static final ResourceLocation ICON_ABYSS_ULT = skillIcon("hongying/ult");
    private static final ResourceLocation ICON_VERA_RED = skillIcon("vera/red");
    private static final ResourceLocation ICON_VERA_YELLOW = skillIcon("vera/yellow");
    private static final ResourceLocation ICON_VERA_BLUE = skillIcon("vera/blue");
    private static final ResourceLocation ICON_VERA_ULT = skillIcon("vera/ult");
    private static final ResourceLocation ICON_VERA_POLAR = skillIcon("vera/polar");
    private static final ResourceLocation ICON_YY_RED_BASE = skillIcon("yy/red_base");
    private static final ResourceLocation ICON_YY_YELLOW_BASE = skillIcon("yy/yellow_base");
    private static final ResourceLocation ICON_YY_BLUE_BASE = skillIcon("yy/blue_base");
    private static final ResourceLocation ICON_YY_RED = skillIcon("yy/red");
    private static final ResourceLocation ICON_YY_YELLOW = skillIcon("yy/yellow");
    private static final ResourceLocation ICON_YY_BLUE = skillIcon("yy/blue");
    private static final ResourceLocation ICON_YY_ULT = skillIcon("yy/ult");
    private static boolean dawnIcons;
    private static boolean abyssIcons;
    private static boolean veraIcons;
    private static boolean yyIcons;

    private static int clientBurstTicks;
    private static int clientFireTicks;
    private static int clientRageStacks;
    private static int clientRageTicks;
    private static int clientDodgeCd;
    private static int clientDawnBladeTicks;
    private static int clientLightningStacks;
    private static int clientLightningTicks;
    private static int clientUltShadowTicks;
    private static int clientDawnExtraTicks;
    private static int clientSwordAuraTicks;
    private static int clientSwordStacks;
    private static int clientEnhanceTicks;
    private static int clientCrimsonTicks;
    private static int clientOrbBuffStacks;
    private static int clientUltSwordTicks;
    private static int clientUltCost = SkillState.MAX_ENERGY;
    private static int clientOverload;
    private static int clientUltFieldTicks;
    private static int clientPolarTicks;
    private static int clientRadiationTicks;
    private static int clientBrandTicks;
    private static int clientBrandTier;
    private static int clientCoreAtkStacks;
    private static int clientCoreAtkTicks;
    private static int clientPolarChain;
    private static boolean clientYayuPolar;
    private static int clientYayuUltPoints;
    private static int clientYayuIceBuffTicks;

    @SubscribeEvent
    public static void registerLayer(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.HOTBAR, LAYER_ID, SignalOrbHUD::render);
    }

    private static ResourceLocation skillIcon(String name) {
        return ResourceLocation.fromNamespaceAndPath(IcyPunishing.MODID, name);
    }

    private static void blitIcon(GuiGraphics graphics, ResourceLocation sprite, int x, int y, int size) {
        graphics.blitSprite(sprite, x, y, size, size);
    }

    private static ResourceLocation iconFor(SignalOrb orb) {
        if (yyIcons) {
            return switch (orb) {
                case RED -> clientYayuPolar ? ICON_YY_RED : ICON_YY_RED_BASE;
                case YELLOW -> clientYayuPolar ? ICON_YY_YELLOW : ICON_YY_YELLOW_BASE;
                case BLUE -> clientYayuPolar ? ICON_YY_BLUE : ICON_YY_BLUE_BASE;
                case SWORD -> ICON_YY_RED_BASE;
            };
        }
        if (veraIcons) {
            return switch (orb) {
                case RED -> ICON_VERA_RED;
                case YELLOW -> ICON_VERA_YELLOW;
                case BLUE -> ICON_VERA_BLUE;
                case SWORD -> ICON_VERA_POLAR;
            };
        }
        return switch (orb) {
            case RED -> abyssIcons ? ICON_ABYSS_RED : dawnIcons ? ICON_DAWN_RED : ICON_RED;
            case YELLOW -> abyssIcons ? ICON_ABYSS_YELLOW : dawnIcons ? ICON_DAWN_YELLOW : ICON_YELLOW;
            case BLUE -> abyssIcons ? ICON_ABYSS_BLUE : dawnIcons ? ICON_DAWN_BLUE : ICON_BLUE;
            case SWORD -> ICON_ABYSS_SWORD;
        };
    }

    private static void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
        if (!ClientSkillCache.holdingSkillWeapon || !ClientSkillCache.combatMode) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.options.hideGui) {
            return;
        }

        List<SignalOrb> orbs = ClientSkillCache.orbsSnapshot();
        int energy = ClientSkillCache.energy();
        clientBurstTicks = ClientSkillCache.burstTicks();
        clientFireTicks = ClientSkillCache.fireBuffTicks();
        clientRageStacks = ClientSkillCache.rageStacks();
        clientRageTicks = ClientSkillCache.rageTicks();
        clientDodgeCd = ClientSkillCache.dodgeCooldownTicks();
        clientDawnBladeTicks = ClientSkillCache.dawnBladeTicks();
        clientLightningStacks = ClientSkillCache.lightningStacks();
        clientLightningTicks = ClientSkillCache.lightningTicks();
        clientUltShadowTicks = ClientSkillCache.ultShadowTicks();
        clientDawnExtraTicks = ClientSkillCache.dawnExtraTicks();
        clientSwordAuraTicks = ClientSkillCache.swordAuraTicks();
        clientSwordStacks = ClientSkillCache.swordStacks();
        clientEnhanceTicks = ClientSkillCache.enhanceTicks();
        clientCrimsonTicks = ClientSkillCache.crimsonTicks();
        clientOrbBuffStacks = ClientSkillCache.orbBuffStacks();
        clientUltSwordTicks = ClientSkillCache.ultSwordTicks();
        clientUltCost = ClientSkillCache.ultEnergyCost();
        clientOverload = ClientSkillCache.overload();
        clientUltFieldTicks = ClientSkillCache.ultFieldTicks();
        clientPolarTicks = ClientSkillCache.polarTicks();
        clientRadiationTicks = ClientSkillCache.radiationTicks();
        clientBrandTicks = ClientSkillCache.brandTicks();
        clientBrandTier = ClientSkillCache.brandTier();
        clientCoreAtkStacks = ClientSkillCache.coreAtkStacks();
        clientCoreAtkTicks = ClientSkillCache.coreAtkTicks();
        clientPolarChain = ClientSkillCache.polarChain();
        clientYayuPolar = ClientSkillCache.yayuPolar();
        clientYayuUltPoints = ClientSkillCache.yayuUltPoints();
        clientYayuIceBuffTicks = ClientSkillCache.yayuIceBuffTicks();
        String modelId = minecraft.player.getMainHandItem().getItem()
                instanceof com.icypunishing.item.ObjKatanaItem katana ? katana.getModelId() : "";
        dawnIcons = "yingda".equals(modelId);
        abyssIcons = "hongying".equals(modelId);
        veraIcons = modelId != null && modelId.startsWith("sarariel");
        yyIcons = modelId != null && modelId.startsWith("zhuhua");

        int width = graphics.guiWidth();
        Font font = minecraft.font;

        int slotSize = 18;
        int gap = 2;
        int storedSize = 10;
        int storedGap = 2;

        int mainWidth = SkillState.HOTBAR_SLOTS * slotSize + (SkillState.HOTBAR_SLOTS - 1) * gap;
        int storedWidth = SkillState.STORED_SLOTS * storedSize + (SkillState.STORED_SLOTS - 1) * storedGap;
        int x0 = (width - mainWidth) / 2;
        int y0 = graphics.guiHeight() - 95;

        RenderSystem.enableBlend();

        Component combatLabel = Component.translatable("hud.icy_punishing.combat");
        graphics.drawString(font, combatLabel, x0, y0 - font.lineHeight - 2, 0xFFFF7A2F, false);

        int storedX = (width - storedWidth) / 2;
        int storedY = y0;
        Component storedLabel = Component.translatable("hud.icy_punishing.stored");
        graphics.drawString(font, storedLabel, storedX - font.width(storedLabel) - 4,
                storedY + (storedSize - font.lineHeight) / 2 + 1, 0xFF9AA4B2, false);
        for (int i = 0; i < SkillState.STORED_SLOTS; i++) {
            int sx = storedX + i * (storedSize + storedGap);
            int index = SkillState.HOTBAR_SLOTS + i;
            graphics.fill(sx, storedY, sx + storedSize, storedY + storedSize, 0x40000000);
            if (index < orbs.size()) {
                blitIcon(graphics, iconFor(orbs.get(index)), sx, storedY, storedSize);
            }
        }

        int mainY = storedY + storedSize + 3;
        for (int i = 0; i < SkillState.HOTBAR_SLOTS; i++) {
            int x = x0 + i * (slotSize + gap);
            graphics.fill(x, mainY, x + slotSize, mainY + slotSize, 0x50000000);
            if (i < orbs.size()) {
                blitIcon(graphics, iconFor(orbs.get(i)), x, mainY, slotSize);
            }
            Component index = Component.literal(Integer.toString(i + 1));
            int numX = x + (slotSize - font.width(index)) / 2;
            graphics.drawString(font, index, numX, mainY + slotSize + 1,
                    i < orbs.size() ? 0xFFFFFFFF : 0xFF808080, false);
        }

        int barY = mainY + slotSize + font.lineHeight + 4;
        int barHeight = 5;
        boolean yayuFull = yyIcons && clientYayuPolar && clientYayuUltPoints >= 4;
        boolean ready = yyIcons ? (clientYayuPolar && clientYayuUltPoints > 1) : energy >= clientUltCost;
        int iconSize = 14;
        int iconX = x0 - iconSize - 4;
        int iconY = barY + (barHeight - iconSize) / 2;
        blitIcon(graphics, yyIcons ? ICON_YY_ULT : veraIcons ? ICON_VERA_ULT : abyssIcons ? ICON_ABYSS_ULT : dawnIcons ? ICON_DAWN_ULT : ICON_ULT,
                iconX, iconY, iconSize);
        if (ready) {
            graphics.renderOutline(iconX - 1, iconY - 1, iconSize + 2, iconSize + 2,
                    yayuFull ? 0xFFFFE066 : 0xFFFFD700);
            if (yayuFull) {
                graphics.renderOutline(iconX - 2, iconY - 2, iconSize + 4, iconSize + 4, 0xFFFFD700);
            }
        }

        graphics.fill(x0, barY, x0 + mainWidth, barY + barHeight, 0x80000000);
        float ratio = energy / (float) Math.max(1, clientUltCost);
        if (ratio > 1.0f) {
            ratio = 1.0f;
        }
        int fill = (int) (mainWidth * ratio);
        int barColor = ready ? (yayuFull ? 0xFFFFE066 : 0xFFFFD700)
                : (yyIcons && clientYayuPolar ? 0xFF55D8FF : 0xFFFF7A2F);
        graphics.fill(x0, barY, x0 + fill, barY + barHeight, barColor);
        if (ready) {
            Component text = yyIcons
                    ? Component.translatable(yayuFull ? "hud.icy_punishing.yayu_ult_ready_full" : "hud.icy_punishing.ult_ready")
                    : Component.translatable("hud.icy_punishing.ult_ready");
            graphics.drawString(font, text, x0 + mainWidth + 6, barY - 1,
                    yayuFull ? 0xFFFFE066 : 0xFF55FFFF, false);
        }

        if (veraIcons) {
            int ovY = barY + barHeight + 2;
            graphics.fill(x0, ovY, x0 + mainWidth, ovY + 4, 0x80000000);
            float ovRatio = Math.min(1.0f, clientOverload / (float) SkillState.MAX_OVERLOAD);
            int ovFill = (int) (mainWidth * ovRatio);
            graphics.fill(x0, ovY, x0 + ovFill, ovY + 4, 0xFFB070FF);
            int markX = x0 + mainWidth * 12 / SkillState.MAX_OVERLOAD;
            graphics.fill(markX, ovY - 1, markX + 1, ovY + 5, 0xFFE0D0FF);
            Component ovText = Component.translatable("hud.icy_punishing.overload",
                    clientOverload, SkillState.MAX_OVERLOAD);
            graphics.drawString(font, ovText, x0 + mainWidth + 6, ovY - 2, 0xFFD0A0FF, false);
        }

        if (yyIcons) {
            int ptY = barY + barHeight + 2;
            int pipW = 12;
            int pipGap = 3;
            int pipColor = yayuFull ? 0xFFFFE066 : 0xFF55D8FF;
            for (int i = 0; i < 4; i++) {
                int px = x0 + i * (pipW + pipGap);
                graphics.fill(px, ptY, px + pipW, ptY + 4, 0x80000000);
                if (i < clientYayuUltPoints) {
                    graphics.fill(px, ptY, px + pipW, ptY + 4, pipColor);
                }
            }
            if (yayuFull) {
                graphics.renderOutline(x0 - 1, ptY - 1, 4 * (pipW + pipGap) - pipGap + 2, 6, 0xFFFFD700);
            }
            Component ptText = Component.translatable("hud.icy_punishing.yayu_ult_points",
                    clientYayuUltPoints, clientYayuPolar ? 4 : 2);
            graphics.drawString(font, ptText, x0 + 4 * (pipW + pipGap) + 2, ptY - 3,
                    yayuFull ? 0xFFFFE066 : 0xFF9FE8FF, false);
        }

        int infoY = barY + barHeight + (veraIcons || yyIcons ? 16 : 4);
        if (yyIcons && clientYayuPolar) {
            if (energy > 0) {
                Component text = Component.translatable("hud.icy_punishing.yayu_polar",
                        String.format("%.1f", energy / 5.0f));
                graphics.drawString(font, text, x0, infoY, 0xFF7FE3FF, false);
            } else {
                Component text = Component.translatable("hud.icy_punishing.yayu_polar_plain");
                graphics.drawString(font, text, x0, infoY, 0xFF7FA0B0, false);
            }
            infoY += font.lineHeight + 2;
        }
        if (yyIcons && clientYayuIceBuffTicks > 0) {
            Component text = Component.translatable("hud.icy_punishing.yayu_ice",
                    String.format("%.1f", clientYayuIceBuffTicks / 20.0f));
            graphics.drawString(font, text, x0, infoY, 0xFFFF8A7A, false);
            infoY += font.lineHeight + 2;
        }
        if (clientBurstTicks > 0) {
            Component text = Component.translatable("hud.icy_punishing.burst",
                    String.format("%.1f", clientBurstTicks / 20.0f));
            graphics.drawString(font, text, x0, infoY, 0xFFFF5555, false);
            infoY += font.lineHeight + 2;
        }
        if (clientFireTicks > 0) {
            Component text = Component.translatable("hud.icy_punishing.fire",
                    String.format("%.1f", clientFireTicks / 20.0f));
            graphics.drawString(font, text, x0, infoY, 0xFFFFAA00, false);
            infoY += font.lineHeight + 2;
        }
        if (clientRageTicks > 0) {
            Component text = Component.translatable("hud.icy_punishing.rage",
                    clientRageStacks, 5, String.format("%.1f", clientRageTicks / 20.0f));
            graphics.drawString(font, text, x0, infoY, 0xFFFFC24A, false);
            infoY += font.lineHeight + 2;
        }
        if (clientDodgeCd > 0) {
            Component text = Component.translatable("hud.icy_punishing.dodge_cd",
                    String.format("%.1f", clientDodgeCd / 20.0f));
            graphics.drawString(font, text, x0, infoY, 0xFF4AD8FF, false);
            infoY += font.lineHeight + 2;
        }
        if (clientDawnBladeTicks > 0) {
            Component text = Component.translatable("hud.icy_punishing.dawn_blade",
                    String.format("%.1f", clientDawnBladeTicks / 20.0f));
            graphics.drawString(font, text, x0, infoY, 0xFFA8E6FF, false);
            infoY += font.lineHeight + 2;
        }
        if (clientLightningTicks > 0) {
            Component text = Component.translatable("hud.icy_punishing.lightning_buff",
                    clientLightningStacks, 4, String.format("%.1f", clientLightningTicks / 20.0f));
            graphics.drawString(font, text, x0, infoY, 0xFF7AC8FF, false);
            infoY += font.lineHeight + 2;
        }
        if (clientUltShadowTicks > 0) {
            Component text = Component.translatable("hud.icy_punishing.ult_extra",
                    String.format("%.1f", clientUltShadowTicks / 20.0f));
            graphics.drawString(font, text, x0, infoY, 0xFFD9F4FF, false);
            infoY += font.lineHeight + 2;
        }
        if (clientDawnExtraTicks > 0) {
            Component text = Component.translatable("hud.icy_punishing.dawn_extra",
                    String.format("%.1f", clientDawnExtraTicks / 20.0f));
            graphics.drawString(font, text, x0, infoY, 0xFF9FEFFF, false);
            infoY += font.lineHeight + 2;
        }
        if (clientSwordAuraTicks > 0) {
            Component text = Component.translatable("hud.icy_punishing.sword_aura",
                    String.format("%.1f", clientSwordAuraTicks / 20.0f));
            graphics.drawString(font, text, x0, infoY, 0xFFFF5C6E, false);
            infoY += font.lineHeight + 2;
        }
        if (clientSwordStacks > 0) {
            Component text = Component.translatable("hud.icy_punishing.sword_stacks",
                    clientSwordStacks, 2);
            graphics.drawString(font, text, x0, infoY, 0xFFFF9AA8, false);
            infoY += font.lineHeight + 2;
        }
        if (clientEnhanceTicks > 0) {
            Component text = Component.translatable("hud.icy_punishing.enhance",
                    String.format("%.1f", clientEnhanceTicks / 20.0f));
            graphics.drawString(font, text, x0, infoY, 0xFF6EC8FF, false);
            infoY += font.lineHeight + 2;
        }
        if (clientCrimsonTicks > 0) {
            Component text = Component.translatable("hud.icy_punishing.crimson",
                    String.format("%.1f", clientCrimsonTicks / 20.0f));
            graphics.drawString(font, text, x0, infoY, 0xFFFF7A7A, false);
            infoY += font.lineHeight + 2;
        }
        if (clientOrbBuffStacks > 0) {
            Component text = Component.translatable("hud.icy_punishing.orb_buff",
                    clientOrbBuffStacks, 10);
            graphics.drawString(font, text, x0, infoY, 0xFFFFB3C1, false);
            infoY += font.lineHeight + 2;
        }
        if (clientUltSwordTicks > 0) {
            Component text = Component.translatable("hud.icy_punishing.ult_sword",
                    String.format("%.1f", clientUltSwordTicks / 20.0f));
            graphics.drawString(font, text, x0, infoY, 0xFFFFD1D9, false);
            infoY += font.lineHeight + 2;
        }
        if (clientUltFieldTicks > 0) {
            Component text = Component.translatable("hud.icy_punishing.ult_field",
                    String.format("%.1f", clientUltFieldTicks / 20.0f));
            graphics.drawString(font, text, x0, infoY, 0xFFB070FF, false);
            infoY += font.lineHeight + 2;
        }
        if (clientPolarTicks > 0) {
            Component text = Component.translatable("hud.icy_punishing.polar_form",
                    String.format("%.1f", clientPolarTicks / 20.0f));
            graphics.drawString(font, text, x0, infoY, 0xFFC060FF, false);
            infoY += font.lineHeight + 2;
        }
        if (clientRadiationTicks > 0) {
            Component text = Component.translatable("hud.icy_punishing.radiation",
                    String.format("%.1f", clientRadiationTicks / 20.0f));
            graphics.drawString(font, text, x0, infoY, 0xFFA070E0, false);
            infoY += font.lineHeight + 2;
        }
        if (clientBrandTicks > 0) {
            Component text = Component.translatable("hud.icy_punishing.brand",
                    clientBrandTier, String.format("%.1f", clientBrandTicks / 20.0f));
            graphics.drawString(font, text, x0, infoY, 0xFFFF6EA8, false);
            infoY += font.lineHeight + 2;
        }
        if (clientCoreAtkTicks > 0) {
            Component text = Component.translatable("hud.icy_punishing.core_atk_stacks",
                    clientCoreAtkStacks * 5, String.format("%.1f", clientCoreAtkTicks / 20.0f));
            graphics.drawString(font, text, x0, infoY, 0xFFFFB0C8, false);
            infoY += font.lineHeight + 2;
        }
        if (clientPolarChain > 0) {
            Component text = Component.translatable("hud.icy_punishing.polar_chain", clientPolarChain * 25);
            graphics.drawString(font, text, x0, infoY, 0xFFD8A0FF, false);
        }

        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.enableBlend();
    }
}
