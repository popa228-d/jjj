package com.aicraftcreator.network;

import com.aicraftcreator.client.ClientPacketHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.event.network.CustomPayloadEvent;

/** payload is a validated design (success) or an error code. It never contains the API key. */
public record GenerationResultPacket(int containerId, boolean success, String payload) {
    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(containerId);
        buf.writeBoolean(success);
        buf.writeUtf(payload);
    }

    public static GenerationResultPacket decode(FriendlyByteBuf buf) {
        return new GenerationResultPacket(buf.readVarInt(), buf.readBoolean(), buf.readUtf());
    }

    public static void handle(GenerationResultPacket packet, CustomPayloadEvent.Context context) {
        ClientPacketHandler.handle(packet);
    }
}
