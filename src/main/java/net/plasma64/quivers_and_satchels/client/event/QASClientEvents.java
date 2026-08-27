package net.plasma64.quivers_and_satchels.client.event;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.plasma64.quivers_and_satchels.QuiversAndSatchels;
import net.plasma64.quivers_and_satchels.client.tooltip.ContainerItemSelectionTooltip;
import net.plasma64.quivers_and_satchels.client.tooltip.ContainerItemTooltipHandler;

@Mod.EventBusSubscriber(modid = QuiversAndSatchels.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class QASClientEvents {

    @SubscribeEvent
    public static void registerTooltipComponents(RegisterClientTooltipComponentFactoriesEvent event) {
        event.register(ContainerItemSelectionTooltip.class, ContainerItemTooltipHandler::new);
    }
}
