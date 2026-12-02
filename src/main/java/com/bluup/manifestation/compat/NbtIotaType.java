package com.bluup.manifestation.compat;

import at.petrak.hexcasting.api.casting.iota.Iota;
import at.petrak.hexcasting.api.casting.iota.IotaType;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * NeoForge 1.21.1 port adapter: Hex Casting 0.12 iota types are codec based, while upstream's iota types read and
 * wrote NBT. This keeps upstream's NBT format and wraps it as {@code {type: ..., data: <upstream NBT>}}.
 * Nested iotas inside that NBT are encoded with {@link IotaNbt} (Hex 0.12's typed codec).
 */
public abstract class NbtIotaType<T extends Iota & NbtIota> extends IotaType<T> {
    public abstract @Nullable T deserialize(Tag tag, @Nullable ServerLevel world) throws IllegalArgumentException;

    public abstract Component display(Tag tag);

    private DataResult<T> read(CompoundTag tag) {
        try {
            T out = deserialize(tag, null);
            return out != null ? DataResult.success(out) : DataResult.error(() -> "null iota");
        } catch (RuntimeException e) {
            return DataResult.error(() -> "bad iota data: " + e.getMessage());
        }
    }

    private CompoundTag write(T iota) {
        return iota.serialize() instanceof CompoundTag c ? c : new CompoundTag();
    }

    private final MapCodec<T> codec = CompoundTag.CODEC.fieldOf("data").flatXmap(this::read, iota -> DataResult.success(write(iota)));

    private final StreamCodec<RegistryFriendlyByteBuf, T> streamCodec = StreamCodec.of(
        (buf, iota) -> Registries.with(buf.registryAccess(), () -> {
            ByteBufCodecs.TRUSTED_COMPOUND_TAG.encode(buf, write(iota));
            return null;
        }),
        buf -> Registries.with(buf.registryAccess(), () -> {
            var tag = ByteBufCodecs.TRUSTED_COMPOUND_TAG.decode(buf);
            return read(tag).getOrThrow();
        })
    );

    @Override
    public MapCodec<T> codec() {
        return codec;
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, T> streamCodec() {
        return streamCodec;
    }
}
