package net.plasma64.quivers_and_satchels.mixin;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.plasma64.quivers_and_satchels.server.item.ContainerItemItem;
import net.plasma64.quivers_and_satchels.server.item.QuiverItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Predicate;

@Mixin(BowItem.class)
public class BowItemMixin {

    @Inject(method = "releaseUsing", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;shrink(I)V"))
    private void consumeQuiverProjectile(ItemStack itemStack, Level level, LivingEntity entity, int timeLeft, CallbackInfo ci) {
        Predicate<ItemStack> predicate = ((ProjectileWeaponItem) itemStack.getItem()).getSupportedHeldProjectiles();
        ItemStack offhandItemStack = ProjectileWeaponItem.getHeldProjectile(entity, predicate);

        if (entity instanceof Player player) {
            if (player.getAbilities().instabuild) {
                return;
            }

            if (EnchantmentHelper.getItemEnchantmentLevel(Enchantments.INFINITY_ARROWS, itemStack) > 0) {
                return;
            }

            if (offhandItemStack.isEmpty()) {
                for (ItemStack inventoryStack : player.getInventory().items) {
                    if (inventoryStack.getItem() instanceof QuiverItem) {
                        ItemStack quiverProjectile = ContainerItemItem.findProjectile(inventoryStack, predicate);

                        if (!quiverProjectile.isEmpty()) {
                            ContainerItemItem.consumeItem(inventoryStack, predicate);
                            return;
                        }
                    }
                }
            }
        }
    }
}