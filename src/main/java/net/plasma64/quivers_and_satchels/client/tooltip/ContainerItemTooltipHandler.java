package net.plasma64.quivers_and_satchels.client.tooltip;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.plasma64.quivers_and_satchels.QuiversAndSatchels;
import net.plasma64.quivers_and_satchels.server.item.ContainerItemItem;

import javax.annotation.Nullable;
import java.util.List;

public class ContainerItemTooltipHandler implements ClientTooltipComponent {
    private static final ResourceLocation PROGRESS_BAR_TEXTURE = ResourceLocation.fromNamespaceAndPath(QuiversAndSatchels.MODID, "textures/container/containeritem/progressbar.png");
    private static final ResourceLocation SLOT_HIGHLIGHT_BACK_TEXTURE = ResourceLocation.fromNamespaceAndPath(QuiversAndSatchels.MODID, "textures/container/containeritem/slot_highlight_back.png");
    private static final ResourceLocation SLOT_HIGHLIGHT_FRONT_TEXTURE = ResourceLocation.fromNamespaceAndPath(QuiversAndSatchels.MODID, "textures/container/containeritem/slot_highlight_front.png");
    private static final ResourceLocation SLOT_BACKGROUND_TEXTURE = ResourceLocation.fromNamespaceAndPath(QuiversAndSatchels.MODID,"textures/container/containeritem/slot_background.png");

    private static final Component FULL = Component.translatable("item.quivers_and_satchels.containeritem.full");
    private static final Component EMPTY = Component.translatable("item.quivers_and_satchels.containeritem.empty");

    private final ItemStack container;
    private final NonNullList<ItemStack> items;
    private final int weight;
    private int selectedItem;

    public ContainerItemTooltipHandler(ContainerItemSelectionTooltip tooltip) {
        this.container = tooltip.getContainer();
        this.items = tooltip.getItems();
        this.weight = tooltip.getWeight();
        this.selectedItem = tooltip.getSelectedItem();
    }

    private Component getEmptyDescription() {
        if (this.container.getItem() instanceof ContainerItemItem containerItem) {
            return containerItem.getEmptyDescription();
        }

        return Component.empty();
    }

    public int getSelectedItem() {
        return this.selectedItem;
    }

    public boolean hasSelectedItem() {
        return this.selectedItem != -1;
    }

    public int getWeight() {
        return this.weight;
    }

    @Override
    public int getWidth(Font pFont) {
        return 96;
    }

    @Override
    public int getHeight() {
        return this.items.isEmpty() ? 39 : this.backgroundHeight();
    }

    private int backgroundHeight() {
        return this.itemGridHeight() + 13 + 8;
    }

    private int itemGridHeight() {
        return this.gridSizeY() * 24;
    }

    private int getContentXOffset(int width) {
        return (width - 96) / 2;
    }

    private int gridSizeY() {
        return Mth.positiveCeilDiv(this.slotCount(), 4);
    }

    public int slotCount() {
        return Math.min(12, this.items.size());
    }

    @Override
    public void renderImage(Font pFont, int pX, int pY, GuiGraphics pGuiGraphics) {
        if (this.items.isEmpty()) {
            this.renderEmptyContainerTooltip(pFont, pX, pY, this.getWidth(pFont), pGuiGraphics);
        } else {
            this.renderContainerWithItemsTooltip(pFont, pX, pY, this.getWidth(pFont), pGuiGraphics);
        }
    }

    private void renderEmptyContainerTooltip(Font font, int x, int y, int width, GuiGraphics graphics) {
        int xOffset = x + this.getContentXOffset(width);

        this.drawEmptyDescription(xOffset, y, font, graphics);

        this.drawProgressBar(xOffset,y + this.getEmptyDescriptionTextHeight(font) + 4, font, graphics);
    }

    private void renderContainerWithItemsTooltip(Font font, int x, int y, int width, GuiGraphics graphics) {
        boolean maxDisplay = this.items.size() > 12;

        List<ItemStack> stacks = this.getShownItems(ContainerItemItem.getItemsToShow(this.items));

        int xOffset = x + this.getContentXOffset(width) + 96;

        int yOffset = y + this.gridSizeY() * 24;

        int index = 1;

        for (int row = 1; row <= this.gridSizeY(); row++) {
            for (int column = 1; column <= 4; column++) {
                int slotX = xOffset - column * 24;
                int slotY = yOffset - row * 24;

                if (this.shouldRenderSurplusText(maxDisplay, column, row)) {
                    this.renderCount(slotX, slotY, this.getAmountOfHiddenItems(stacks), font, graphics);
                } else if (this.shouldRenderItemSlot(stacks, index)) {
                    this.renderSlot(index, slotX, slotY, stacks, index, font, graphics);
                    index++;
                }
            }
        }

        this.drawSelectedItemTooltip(font, graphics, x, y, width);

        this.drawProgressBar(x + this.getContentXOffset(width), y + this.itemGridHeight() + 4, font, graphics);
    }

    private List<ItemStack> getShownItems(int max) {
        int size = Math.min(this.items.size(), max);
        return this.items.subList(0, size);
    }

    private boolean shouldRenderSurplusText(boolean maxDisplay, int column, int row) {
        return maxDisplay && column * row == 1;
    }

    private boolean shouldRenderItemSlot(List<ItemStack> items, int itemIndex) {
        return items.size() >= itemIndex;
    }

    private int getAmountOfHiddenItems(List<ItemStack> items) {
        return this.items.stream().skip(items.size()).mapToInt(ItemStack::getCount).sum();
    }

    private void renderSlot(int index, int x, int y, List<ItemStack> stacks, int seed, Font font, GuiGraphics graphics) {
        int itemIndex = stacks.size() - index;

        boolean selected = itemIndex == this.getSelectedItem();

        ItemStack stack = stacks.get(itemIndex);

        if (selected) {
            RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();
            graphics.blit(SLOT_HIGHLIGHT_BACK_TEXTURE, x, y, 0, 0, 0, 24, 24, 24, 24);
            RenderSystem.disableBlend();
        } else {
            graphics.blit(SLOT_BACKGROUND_TEXTURE, x, y, 0, 0, 0, 24, 24, 24, 24);
        }

        graphics.renderItem(stack, x + 4, y + 4, seed);
        graphics.renderItemDecorations(font, stack, x + 4, y + 4);

        if (selected) {
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            graphics.blit(SLOT_HIGHLIGHT_FRONT_TEXTURE, x, y, 0, 0, 0, 24, 24, 24, 24);
            RenderSystem.disableBlend();
        }
    }

    private void renderCount(int x, int y, int value, Font font, GuiGraphics graphics) {
        graphics.drawCenteredString(font, "+" + value, x + 12, y + 10, -1);
    }

    private void drawSelectedItemTooltip(Font font, GuiGraphics graphics, int x, int y, int width) {
        if (!this.hasSelectedItem()) {
            return;
        }

        if (this.getSelectedItem() < 0 ||
                this.getSelectedItem() >= this.items.size()) {
            return;
        }

        ItemStack stack = this.items.get(this.getSelectedItem());

        MutableComponent component = Component.empty().append(stack.getHoverName()).withStyle(stack.getRarity().getStyleModifier());

        if (stack.hasCustomHoverName()) {
            component.withStyle(ChatFormatting.ITALIC);
        }

        int textWidth = font.width(component.getVisualOrderText());

        int xOffset = x + width / 2 - 12;

        graphics.renderTooltip(font, component, xOffset - textWidth / 2, y - 15);
    }

    private void drawProgressBar(int x, int y, Font font, GuiGraphics graphics) {
        int progress = this.getProgressBarFill();
        boolean isFull = getWeight() >= ContainerItemItem.MAX_WEIGHT;

        if (progress > 0) {
            graphics.blitNineSliced(PROGRESS_BAR_TEXTURE, x + 1, y, progress > 1 ? progress : 2, 13, 2, 6, 6, isFull ? 6 : 0, 12);
        }

        graphics.blitNineSliced(PROGRESS_BAR_TEXTURE, x, y, 96, 13, 2, 12, 12, 0, 0);

        Component fillText = this.getProgressBarFillText();

        if (fillText != null) {
            graphics.drawCenteredString(font, fillText, x + 48, y + 3, -1);
        }
    }

    private void drawEmptyDescription(int x, int y, Font font, GuiGraphics graphics) {
        graphics.drawWordWrap(font, getEmptyDescription(), x, y, 96, -5592406);
    }

    private int getEmptyDescriptionTextHeight(Font font) {
        return font.split(getEmptyDescription(), 96).size() * 9;
    }

    private int getProgressBarFill() {
        return Mth.clamp((getWeight() * 94) / ContainerItemItem.MAX_WEIGHT, 0, 94);
    }

    @Nullable
    private Component getProgressBarFillText() {
        if (this.items.isEmpty()) {
            return EMPTY;
        }

        return getWeight() >= ContainerItemItem.MAX_WEIGHT ? FULL : null;
    }
}