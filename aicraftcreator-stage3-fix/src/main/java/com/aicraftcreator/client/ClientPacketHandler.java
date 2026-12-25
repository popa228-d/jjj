package com.aicraftcreator.client;

import com.aicraftcreator.network.GenerationResultPacket;
import net.minecraft.client.Minecraft;

public final class ClientPacketHandler {
    public static void handle(GenerationResultPacket packet) {
        com.aicraftcreator.AICraftCreator.LOGGER.info("Result received, success={}", packet.success());
        if (Minecraft.getInstance().screen instanceof AICraftingScreen screen
                && screen.getMenu().containerId == packet.containerId()) {
            screen.showResult(packet.success(), packet.payload());
        }
    }

    private ClientPacketHandler() {}
}
