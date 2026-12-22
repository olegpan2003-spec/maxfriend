package dev.maxfriend;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public final class Net {
    public record Open(int entity, int points, int mask) implements CustomPayload {
        public static final Id<Open> ID = new Id<>(Identifier.of("maxfriend", "open"));
        public static final PacketCodec<RegistryByteBuf, Open> CODEC = PacketCodec.tuple(
                PacketCodecs.VAR_INT, Open::entity, PacketCodecs.VAR_INT, Open::points,
                PacketCodecs.VAR_INT, Open::mask, Open::new);
        @Override public Id<? extends CustomPayload> getId() { return ID; }
    }

    public record Learn(int entity, int skill) implements CustomPayload {
        public static final Id<Learn> ID = new Id<>(Identifier.of("maxfriend", "learn"));
        public static final PacketCodec<RegistryByteBuf, Learn> CODEC = PacketCodec.tuple(
                PacketCodecs.VAR_INT, Learn::entity, PacketCodecs.VAR_INT, Learn::skill, Learn::new);
        @Override public Id<? extends CustomPayload> getId() { return ID; }
    }
}
