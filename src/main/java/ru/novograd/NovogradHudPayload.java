package ru.novograd;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record NovogradHudPayload(
        long balance,
        long debt,
        int day,
        int minute
) implements CustomPayload {

    public static final Id<NovogradHudPayload> ID =
            new Id<>(
                    Identifier.of("novograd", "hud")
            );

    public static final PacketCodec<
            RegistryByteBuf,
            NovogradHudPayload
            > CODEC = PacketCodec.tuple(
                    PacketCodecs.VAR_LONG,
                    NovogradHudPayload::balance,
                    PacketCodecs.VAR_LONG,
                    NovogradHudPayload::debt,
                    PacketCodecs.VAR_INT,
                    NovogradHudPayload::day,
                    PacketCodecs.VAR_INT,
                    NovogradHudPayload::minute,
                    NovogradHudPayload::new
            );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}