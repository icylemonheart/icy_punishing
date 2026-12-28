package com.icypunishing.network;

import com.icypunishing.IcyPunishing;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.UUID;

public record ClientboundUltStartPayload(UUID playerId, String timeline) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<ClientboundUltStartPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(IcyPunishing.MODID, "ult_start"));

    public static final StreamCodec<FriendlyByteBuf, ClientboundUltStartPayload> STREAM_CODEC =
            StreamCodec.ofMember(ClientboundUltStartPayload::write, ClientboundUltStartPayload::read);

    private static ClientboundUltStartPayload read(FriendlyByteBuf buf) {
        return new ClientboundUltStartPayload(buf.readUUID(), buf.readUtf(24));
    }

    private void write(FriendlyByteBuf buf) {
        buf.writeUUID(playerId);
        buf.writeUtf(timeline, 24);
    }

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ClientboundUltStartPayload payload, IPayloadContext context) {
        context.enqueueWork(() ->
                com.icypunishing.client.ult.UltPlayerAnimation.start(payload.playerId(), payload.timeline()));
    }
}
