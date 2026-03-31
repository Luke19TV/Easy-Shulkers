package com.shulkermod;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record ReopenInventoryS2CPayload() implements CustomPayload {
    public static final Id<ReopenInventoryS2CPayload> ID =
            new Id<>(Identifier.of("shulkermod", "reopen_inventory"));

    public static final PacketCodec<RegistryByteBuf, ReopenInventoryS2CPayload> CODEC =
            PacketCodec.unit(new ReopenInventoryS2CPayload());

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
