package com.shulkermod;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.screen.NamedScreenHandlerFactory;
import net.minecraft.screen.ShulkerBoxScreenHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

public class ShulkerModScreenHandler extends ShulkerBoxScreenHandler {
    private final NamedScreenHandlerFactory previousFactory;
    private final boolean wasPlayerInventory;

    public ShulkerModScreenHandler(int syncId, PlayerInventory playerInventory, Inventory inventory,
                                    NamedScreenHandlerFactory previousFactory, boolean wasPlayerInventory) {
        super(syncId, playerInventory, inventory);
        this.previousFactory = previousFactory;
        this.wasPlayerInventory = wasPlayerInventory;
    }

    @Override
    public void onClosed(PlayerEntity player) {
        super.onClosed(player);
        if (player instanceof ServerPlayerEntity serverPlayer) {
            if (previousFactory != null) {
                serverPlayer.getEntityWorld().getServer().execute(() -> {
                    serverPlayer.openHandledScreen(previousFactory);
                });
            } else if (wasPlayerInventory) {
                // Tell the client to reopen inventory
                serverPlayer.getEntityWorld().getServer().execute(() -> {
                    ServerPlayNetworking.send(serverPlayer, new ReopenInventoryS2CPayload());
                });
            }
        }
    }
}
