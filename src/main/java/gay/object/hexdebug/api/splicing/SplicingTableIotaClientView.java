package gay.object.hexdebug.api.splicing;

import at.petrak.hexcasting.api.casting.eval.CastingEnvironment;
import at.petrak.hexcasting.api.casting.iota.Iota;
import at.petrak.hexcasting.api.casting.iota.IotaType;
import gay.object.hexdebug.utils.ExtensionsKt;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.RegistryOps;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * A client-side representation of an iota in the Splicing Table's main list.
 * <br>
 * NOTE: Consumers should not construct this class themselves, as its fields may change at any time.
 * All constructors are annotated with {@link ApiStatus.Internal} to indicate this.
 * <br>
 * NeoForge 1.21.1 port: Hex Casting 0.12 sends real iotas to the client, so this now carries the decoded
 * {@code iota}. {@code tag} is the iota encoded with {@link IotaType#TYPED_CODEC} (a compound with a
 * {@code type} field plus the iota type's own fields, e.g. {@code list} or {@code value}); renderer NBT
 * paths are resolved against it.
 * @param iota The iota.
 * @param tag The iota encoded with {@link IotaType#TYPED_CODEC}.
 * @param display The formatted iota for use in tooltips. For patterns (including those nested in
 *                lists), this is the pattern's name as calculated on the server.
 * @param hexpatternSource The iota converted to a plain string in {@code .hexpattern} format.
 * @param index The index of this iota in the list.
 * @param depth The number of unclosed Introspection patterns preceding this iota.
 */
public record SplicingTableIotaClientView(
    @NotNull Iota iota,
    @NotNull CompoundTag tag,
    @NotNull Component display,
    @NotNull String hexpatternSource,
    int index,
    int depth,
    boolean isSubIota
) {
    @ApiStatus.Internal
    public SplicingTableIotaClientView {}

    @ApiStatus.Internal
    public SplicingTableIotaClientView(
        @NotNull Iota iota,
        @NotNull HolderLookup.Provider registries,
        @NotNull Component display,
        @NotNull String hexpatternSource,
        int index,
        int depth
    ) {
        this(iota, encode(iota, registries), display, hexpatternSource, index, depth, false);
    }

    @ApiStatus.Internal
    public SplicingTableIotaClientView(
        @NotNull Iota iota,
        @NotNull CastingEnvironment env,
        int index,
        int depth
    ) {
        this(
            iota,
            env.getWorld().registryAccess(),
            ExtensionsKt.displayWithPatternName(iota, env),
            ExtensionsKt.toHexpatternSource(iota, env),
            index,
            depth
        );
    }

    /** The iota's data, i.e. {@link #tag}. Kept for compatibility with the 1.20 API. */
    @Nullable
    public Tag getData() {
        return tag;
    }

    @ApiStatus.Internal
    @NotNull
    public static CompoundTag encode(@NotNull Iota iota, @NotNull HolderLookup.Provider registries) {
        var ops = RegistryOps.create(NbtOps.INSTANCE, registries);
        return IotaType.TYPED_CODEC.encodeStart(ops, iota).result()
            .filter(CompoundTag.class::isInstance)
            .map(CompoundTag.class::cast)
            .orElseGet(CompoundTag::new);
    }

    @ApiStatus.Internal
    @Nullable
    public static Iota decode(@NotNull Tag tag, @NotNull HolderLookup.Provider registries) {
        var ops = RegistryOps.create(NbtOps.INSTANCE, registries);
        return IotaType.TYPED_CODEC.parse(ops, tag).result().orElse(null);
    }

    @ApiStatus.Internal
    @NotNull
    public static SplicingTableIotaClientView subIota(@NotNull Iota iota, @NotNull HolderLookup.Provider registries) {
        return new SplicingTableIotaClientView(
            iota,
            encode(iota, registries),
            iota.display(),
            "",
            0,
            0,
            true
        );
    }
}
