package com.aicraftcreator.network;

import com.aicraftcreator.AICraftCreator;
import com.aicraftcreator.ai.AIException;
import com.aicraftcreator.ai.AIService;
import com.aicraftcreator.menu.AICraftingMenu;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.network.CustomPayloadEvent;

import java.util.concurrent.CompletionException;

public record GenerateItemPacket(int containerId, String idea) {
    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(containerId);
        buf.writeUtf(idea, 200);
    }

    public static GenerateItemPacket decode(FriendlyByteBuf buf) {
        return new GenerateItemPacket(buf.readVarInt(), buf.readUtf(200));
    }

    public static void handle(GenerateItemPacket packet, CustomPayloadEvent.Context context) {
        ServerPlayer player = context.getSender();
        AICraftCreator.LOGGER.info("Generate packet received");
        if (player == null || packet.idea.isBlank()
                || !(player.containerMenu instanceof AICraftingMenu menu)
                || menu.containerId != packet.containerId || !menu.stillValid(player)) {
            AICraftCreator.LOGGER.warn("Generate packet rejected");
            if (player != null) {
                ModNetwork.sendToPlayer(player, new GenerationResultPacket(packet.containerId, false, "internal"));
            }
            return;
        }
        AIService.generate(player.getUUID(), packet.idea).whenComplete((json, error) ->
                player.server.execute(() -> {
                    if (player.hasDisconnected()) return;
                    Throwable cause = error instanceof CompletionException ? error.getCause() : error;
                    String payload = error == null ? json
                            : cause instanceof AIException ? cause.getMessage()
                            : cause instanceof java.util.concurrent.TimeoutException ? "network" : "internal";
                    if (error != null) AICraftCreator.LOGGER.warn("Generation failed: {}", payload, cause);
                    ModNetwork.sendToPlayer(player,
                            new GenerationResultPacket(packet.containerId, error == null, payload));
                }));
    }
}
