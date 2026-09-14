package net.plasma64.quivers_and_satchels.server.event;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraftforge.event.entity.living.LivingGetProjectileEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.plasma64.quivers_and_satchels.QuiversAndSatchels;
import net.plasma64.quivers_and_satchels.server.item.ContainerItemItem;
import net.plasma64.quivers_and_satchels.server.item.QuiverItem;

import java.util.function.Predicate;

@Mod.EventBusSubscriber(modid = QuiversAndSatchels.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class QASCommonEvents {

    @SubscribeEvent
    public static void onGetProjectile(LivingGetProjectileEvent event) {
        LivingEntity entity = event.getEntity();
        ItemStack weapon = event.getProjectileWeaponItemStack();

        if (entity instanceof Player player) {
            if (weapon.getItem() instanceof ProjectileWeaponItem projectileWeaponItem) {
                Predicate<ItemStack> predicate = projectileWeaponItem.getAllSupportedProjectiles();
                ItemStack offhandItemStack = ProjectileWeaponItem.getHeldProjectile(entity, predicate);

                if (EnchantmentHelper.getItemEnchantmentLevel(Enchantments.INFINITY_ARROWS, weapon) > 0) {
                    return;
                }

                if (offhandItemStack.isEmpty()) {
                    for (ItemStack inventoryStack : player.getInventory().items) {
                        if (inventoryStack.getItem() instanceof QuiverItem) {
                            ItemStack projectile = ContainerItemItem.findProjectile(inventoryStack, predicate);

                            if (!projectile.isEmpty()) {
                                event.setProjectileItemStack(projectile);
                                return;
                            }
                        }
                    }
                }
            }
        }
    }
}