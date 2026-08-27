package net.plasma64.quivers_and_satchels.mixin;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.plasma64.quivers_and_satchels.server.item.ContainerItemItem;
import net.plasma64.quivers_and_satchels.server.item.QuiverItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.Predicate;

@Mixin(CrossbowItem.class)
public class CrossbowItemMixin {

    @Inject(method = "loadProjectile", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;split(I)Lnet/minecraft/world/item/ItemStack;"))
    private static void consumeQuiverProjectile(LivingEntity shooter, ItemStack crossbow, ItemStack projectile, boolean hasAmmo, boolean isCreative, CallbackInfoReturnable<Boolean> cir) {
        if (shooter instanceof Player player) {
            if (isCreative || hasAmmo || projectile.isEmpty()) {
                return;
            }

            Predicate<ItemStack> predicate = ((ProjectileWeaponItem) crossbow.getItem()).getAllSupportedProjectiles();
            ItemStack offhandItemStack = ProjectileWeaponItem.getHeldProjectile(shooter, predicate);

            if (offhandItemStack.isEmpty()) {
                for (ItemStack inventoryStack : player.getInventory().items) {
                    if (inventoryStack.getItem() instanceof QuiverItem) {
                        ItemStack quiverProjectile = ContainerItemItem.findProjectile(inventoryStack, predicate);

                        if (!quiverProjectile.isEmpty() && ItemStack.isSameItemSameTags(quiverProjectile, projectile)) {
                            ContainerItemItem.consumeItem(inventoryStack, predicate);
                            return;
                        }
                    }
                }
            }
        }
    }
}
