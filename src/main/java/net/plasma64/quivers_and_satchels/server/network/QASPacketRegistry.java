package net.plasma64.quivers_and_satchels.server.network;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;
import net.plasma64.quivers_and_satchels.QuiversAndSatchels;

import java.util.Optional;

public class QASPacketRegistry {
    private static final String PROTOCOL_VERSION = "1";
    public static final SimpleChannel INSTANCE = NetworkRegistry.ChannelBuilder
            .named(ResourceLocation.fromNamespaceAndPath(QuiversAndSatchels.MODID, "network"))
            .clientAcceptedVersions(PROTOCOL_VERSION::equals)
            .serverAcceptedVersions(PROTOCOL_VERSION::equals)
            .networkProtocolVersion(() -> PROTOCOL_VERSION)
            .simpleChannel();
    private static int packetId = 0;

    private static int id() {
        return packetId++;
    }

    public static void register() {
        INSTANCE.registerMessage(id(), ServerboundSelectContainerItemPacket.class, ServerboundSelectContainerItemPacket::write, ServerboundSelectContainerItemPacket::read, ServerboundSelectContainerItemPacket::handle, Optional.of(NetworkDirection.PLAY_TO_SERVER));
    }

}
