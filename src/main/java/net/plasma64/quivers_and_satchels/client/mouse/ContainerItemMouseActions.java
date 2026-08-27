package net.plasma64.quivers_and_satchels.client.mouse;

import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.plasma64.quivers_and_satchels.misc.ScrollWheelHandler;
import net.plasma64.quivers_and_satchels.server.item.ContainerItemItem;
import net.plasma64.quivers_and_satchels.server.network.QASPacketRegistry;
import net.plasma64.quivers_and_satchels.server.network.ServerboundSelectContainerItemPacket;
import org.joml.Vector2i;


// Credit to VanillaBackport
public class ContainerItemMouseActions implements IItemSlotMouseAction {
    public static final ContainerItemMouseActions INSTANCE = new ContainerItemMouseActions();
    private final ScrollWheelHandler scrollWheelHandler = new ScrollWheelHandler();

    @Override
    public boolean matches(Slot slot) {
        return ContainerItemItem.isContainer(slot.getItem());
    }

    @Override
    public boolean onMouseScrolled(double scrollDelta, int i, ItemStack stack) {
        int itemsToShow = ContainerItemItem.getNumberOfItemsToShow(stack);

        if (itemsToShow == 0) return false;

        Vector2i scroll = this.scrollWheelHandler.onMouseScroll(scrollDelta);
        int delta = scroll.y == 0 ? -scroll.x : scroll.y;

        if (delta != 0) {
            int selectedItem = ContainerItemItem.getSelectedItem(stack);
            int selectedItemIndex = ScrollWheelHandler.getNextScrollWheelSelection(delta, selectedItem, itemsToShow);

            if (selectedItem != selectedItemIndex) {
                this.toggleSelectedContainerItem(stack, i, selectedItemIndex);
            }
        }
        return true;
    }

    @Override
    public void onStopHovering(Slot slot) {
        this.unselectedContainerItem(slot.getItem(), slot.index);
    }

    @Override
    public void onSlotClicked(Slot slot, ClickType clickType) {
        if (clickType == ClickType.QUICK_MOVE || clickType == ClickType.SWAP) {
            this.unselectedContainerItem(slot.getItem(), slot.index);
        }
    }

    private void toggleSelectedContainerItem(ItemStack stack, int slotId, int selectedItemIndex) {
        if (selectedItemIndex < ContainerItemItem.getNumberOfItemsToShow(stack)) {
            ContainerItemItem.toggleSelectedItem(stack, selectedItemIndex);
            QASPacketRegistry.INSTANCE.sendToServer(new ServerboundSelectContainerItemPacket(slotId, selectedItemIndex));
        }
    }

    public void unselectedContainerItem(ItemStack stack, int slotId) {
        this.toggleSelectedContainerItem(stack, slotId, -1);
    }
}
