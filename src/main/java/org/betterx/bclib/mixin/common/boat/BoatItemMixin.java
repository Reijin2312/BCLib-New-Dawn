package org.betterx.bclib.mixin.common.boat;

import org.betterx.bclib.items.boat.CustomBoatTypeOverride;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.item.BoatItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BoatItem.class)
public class BoatItemMixin {
    @Inject(method = "getBoat", at = @At("RETURN"), remap = false)
    private void bclib$setBoatType(
            Level level, HitResult hit, ItemStack stack, Player player,
            CallbackInfoReturnable<AbstractBoat> callback
    ) {
        if (this instanceof CustomBoatTypeOverride item
                && callback.getReturnValue() instanceof CustomBoatTypeOverride boat) {
            boat.bcl_setCustomType(item.bcl_getCustomType());
        }
    }
}
