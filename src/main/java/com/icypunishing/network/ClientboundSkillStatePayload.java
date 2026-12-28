package com.icypunishing.network;

import com.icypunishing.IcyPunishing;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ClientboundSkillStatePayload(byte[] orbIds, int energy, int burstTicks,
                                           int fireBuffTicks, boolean holdingSkillWeapon,
                                           boolean combatMode, int rageStacks, int rageTicks,
                                           int dodgeCooldownTicks, int dawnBladeTicks,
                                           int lightningStacks, int lightningTicks,
                                           int ultShadowTicks, int dawnExtraTicks,
                                           int ultEnergyCost, int swordAuraTicks,
                                           int swordStacks, int enhanceTicks, int enhanceTier,
                                           int crimsonTicks, int orbBuffStacks, int ultSwordTicks,
                                           int overload, int ultFieldTicks, int polarTicks,
                                           int radiationTicks, int brandTicks, int brandTier,
                                           int coreAtkStacks, int coreAtkTicks, int polarChain,
                                           boolean yayuPolar, int yayuUltPoints, int yayuIceBuffTicks)
        implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<ClientboundSkillStatePayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(IcyPunishing.MODID, "skill_state_sync"));

    public static final StreamCodec<FriendlyByteBuf, ClientboundSkillStatePayload> STREAM_CODEC =
            StreamCodec.ofMember(ClientboundSkillStatePayload::write, ClientboundSkillStatePayload::read);

    private static ClientboundSkillStatePayload read(FriendlyByteBuf buf) {
        byte[] orbIds = buf.readByteArray();
        int energy = buf.readVarInt();
        int burst = buf.readVarInt();
        int fire = buf.readVarInt();
        boolean holding = buf.readBoolean();
        boolean combat = buf.readBoolean();
        int rageStacks = buf.readVarInt();
        int rageTicks = buf.readVarInt();
        int dodgeCd = buf.readVarInt();
        int dawnBlade = buf.readVarInt();
        int lightningStacks = buf.readVarInt();
        int lightningTicks = buf.readVarInt();
        int ultShadow = buf.readVarInt();
        int dawnExtra = buf.readVarInt();
        int ultCost = buf.readVarInt();
        int swordAura = buf.readVarInt();
        int swordStacks = buf.readVarInt();
        int enhanceTicks = buf.readVarInt();
        int enhanceTier = buf.readVarInt();
        int crimsonTicks = buf.readVarInt();
        int orbBuffStacks = buf.readVarInt();
        int ultSword = buf.readVarInt();
        int overload = buf.readVarInt();
        int ultField = buf.readVarInt();
        int polar = buf.readVarInt();
        int radiation = buf.readVarInt();
        int brandTicks = buf.readVarInt();
        int brandTier = buf.readVarInt();
        int coreAtkStacks = buf.readVarInt();
        int coreAtkTicks = buf.readVarInt();
        int polarChain = buf.readVarInt();
        boolean yayuPolar = buf.readBoolean();
        int yayuUltPoints = buf.readVarInt();
        int yayuIceBuffTicks = buf.readVarInt();
        return new ClientboundSkillStatePayload(orbIds, energy, burst, fire, holding, combat,
                rageStacks, rageTicks, dodgeCd, dawnBlade, lightningStacks, lightningTicks,
                ultShadow, dawnExtra, ultCost, swordAura, swordStacks, enhanceTicks, enhanceTier,
                crimsonTicks, orbBuffStacks, ultSword, overload, ultField, polar, radiation,
                brandTicks, brandTier, coreAtkStacks, coreAtkTicks, polarChain,
                yayuPolar, yayuUltPoints, yayuIceBuffTicks);
    }

    private void write(FriendlyByteBuf buf) {
        buf.writeByteArray(orbIds);
        buf.writeVarInt(energy);
        buf.writeVarInt(burstTicks);
        buf.writeVarInt(fireBuffTicks);
        buf.writeBoolean(holdingSkillWeapon);
        buf.writeBoolean(combatMode);
        buf.writeVarInt(rageStacks);
        buf.writeVarInt(rageTicks);
        buf.writeVarInt(dodgeCooldownTicks);
        buf.writeVarInt(dawnBladeTicks);
        buf.writeVarInt(lightningStacks);
        buf.writeVarInt(lightningTicks);
        buf.writeVarInt(ultShadowTicks);
        buf.writeVarInt(dawnExtraTicks);
        buf.writeVarInt(ultEnergyCost);
        buf.writeVarInt(swordAuraTicks);
        buf.writeVarInt(swordStacks);
        buf.writeVarInt(enhanceTicks);
        buf.writeVarInt(enhanceTier);
        buf.writeVarInt(crimsonTicks);
        buf.writeVarInt(orbBuffStacks);
        buf.writeVarInt(ultSwordTicks);
        buf.writeVarInt(overload);
        buf.writeVarInt(ultFieldTicks);
        buf.writeVarInt(polarTicks);
        buf.writeVarInt(radiationTicks);
        buf.writeVarInt(brandTicks);
        buf.writeVarInt(brandTier);
        buf.writeVarInt(coreAtkStacks);
        buf.writeVarInt(coreAtkTicks);
        buf.writeVarInt(polarChain);
        buf.writeBoolean(yayuPolar);
        buf.writeVarInt(yayuUltPoints);
        buf.writeVarInt(yayuIceBuffTicks);
    }

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ClientboundSkillStatePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> com.icypunishing.client.ClientSkillCache.update(payload));
    }
}
