package com.shulkermod;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record OpenShulkerC2SPayload(int slotId, boolean wasPlayerInventory) implements CustomPayload {
    public static final Id<OpenShulkerC2SPayload> ID =
            new Id<>(Identifier.of("shulkermod", "open_shulker"));

    public static final PacketCodec<RegistryByteBuf, OpenShulkerC2SPayload> CODEC =
            PacketCodec.tuple(
                    PacketCodecs.VAR_INT, OpenShulkerC2SPayload::slotId,
                    PacketCodecs.BOOLEAN, OpenShulkerC2SPayload::wasPlayerInventory,
                    OpenShulkerC2SPayload::new
            );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
