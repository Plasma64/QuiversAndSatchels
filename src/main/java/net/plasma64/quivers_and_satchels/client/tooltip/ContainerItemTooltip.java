package net.plasma64.quivers_and_satchels.client.tooltip;

import net.minecraft.core.NonNullList;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;

public class ContainerItemTooltip implements TooltipComponent {
    private final ItemStack container;
    private final NonNullList<ItemStack> items;
    private final int weight;

    public ContainerItemTooltip(ItemStack container, NonNullList<ItemStack> items, int weight) {
        this.container = container;
        this.items = items;
        this.weight = weight;
    }

    public ItemStack getContainer() {
        return container;
    }

    public NonNullList<ItemStack> getItems() {
        return this.items;
    }

    public int getWeight() {
        return this.weight;
    }
}
