package net.plasma64.quivers_and_satchels.client.event;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.plasma64.quivers_and_satchels.QuiversAndSatchels;
import net.plasma64.quivers_and_satchels.client.mouse.ContainerItemMouseActions;
import net.plasma64.quivers_and_satchels.server.item.ContainerItemItem;

@Mod.EventBusSubscriber(modid = QuiversAndSatchels.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class QASClientScreenEvents {

    @SubscribeEvent
    public static void onMouseScrolled(ScreenEvent.MouseScrolled event) {
        if (!(event.getScreen() instanceof AbstractContainerScreen<?> screen)) {
            return;
        }

        Slot slot = screen.getSlotUnderMouse();

        if (slot == null || !slot.hasItem()) {
            return;
        }

        if (!ContainerItemItem.isContainer(slot.getItem())) {
            return;
        }

        double scrollDelta = event.getScrollDelta();

        if (ContainerItemMouseActions.INSTANCE.onMouseScrolled(scrollDelta, slot.index, slot.getItem())) {
            event.setCanceled(true);
        }
    }
}