package net.plasma64.quivers_and_satchels.client.mouse;

import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public interface IItemSlotMouseAction {
    boolean matches(Slot slot);

    boolean onMouseScrolled(double scrollDelta, int i, ItemStack stack);

    void onStopHovering(Slot slot);

    void onSlotClicked(Slot slot, ClickType clickType);
}
