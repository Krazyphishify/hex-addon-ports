package dev.kineticcat.hexportation.api.casting.iota;

import at.petrak.hexcasting.api.casting.eval.CastingEnvironment;
import at.petrak.hexcasting.api.casting.iota.Iota;
import at.petrak.hexcasting.api.casting.iota.IotaType;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.kineticcat.hexportation.api.Storage;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

/** A snapshot of one slot/tank/energy buffer of a conduit's storage. */
public class StorageViewIota extends Iota {
    public record GenericStorageView(Storage.Modes mode, Long amount, Long capacity, String InternalName, Component DisplayName) {
        private static final Codec<Storage.Modes> MODE_CODEC = Codec.STRING.xmap(Storage.Modes::valueOf, Storage.Modes::name);
        public static final MapCodec<GenericStorageView> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
                MODE_CODEC.fieldOf("mode").forGetter(GenericStorageView::mode),
                Codec.LONG.fieldOf("amount").forGetter(GenericStorageView::amount),
                Codec.LONG.fieldOf("capacity").forGetter(GenericStorageView::capacity),
                Codec.STRING.fieldOf("name").forGetter(GenericStorageView::InternalName),
                ComponentSerialization.CODEC.fieldOf("display").forGetter(GenericStorageView::DisplayName)
        ).apply(inst, GenericStorageView::new));
        public static final StreamCodec<RegistryFriendlyByteBuf, GenericStorageView> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8.map(Storage.Modes::valueOf, Storage.Modes::name), GenericStorageView::mode,
                ByteBufCodecs.VAR_LONG, GenericStorageView::amount,
                ByteBufCodecs.VAR_LONG, GenericStorageView::capacity,
                ByteBufCodecs.STRING_UTF8, GenericStorageView::InternalName,
                ComponentSerialization.STREAM_CODEC, GenericStorageView::DisplayName,
                GenericStorageView::new
        );

        /** An item slot; capacity is the slot limit for that item (Fabric's StorageView capacity). */
        public static GenericStorageView ofItem(ItemStack stack, int slotLimit) {
            return new GenericStorageView(Storage.Modes.ITEM, (long) stack.getCount(), (long) Math.min(slotLimit, stack.isEmpty() ? slotLimit : stack.getMaxStackSize()),
                    BuiltInRegistries.ITEM.getKey(stack.getItem()).toString(), stack.getHoverName());
        }

        /** A fluid tank, in millibuckets (upstream: Fabric droplets, 81000 per bucket). */
        public static GenericStorageView ofFluid(FluidStack fluid, int capacity) {
            return new GenericStorageView(Storage.Modes.FLUID, (long) fluid.getAmount(), (long) capacity,
                    BuiltInRegistries.FLUID.getKey(fluid.getFluid()).toString(), fluid.getHoverName());
        }

        public static GenericStorageView ofEnergy(IEnergyStorage energy) {
            return new GenericStorageView(Storage.Modes.ENERGY, (long) energy.getEnergyStored(), (long) energy.getMaxEnergyStored(),
                    "energy", Component.translatable("hexportation.energyname"));
        }
    }

    private final GenericStorageView view;

    public StorageViewIota(GenericStorageView view) {
        super(() -> TYPE);
        this.view = view;
    }

    public GenericStorageView getView() { return view; }

    @Override
    public boolean isTruthy(@Nullable CastingEnvironment env) { return view.mode != null; }

    @Override
    protected boolean toleratesOther(Iota that) {
        return typesMatch(this, that) && that instanceof StorageViewIota thon && Objects.equals(view.InternalName, thon.view.InternalName);
    }

    @Override
    public int hashCode() { return Objects.hashCode(view.InternalName); }

    @Override
    public @NotNull Component display() {
        var out = view.DisplayName.copy();
        out.append(" ").append(view.amount.toString()).append("/").append(view.capacity.toString());
        switch (view.mode) {
            case ITEM -> {}
            case FLUID -> out.append(" mB");
            case ENERGY -> out.append("E");
        }
        return out.withStyle(ChatFormatting.LIGHT_PURPLE);
    }

    public static final IotaType<StorageViewIota> TYPE = new IotaType<>() {
        private final MapCodec<StorageViewIota> codec = GenericStorageView.CODEC.xmap(StorageViewIota::new, StorageViewIota::getView);
        private final StreamCodec<RegistryFriendlyByteBuf, StorageViewIota> streamCodec = GenericStorageView.STREAM_CODEC.map(StorageViewIota::new, StorageViewIota::getView);
        @Override public MapCodec<StorageViewIota> codec() { return codec; }
        @Override public StreamCodec<RegistryFriendlyByteBuf, StorageViewIota> streamCodec() { return streamCodec; }
        @Override public int color() { return 0; }
    };
}
