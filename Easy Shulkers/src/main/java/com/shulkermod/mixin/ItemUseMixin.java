package com.shulkermod.mixin;

import com.shulkermod.ShulkerMod;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Item.class)
public class ItemUseMixin {
    @Inject(method = "use", at = @At("HEAD"), cancellable = true)
    private void shulkermod$onUse(World world, PlayerEntity user, Hand hand, CallbackInfoReturnable<ActionResult> cir) {
        ItemStack stack = user.getStackInHand(hand);
        if (ShulkerMod.isShulkerBox(stack)) {
            if (!world.isClient() && user instanceof ServerPlayerEntity serverPlayer) {
                ShulkerMod.openShulkerBoxFromHand(serverPlayer, stack);
            }
            cir.setReturnValue(ActionResult.CONSUME);
        }
    }
}
