package com.shulkermod.mixin;

import com.shulkermod.OpenShulkerC2SPayload;
import com.shulkermod.ShulkerMod;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HandledScreen.class)
public class HandledScreenMixin {
    @Inject(method = "onMouseClick(Lnet/minecraft/screen/slot/Slot;IILnet/minecraft/screen/slot/SlotActionType;)V", at = @At("HEAD"), cancellable = true)
    private void shulkermod$onSlotRightClick(Slot slot, int slotId, int button, SlotActionType actionType, CallbackInfo ci) {
        if (button == 1 && actionType == SlotActionType.PICKUP && slot != null && slot.hasStack()) {
            ItemStack stack = slot.getStack();
            if (ShulkerMod.isShulkerBox(stack)) {
                boolean wasPlayerInventory = MinecraftClient.getInstance().currentScreen instanceof InventoryScreen;
                ClientPlayNetworking.send(new OpenShulkerC2SPayload(slot.id, wasPlayerInventory));
                ci.cancel();
            }
        }
    }
}
