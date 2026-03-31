package com.shulkermod;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.block.Block;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.NamedScreenHandlerFactory;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.screen.slot.Slot;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;

public class ShulkerMod implements ModInitializer {
    @Override
    public void onInitialize() {
        PayloadTypeRegistry.playC2S().register(OpenShulkerC2SPayload.ID, OpenShulkerC2SPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(ReopenInventoryS2CPayload.ID, ReopenInventoryS2CPayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(OpenShulkerC2SPayload.ID, (payload, context) -> {
            ServerPlayerEntity player = context.player();

            int slotId = payload.slotId();
            if (player.currentScreenHandler != null
                    && slotId >= 0
                    && slotId < player.currentScreenHandler.slots.size()) {
                ItemStack stack = player.currentScreenHandler.slots.get(slotId).getStack();
                if (isShulkerBox(stack)) {
                    // Find the previous screen's factory so we can reopen it on close
                    NamedScreenHandlerFactory previousFactory = findPreviousFactory(player);
                    boolean wasPlayerInventory = payload.wasPlayerInventory();
                    openShulkerBox(player, stack, previousFactory, wasPlayerInventory);
                }
            }
        });
    }

    public static boolean isShulkerBox(ItemStack stack) {
        return !stack.isEmpty() && Block.getBlockFromItem(stack.getItem()) instanceof ShulkerBoxBlock;
    }

    public static void openShulkerBox(ServerPlayerEntity player, ItemStack stack,
                                       NamedScreenHandlerFactory previousFactory, boolean wasPlayerInventory) {
        ShulkerBoxInventory inventory = new ShulkerBoxInventory(stack);
        player.openHandledScreen(new SimpleNamedScreenHandlerFactory(
                (syncId, playerInventory, p) -> new ShulkerModScreenHandler(
                        syncId, playerInventory, inventory, previousFactory, wasPlayerInventory),
                stack.getName()
        ));
        playOpenSound(player);
    }

    public static void openShulkerBoxFromHand(ServerPlayerEntity player, ItemStack stack) {
        ShulkerBoxInventory inventory = new ShulkerBoxInventory(stack);
        player.openHandledScreen(new SimpleNamedScreenHandlerFactory(
                (syncId, playerInventory, p) -> new ShulkerModScreenHandler(
                        syncId, playerInventory, inventory, null, false),
                stack.getName()
        ));
        playOpenSound(player);
    }

    private static void playOpenSound(ServerPlayerEntity player) {
        player.getEntityWorld().playSound(
                null,
                player.getBlockPos(),
                SoundEvents.BLOCK_SHULKER_BOX_OPEN,
                SoundCategory.BLOCKS,
                0.5f,
                1.0f
        );
    }

    private static NamedScreenHandlerFactory findPreviousFactory(ServerPlayerEntity player) {
        if (player.currentScreenHandler == player.playerScreenHandler) {
            return null;
        }
        for (Slot slot : player.currentScreenHandler.slots) {
            if (!(slot.inventory instanceof PlayerInventory)
                    && slot.inventory instanceof NamedScreenHandlerFactory factory) {
                return factory;
            }
        }
        return null;
    }
}
