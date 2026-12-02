package com.bluup.manifestation.compat;

import at.petrak.hexcasting.api.casting.eval.vm.CastingImage;
import at.petrak.hexcasting.api.casting.iota.GarbageIota;
import at.petrak.hexcasting.api.casting.iota.Iota;
import at.petrak.hexcasting.api.casting.iota.IotaType;
import at.petrak.hexcasting.api.casting.math.HexPattern;
import at.petrak.hexcasting.api.pigment.FrozenPigment;
import com.mojang.serialization.Codec;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * NeoForge 1.21.1 port helper: NBT (de)serialisation of Hex Casting objects through Hex 0.12's codecs,
 * replacing the 1.20 helpers ({@code IotaType.serialize/deserialize}, {@code CastingImage.serializeToNbt},
 * {@code FrozenPigment.serializeToNBT}, {@code HexPattern.serializeToNBT}).
 */
public final class IotaNbt {
    private IotaNbt() {
    }

    private static <T> Tag encode(Codec<T> codec, T value) {
        var ops = Registries.get().createSerializationContext(NbtOps.INSTANCE);
        return codec.encodeStart(ops, value).getOrThrow();
    }

    private static <T> @Nullable T decode(Codec<T> codec, @Nullable Tag tag) {
        if (tag == null) return null;
        var ops = Registries.get().createSerializationContext(NbtOps.INSTANCE);
        return codec.parse(ops, tag).result().orElse(null);
    }

    public static CompoundTag serialize(Iota iota) {
        return encode(IotaType.TYPED_CODEC, iota) instanceof CompoundTag c ? c : new CompoundTag();
    }

    /** Never returns null: undecodable data becomes garbage, as in 1.20. */
    public static Iota deserialize(@Nullable Tag tag) {
        Iota out = decode(IotaType.TYPED_CODEC, tag);
        return out != null ? out : new GarbageIota();
    }

    public static Iota deserialize(@Nullable Tag tag, @Nullable ServerLevel unused) {
        return deserialize(tag);
    }

    public static Component display(@Nullable Tag tag) {
        if (tag == null) return IotaType.brokenIota();
        Iota out = decode(IotaType.TYPED_CODEC, tag);
        return out != null ? out.display() : IotaType.brokenIota();
    }

    public static @Nullable IotaType<?> typeOf(@Nullable Tag tag) {
        Iota out = decode(IotaType.TYPED_CODEC, tag);
        return out != null ? out.getType() : null;
    }

    public static CompoundTag serializeImage(CastingImage image) {
        return (CompoundTag) encode(CastingImage.getCODEC(), image);
    }

    public static CastingImage deserializeImage(@Nullable Tag tag) {
        CastingImage out = decode(CastingImage.getCODEC(), tag);
        return out != null ? out : new CastingImage();
    }

    public static Tag serializePigment(FrozenPigment pigment) {
        return encode(FrozenPigment.CODEC, pigment);
    }

    public static FrozenPigment deserializePigment(@Nullable Tag tag) {
        FrozenPigment out = decode(FrozenPigment.CODEC, tag);
        return out != null ? out : FrozenPigment.DEFAULT.get();
    }

    public static Tag serializePattern(HexPattern pattern) {
        return encode(HexPattern.CODEC, pattern);
    }

    public static @Nullable HexPattern deserializePattern(@Nullable Tag tag) {
        return decode(HexPattern.CODEC, tag);
    }
}
