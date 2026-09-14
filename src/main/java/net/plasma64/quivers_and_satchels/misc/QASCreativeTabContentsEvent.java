package net.plasma64.quivers_and_satchels.misc;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.common.util.MutableHashedLinkedMap;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.plasma64.quivers_and_satchels.QuiversAndSatchels;
import net.plasma64.quivers_and_satchels.server.item.QASItemRegistry;

@Mod.EventBusSubscriber(modid = QuiversAndSatchels.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class QASCreativeTabContentsEvent {

    @SubscribeEvent
    public static void addCreative(BuildCreativeModeTabContentsEvent event) {
        ResourceKey<CreativeModeTab> key = event.getTabKey();
        MutableHashedLinkedMap<ItemStack, CreativeModeTab.TabVisibility> entries = event.getEntries();

        if (key == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            entries.putBefore( new ItemStack(Items.MAP), new ItemStack(QASItemRegistry.QUIVER.get()), CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
            entries.putAfter( new ItemStack(QASItemRegistry.QUIVER.get()), new ItemStack(QASItemRegistry.SATCHEL.get()), CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
        }
    }
}
