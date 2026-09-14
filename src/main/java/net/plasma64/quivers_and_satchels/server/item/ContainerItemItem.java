package net.plasma64.quivers_and_satchels.server.item;

import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.level.Level;
import net.plasma64.quivers_and_satchels.client.tooltip.ContainerItemSelectionTooltip;
import net.plasma64.quivers_and_satchels.misc.ContainerItemColoring;
import net.plasma64.quivers_and_satchels.misc.QASSoundEvents;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Stream;

public class ContainerItemItem extends Item {
    private static final String TAG_ITEMS = "Items";
    private static final String TAG_SELECTED_ITEM = "SelectedItem";

    public static final int MAX_WEIGHT = 64;
    private static final int NO_SELECTED_ITEM = -1;

    private static final int FULL_BAR_COLOR = ContainerItemColoring.colorFromFloat(1.0F, 1.0F, 0.33F, 0.33F);
    private static final int BAR_COLOR = ContainerItemColoring.colorFromFloat(1.0F, 0.44F, 0.53F, 1.0F);

    public ContainerItemItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean overrideStackedOnOther(ItemStack pStack, Slot pSlot, ClickAction pAction, Player pPlayer) {
        ItemStack itemInSlot = pSlot.getItem();

        if (pAction == ClickAction.PRIMARY && !itemInSlot.isEmpty()) {
            if (tryTransfer(pStack, pSlot, pPlayer) > 0) {
                playInsertSound(pPlayer);
            } else {
                playInsertFailSound(pPlayer);
            }

            broadcastChangesOnContainerMenu(pPlayer);
            return true;
        }

        if (pAction == ClickAction.SECONDARY && itemInSlot.isEmpty()) {
            ItemStack removed = removeOne(pStack);

            if (removed != null) {
                ItemStack remainder = pSlot.safeInsert(removed);

                if (!remainder.isEmpty()) {
                    tryInsert(pStack, remainder);
                } else {
                    playRemoveOneSound(pPlayer);
                }
            }

            broadcastChangesOnContainerMenu(pPlayer);
            return true;
        }

        return false;
    }

    @Override
    public boolean overrideOtherStackedOnMe(ItemStack pStack, ItemStack pOther, Slot pSlot, ClickAction pAction, Player pPlayer, SlotAccess pAccess) {
        if (pAction == ClickAction.PRIMARY && !pOther.isEmpty()) {
            if (pSlot.allowModification(pPlayer) && tryInsert(pStack, pOther) > 0) {
                playInsertSound(pPlayer);
            } else {
                playInsertFailSound(pPlayer);
            }

            broadcastChangesOnContainerMenu(pPlayer);
            return true;
        }

        if (pAction == ClickAction.SECONDARY && pOther.isEmpty()) {
            if (pSlot.allowModification(pPlayer)) {
                ItemStack removed = removeOne(pStack);

                if (removed != null) {
                    playRemoveOneSound(pPlayer);
                    pAccess.set(removed);
                }
            }


            broadcastChangesOnContainerMenu(pPlayer);
            return true;
        }

        return false;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level pLevel, Player pPlayer, InteractionHand pUsedHand) {
        ItemStack container = pPlayer.getItemInHand(pUsedHand);

        if (dropContents(container, pPlayer)) {
            playDropContentsSound(pPlayer);
            pPlayer.awardStat(Stats.ITEM_USED.get(this));
            return InteractionResultHolder.sidedSuccess(container, pLevel.isClientSide());
        } else {
            return InteractionResultHolder.fail(container);
        }
    }

    @Override
    public boolean isBarVisible(ItemStack pStack) {
        return getContentWeight(pStack) > 0;
    }

    @Override
    public int getBarColor(ItemStack pStack) {
        return getContentWeight(pStack) >= MAX_WEIGHT ? FULL_BAR_COLOR : BAR_COLOR;
    }

    @Override
    public int getBarWidth(ItemStack pStack) {
        int weight = getContentWeight(pStack);
        return Math.min(1 + ((weight * 12) / MAX_WEIGHT), 13);
    }

    @Override
    public Optional<TooltipComponent> getTooltipImage(ItemStack pStack) {
        NonNullList<ItemStack> items = NonNullList.create();
        getContents(pStack).forEach(items::add);

        return Optional.of(new ContainerItemSelectionTooltip(pStack, items, getContentWeight(pStack), getSelectedItem(pStack)));
    }

    @Override
    public void onDestroyed(ItemEntity itemEntity, DamageSource damageSource) {
        ItemUtils.onContainerDestroyed(itemEntity, getContents(itemEntity.getItem()));
    }

    public void playRemoveOneSound(Entity entity) {
        entity.playSound(SoundEvents.BUNDLE_REMOVE_ONE, 0.8F, 0.8F + entity.level().getRandom().nextFloat() * 0.4F);
    }

    public void playInsertSound(Entity entity) {
        entity.playSound(SoundEvents.BUNDLE_INSERT, 0.8F, 0.8F + entity.level().getRandom().nextFloat() * 0.4F);
    }

    public void playDropContentsSound(Entity entity) {
        entity.playSound(SoundEvents.BUNDLE_DROP_CONTENTS, 0.8F, 0.8F + entity.level().getRandom().nextFloat() * 0.4F);
    }

    public void playInsertFailSound(Entity entity) {
        entity.playSound(QASSoundEvents.BUNDLE_INSERT_FAIL.get(), 1.8F, 1.0F);
    }

    private static void broadcastChangesOnContainerMenu(Player player) {
        if (player.containerMenu != null) {
            try {
                player.containerMenu.slotsChanged(player.getInventory());
            } catch (IndexOutOfBoundsException ignored) {}
        }
    }


    public Component getEmptyDescription() {
        return Component.translatable(this.getDescriptionId() + ".empty.description");
    }

    public static boolean isContainer(ItemStack stack) {
        return stack.getItem() instanceof ContainerItemItem;
    }

    public boolean canItemBeStored(ItemStack stack) {
        return false;
    }

    public int getWeight(ItemStack stack) {
        return MAX_WEIGHT;
    }


    // Gets the weight all the items in the Container
    public static int getContentWeight(ItemStack container) {
        if (!isContainer(container)) {
            return 0;
        }

        CompoundTag tag = container.getTag();

        if (tag == null || !tag.contains(TAG_ITEMS, Tag.TAG_LIST)) {
            return 0;
        }

        ContainerItemItem containerItem = (ContainerItemItem) container.getItem();
        ListTag items = tag.getList(TAG_ITEMS, Tag.TAG_COMPOUND);
        int totalWeight = 0;

        for (int i = 0; i < items.size(); i++) {
            ItemStack item = ItemStack.of(items.getCompound(i));

            totalWeight += containerItem.getWeight(item) * item.getCount();

            if (totalWeight >= MAX_WEIGHT) {
                return MAX_WEIGHT;
            }
        }

        return totalWeight;
    }

    // How much weight per item to add
    private static int getMaxAmountToAdd(ItemStack container, ItemStack item) {
        if (!isContainer(container)) {
            return 0;
        }

        ContainerItemItem containerItem = (ContainerItemItem) container.getItem();
        int itemWeight = containerItem.getWeight(item);

        if (itemWeight <= 0 || itemWeight >= MAX_WEIGHT) {
            return 0;
        }

        int remaining = MAX_WEIGHT - getContentWeight(container);

        if (remaining <= 0) {
            return 0;
        }

        return Math.max(remaining / itemWeight, 0);
    }

    // Gets contents of the Container
    public static Stream<ItemStack> getContents(ItemStack container) {
        CompoundTag tag = container.getTag();

        if (tag == null || !tag.contains(TAG_ITEMS, Tag.TAG_LIST)) {
            return Stream.empty();
        }

        ListTag items = tag.getList(TAG_ITEMS, Tag.TAG_COMPOUND);

        return items.stream().map(nbt -> ItemStack.of((CompoundTag) nbt));
    }

    // Does the item stacking stuff
    private static Optional<CompoundTag> getMatchingItem(ItemStack stack, ListTag items) {
        if (!stack.isStackable()) {
            return Optional.empty();
        }

        for (int i = 0; i < items.size(); i++) {
            CompoundTag tag = items.getCompound(i);

            ItemStack stored = ItemStack.of(tag);

            if (ItemStack.isSameItemSameTags(stored, stack)) {
                return Optional.of(tag);
            }
        }

        return Optional.empty();
    }

    // Try to insert item into container
    public static int tryInsert(ItemStack container, ItemStack item) {
        if (!isContainer(container)) {
            return 0;
        }

        ContainerItemItem containerItem = (ContainerItemItem) container.getItem();

        if (!containerItem.canItemBeStored(item)) {
            return 0;
        }

        CompoundTag tag = container.getOrCreateTag();

        if (!tag.contains(TAG_ITEMS, Tag.TAG_LIST)) {
            tag.put(TAG_ITEMS, new ListTag());
        }

        ListTag items = tag.getList(TAG_ITEMS, Tag.TAG_COMPOUND);

        int maxToAdd = Math.min(item.getCount(), getMaxAmountToAdd(container, item));

        if (maxToAdd <= 0) {
            return 0;
        }

        Optional<CompoundTag> matchingItem = getMatchingItem(item, items);

        if (matchingItem.isPresent()) {
            CompoundTag itemTag = matchingItem.get();
            ItemStack existingStack = ItemStack.of(itemTag);

            existingStack.grow(maxToAdd);
            existingStack.save(itemTag);
            items.remove(itemTag);
            items.add(0, itemTag);
        } else {
            ItemStack newStack = item.copyWithCount(maxToAdd);
            CompoundTag newTag = new CompoundTag();
            newStack.save(newTag);
            items.add(0, newTag);
        }

        item.shrink(maxToAdd);
        return maxToAdd;
    }

    // Try to move item from container
    public static int tryTransfer(ItemStack container, Slot slot, Player player) {
        ItemStack slotStack = slot.getItem();

        if (!isContainer(container)) {
            return 0;
        }

        ContainerItemItem containerItem = (ContainerItemItem) container.getItem();

        if (!containerItem.canItemBeStored(slotStack)) {
            return 0;
        }

        int maxToAdd = Math.min(slotStack.getCount(), getMaxAmountToAdd(container, slotStack));

        if (maxToAdd <= 0) {
            return 0;
        }

        ItemStack takenStack = slot.safeTake(slotStack.getCount(), maxToAdd, player);

        return tryInsert(container, takenStack);
    }

    // Remove item from container
    @Nullable
    public static ItemStack removeOne(ItemStack container) {
        if (!isContainer(container)) {
            return null;
        }

        CompoundTag tag = container.getOrCreateTag();

        if (!tag.contains(TAG_ITEMS, Tag.TAG_LIST)) {
            return null;
        }

        ListTag items = tag.getList(TAG_ITEMS, Tag.TAG_COMPOUND);

        if (items.isEmpty()) {
            return null;
        }

        int selectedItem = getSelectedItem(container);
        int index = isValidIndex(selectedItem, items.size()) ? selectedItem : 0;

        if (!isValidIndex(index, items.size())) {
            return null;
        }

        CompoundTag itemTag = items.getCompound(index);
        ItemStack removedItem = ItemStack.of(itemTag);

        items.remove(index);

        if (items.isEmpty()) {
            container.removeTagKey(TAG_ITEMS);
        }

        setSelectedItem(container, NO_SELECTED_ITEM);

        return removedItem;
    }

    // Drop item from container
    public static boolean dropContents(ItemStack container, Player player) {
        ItemStack removed = removeOne(container);

        if (removed != null) {
            player.drop(removed, true);
            return true;
        }

        return false;
    }

    // Sets the Selected Item
    public static void setSelectedItem(ItemStack container, int index) {
        if (!isContainer(container)) {
            return;
        }

        CompoundTag tag = container.getOrCreateTag();

        tag.putInt(TAG_SELECTED_ITEM, index);
    }

    // Gets the Selected Item
    public static int getSelectedItem(ItemStack container) {
        if (!isContainer(container)) {
            return NO_SELECTED_ITEM;
        }

        CompoundTag tag = container.getTag();

        if (tag == null || !tag.contains(TAG_SELECTED_ITEM, Tag.TAG_INT)) {
            return NO_SELECTED_ITEM;
        }

        int selectedItem = tag.getInt(TAG_SELECTED_ITEM);

        if (!tag.contains(TAG_ITEMS, Tag.TAG_LIST)) {
            return NO_SELECTED_ITEM;
        }

        ListTag items = tag.getList(TAG_ITEMS, Tag.TAG_COMPOUND);

        if (!isValidIndex(selectedItem, items.size())) {
            return NO_SELECTED_ITEM;
        }

        return selectedItem;
    }

    // Toggles the Selected Item
    public static void toggleSelectedItem(ItemStack container, int index) {
        if (!isContainer(container)) {
            return;
        }

        CompoundTag tag = container.getOrCreateTag();

        if (!tag.contains(TAG_ITEMS, Tag.TAG_LIST)) {
            setSelectedItem(container, NO_SELECTED_ITEM);
            return;
        }

        ListTag items = tag.getList(TAG_ITEMS, Tag.TAG_COMPOUND);

        int selected0 = tag.getInt(TAG_SELECTED_ITEM);

        int selected = selected0 != index && isValidIndex(index, items.size()) ? index : NO_SELECTED_ITEM;

        setSelectedItem(container, selected);
    }

    public static ItemStack getSelectedItemStack(ItemStack container) {
        if (!isContainer(container)) {
            return ItemStack.EMPTY;
        }

        int selectedIndex = getSelectedItem(container);

        if (selectedIndex == NO_SELECTED_ITEM) {
            return ItemStack.EMPTY;
        }

        CompoundTag tag = container.getTag();

        if (tag == null || !tag.contains(TAG_ITEMS, Tag.TAG_LIST)) {
            return ItemStack.EMPTY;
        }

        ListTag items = tag.getList(TAG_ITEMS, Tag.TAG_COMPOUND);

        if (!isValidIndex(selectedIndex, items.size())) {
            return ItemStack.EMPTY;
        }

        return ItemStack.of(items.getCompound(selectedIndex));
    }

    // Gets the number of items to display on screen
    public static int getNumberOfItemsToShow(ItemStack container) {
        CompoundTag tag = container.getTag();

        if (tag != null && tag.contains(TAG_ITEMS, Tag.TAG_LIST)) {
            return getItemsToShow(tag.getList(TAG_ITEMS, Tag.TAG_COMPOUND));
        }

        return 0;
    }

    public static boolean tryInsertIntoContainer(Player player, ItemStack itemStack) {
        for (ItemStack container : player.getInventory().items) {
            if (!isContainer(container)) {
                continue;
            }

            if (tryInsert(container, itemStack) > 0) {
                return true;
            }
        }

        return false;
    }

    // Gets the items to display on screen
    public static int getItemsToShow(List<?> items) {
        int contents = items.size();
        int maxDisplay = contents > 12 ? 11 : 12;
        int remainder = contents % 4;
        int padding = remainder == 0 ? 0 : 4 - remainder;

        return Math.min(contents, maxDisplay - padding);
    }

    private static boolean isValidIndex(int index, int size) {
        return index >= 0 && index < size;
    }

    // Find projectile connected to item
    public static ItemStack findProjectile(ItemStack container, Predicate<ItemStack> predicate) {
        if (!isContainer(container)) {
            return ItemStack.EMPTY;
        }

        return getContents(container).filter(stack -> !stack.isEmpty() && predicate.test(stack)).findFirst().orElse(ItemStack.EMPTY);
    }

    // Shrink found item
    public static void consumeItem(ItemStack container, Predicate<ItemStack> predicate) {
        if (!isContainer(container)) {
            return;
        }

        CompoundTag tag = container.getTag();

        if (tag != null && tag.contains(TAG_ITEMS, Tag.TAG_LIST)) {
            ListTag items = tag.getList(TAG_ITEMS, Tag.TAG_COMPOUND);

            for (int i = 0; i < items.size(); i++) {
                CompoundTag itemTag = items.getCompound(i);
                ItemStack storedItem = ItemStack.of(itemTag);


                if (storedItem.isEmpty() || !predicate.test(storedItem)) {
                    continue;
                }

                storedItem.shrink(1);

                if (storedItem.isEmpty()) {
                    items.remove(i);
                } else {
                    storedItem.save(itemTag);
                }

                if (items.isEmpty()) {
                    container.removeTagKey(TAG_ITEMS);
                }

                return;
            }
        }
    }
}