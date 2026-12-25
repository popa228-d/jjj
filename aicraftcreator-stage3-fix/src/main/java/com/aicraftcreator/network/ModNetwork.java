package com.aicraftcreator.network;

import com.aicraftcreator.AICraftCreator;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.SimpleChannel;

public final class ModNetwork {
    private static final SimpleChannel CHANNEL = ChannelBuilder
            .named(ResourceLocation.fromNamespaceAndPath(AICraftCreator.MOD_ID, "main"))
            .networkProtocolVersion(1)
            .simpleChannel();

    public static void register() {
        CHANNEL.messageBuilder(GenerateItemPacket.class, NetworkDirection.PLAY_TO_SERVER)
                .encoder(GenerateItemPacket::encode)
                .decoder(GenerateItemPacket::decode)
                .consumerMainThread(GenerateItemPacket::handle)
                .add();
        CHANNEL.messageBuilder(GenerationResultPacket.class, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(GenerationResultPacket::encode)
                .decoder(GenerationResultPacket::decode)
                .consumerMainThread(GenerationResultPacket::handle)
                .add();
    }

    public static void sendToServer(Object message) {
        CHANNEL.send(message, PacketDistributor.SERVER.noArg());
    }

    public static void sendToPlayer(ServerPlayer player, Object message) {
        CHANNEL.send(message, PacketDistributor.PLAYER.with(player));
    }

    private ModNetwork() {}
}
