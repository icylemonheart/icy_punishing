package com.icypunishing.network;

import com.icypunishing.IcyPunishing;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ClientboundPgrFxPayload(String effectId, float x, float y, float z, float yaw, float pitch,
                                      int followId, float durationCap) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<ClientboundPgrFxPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(IcyPunishing.MODID, "pgr_fx"));

    public static final StreamCodec<FriendlyByteBuf, ClientboundPgrFxPayload> STREAM_CODEC =
            StreamCodec.ofMember(ClientboundPgrFxPayload::write, ClientboundPgrFxPayload::read);

    private static ClientboundPgrFxPayload read(FriendlyByteBuf buf) {
        return new ClientboundPgrFxPayload(buf.readUtf(), buf.readFloat(), buf.readFloat(), buf.readFloat(),
                buf.readFloat(), buf.readFloat(), buf.readInt(), buf.readFloat());
    }

    private void write(FriendlyByteBuf buf) {
        buf.writeUtf(effectId);
        buf.writeFloat(x);
        buf.writeFloat(y);
        buf.writeFloat(z);
        buf.writeFloat(yaw);
        buf.writeFloat(pitch);
        buf.writeInt(followId);
        buf.writeFloat(durationCap);
    }

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ClientboundPgrFxPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> com.icypunishing.client.pgrfx.PgrFxClient.spawn(
                payload.effectId(), payload.x(), payload.y(), payload.z(), payload.yaw(), payload.pitch(),
                payload.followId(), payload.durationCap()));
    }
}
