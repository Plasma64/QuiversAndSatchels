package net.plasma64.quivers_and_satchels.server.item;

import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;

public class QuiverItem extends ContainerItemItem {
    private static final int ARROW_WEIGHT = 1;

    public QuiverItem(Properties pProperties) {
        super(pProperties);
    }

    @Override
    public boolean canItemBeStored(ItemStack stack) {
        return stack.is(ItemTags.ARROWS);
    }

    @Override
    public int getWeight(ItemStack stack) {
        return ARROW_WEIGHT;
    }

}
