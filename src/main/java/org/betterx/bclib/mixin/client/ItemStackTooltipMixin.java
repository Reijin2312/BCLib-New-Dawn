package org.betterx.bclib.mixin.client;

import org.betterx.bclib.interfaces.SurvivesOnSpecialGround;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

@Mixin(ItemStack.class)
public abstract class ItemStackTooltipMixin {
    @Shadow
    public abstract Item getItem();

    @Inject(method = "addDetailsToTooltip", at = @At("TAIL"), remap = false)
    private void bclib$appendSurvivalTooltip(
            Item.TooltipContext context, TooltipDisplay display, Player player, TooltipFlag flag,
            Consumer<Component> tooltip, CallbackInfo callback
    ) {
        if (getItem() instanceof BlockItem item && item.getBlock() instanceof SurvivesOnSpecialGround block) {
            List<Component> lines = new ArrayList<>();
            SurvivesOnSpecialGround.appendHoverText(block, lines);
            lines.forEach(tooltip);
        }
    }
}
