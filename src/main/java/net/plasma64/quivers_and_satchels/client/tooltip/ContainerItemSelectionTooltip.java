package net.plasma64.quivers_and_satchels.client.tooltip;

import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;

public class ContainerItemSelectionTooltip extends ContainerItemTooltip {
    private final int selectedItem;

    public ContainerItemSelectionTooltip(ItemStack container,NonNullList<ItemStack> items, int weight, int selectedItem) {
        super(container, items, weight);
        this.selectedItem = selectedItem;
    }

    public int getSelectedItem() {
        return this.selectedItem;
    }
}
