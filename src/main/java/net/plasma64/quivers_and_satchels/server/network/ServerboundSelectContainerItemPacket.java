package net.plasma64.quivers_and_satchels.server.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;
import net.plasma64.quivers_and_satchels.server.item.ContainerItemItem;

import java.util.function.Supplier;

public record ServerboundSelectContainerItemPacket(int slotId, int selectedItemIndex) {

    public static ServerboundSelectContainerItemPacket read(FriendlyByteBuf buf) {
        int slotId = buf.readVarInt();
        int selectedItemIndex = buf.readVarInt();

        if (selectedItemIndex < -1) {
            throw new IllegalArgumentException("Invalid selectedItemIndex: " + selectedItemIndex);
        }

        return new ServerboundSelectContainerItemPacket(slotId, selectedItemIndex);
    }

    public static void write(ServerboundSelectContainerItemPacket packet, FriendlyByteBuf buf) {
        buf.writeVarInt(packet.slotId());
        buf.writeVarInt(packet.selectedItemIndex());
    }

    public static void handle(ServerboundSelectContainerItemPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();

        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();

            if (player == null) {
                return;
            }

            if (packet.slotId() < 0 || packet.slotId() >= player.containerMenu.slots.size()) {
                return;
            }

            Slot slot = player.containerMenu.slots.get(packet.slotId());
            ItemStack stack = slot.getItem();

            if (ContainerItemItem.isContainer(stack)) {
                ContainerItemItem.toggleSelectedItem(stack, packet.selectedItemIndex());
            }
        });

        context.setPacketHandled(true);
    }
}