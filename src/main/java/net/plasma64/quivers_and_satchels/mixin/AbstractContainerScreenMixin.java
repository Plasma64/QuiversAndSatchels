package net.plasma64.quivers_and_satchels.mixin;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import net.plasma64.quivers_and_satchels.client.mouse.ContainerItemMouseActions;
import net.plasma64.quivers_and_satchels.server.item.ContainerItemItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin {

    @Unique
    private Slot qas$previousHoveredSlot;

    @Inject(method = "render", at = @At("HEAD"))
    private void qas$trackHoveredSlot(GuiGraphics graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        AbstractContainerScreen<?> screen = (AbstractContainerScreen<?>)(Object)this;
        Slot currentSlot = screen.getSlotUnderMouse();

        if (qas$previousHoveredSlot != currentSlot) {
            if (qas$previousHoveredSlot != null && qas$previousHoveredSlot.hasItem() && ContainerItemItem.isContainer(qas$previousHoveredSlot.getItem())) {
                ContainerItemMouseActions.INSTANCE.onStopHovering(qas$previousHoveredSlot);
            }

            qas$previousHoveredSlot = currentSlot;
        }
    }
}