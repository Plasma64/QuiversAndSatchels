package net.plasma64.quivers_and_satchels;

import com.mojang.logging.LogUtils;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.plasma64.quivers_and_satchels.misc.QASSoundEvents;
import net.plasma64.quivers_and_satchels.server.item.QASItemRegistry;
import net.plasma64.quivers_and_satchels.server.network.QASPacketRegistry;
import org.slf4j.Logger;

@Mod(QuiversAndSatchels.MODID)
public class QuiversAndSatchels {
    public static final String MODID = "quivers_and_satchels";
    private static final Logger LOGGER = LogUtils.getLogger();

    public QuiversAndSatchels(FMLJavaModLoadingContext context) {
        IEventBus modEventBus = context.getModEventBus();
        MinecraftForge.EVENT_BUS.register(this);
        QASPacketRegistry.register();
        QASItemRegistry.register(modEventBus);
        QASSoundEvents.register(modEventBus);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {

        });
    }
}