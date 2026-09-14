package net.plasma64.quivers_and_satchels.mixin;

import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.plasma64.quivers_and_satchels.server.item.ContainerItemItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractArrow.class)
public abstract class AbstractArrowMixin {
    @Shadow public AbstractArrow.Pickup pickup;
    @Shadow protected abstract ItemStack getPickupItem();


    @Inject(method = "playerTouch", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/projectile/AbstractArrow;tryPickup(Lnet/minecraft/world/entity/player/Player;)Z"), cancellable = true)
    public void putArrowInContainer(Player player, CallbackInfo ci) {
        if (this.pickup != AbstractArrow.Pickup.ALLOWED) {
            return;
        }

        ItemStack pickupStack = this.getPickupItem();

        if (!pickupStack.is(ItemTags.ARROWS)) {
            return;
        }

        if (ContainerItemItem.tryInsertIntoContainer(player, pickupStack)) {
            AbstractArrow arrow = (AbstractArrow) (Object) this;

            player.take(arrow, 1);
            arrow.discard();
            ci.cancel();
        }
    }
}
