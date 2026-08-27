package net.plasma64.quivers_and_satchels.server.item;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.level.Level;

public class SatchelItem extends ContainerItemItem {
    private static final int POTION_WEIGHT = 4;

    public SatchelItem(Properties pProperties) {
        super(pProperties);
    }

    @Override
    public boolean canItemBeStored(ItemStack stack) {
        return stack.getItem() instanceof PotionItem;
    }

    @Override
    public int getWeight(ItemStack stack) {
        return POTION_WEIGHT;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level pLevel, Player pPlayer, InteractionHand pUsedHand) {
        ItemStack satchel = pPlayer.getItemInHand(pUsedHand);

        if (pUsedHand == InteractionHand.OFF_HAND && pPlayer.getMainHandItem().isEmpty()) {
            if (!pLevel.isClientSide) {
                ItemStack potion = ContainerItemItem.removeOne(satchel);

                if (potion != null && !potion.isEmpty()) {
                    pPlayer.setItemInHand(InteractionHand.MAIN_HAND, potion);
                    pPlayer.getCooldowns().addCooldown(satchel.getItem(), 20);
                    playRemoveOneSound(pPlayer);
                }
            }

            return InteractionResultHolder.sidedSuccess(satchel, pLevel.isClientSide);
        }

        return super.use(pLevel, pPlayer, pUsedHand);
    }
}
