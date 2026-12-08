package dev.kineticcat.hexportation.api.casting.iota;

import at.petrak.hexcasting.api.casting.eval.CastingEnvironment;
import at.petrak.hexcasting.api.casting.iota.Iota;
import at.petrak.hexcasting.api.casting.iota.IotaType;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import kotlin.Pair;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class ConduitIota extends Iota {
    /**
     * Two block faces. Upstream found Fabric Transfer API storages on them (ItemStorage/FluidStorage.SIDED and
     * Tech Reborn's EnergyStorage.SIDED); NeoForge uses the block capabilities for item handlers, fluid
     * handlers and energy storage. Each side may be null when there is no storage there.
     */
    public record Conduit(BlockPos source, Direction sourceDir, BlockPos sink, Direction sinkDir) {
        public static final MapCodec<Conduit> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
                BlockPos.CODEC.fieldOf("source").forGetter(Conduit::source),
                Direction.CODEC.fieldOf("source_dir").forGetter(Conduit::sourceDir),
                BlockPos.CODEC.fieldOf("sink").forGetter(Conduit::sink),
                Direction.CODEC.fieldOf("sink_dir").forGetter(Conduit::sinkDir)
        ).apply(inst, Conduit::new));
        public static final StreamCodec<RegistryFriendlyByteBuf, Conduit> STREAM_CODEC = StreamCodec.composite(
                BlockPos.STREAM_CODEC, Conduit::source,
                Direction.STREAM_CODEC, Conduit::sourceDir,
                BlockPos.STREAM_CODEC, Conduit::sink,
                Direction.STREAM_CODEC, Conduit::sinkDir,
                Conduit::new
        );

        public ConduitIota asIota() { return new ConduitIota(this); }

        public Pair<@Nullable IItemHandler, @Nullable IItemHandler> getItemStoragesOrNull(ServerLevel sLevel) {
            return new Pair<>(sLevel.getCapability(Capabilities.ItemHandler.BLOCK, source, sourceDir),
                    sLevel.getCapability(Capabilities.ItemHandler.BLOCK, sink, sinkDir));
        }

        public Pair<@Nullable IFluidHandler, @Nullable IFluidHandler> getFluidStoragesOrNull(ServerLevel sLevel) {
            return new Pair<>(sLevel.getCapability(Capabilities.FluidHandler.BLOCK, source, sourceDir),
                    sLevel.getCapability(Capabilities.FluidHandler.BLOCK, sink, sinkDir));
        }

        // upstream returned null (not a pair) when either side was missing, which the callers then
        // destructured; this returns a pair with null sides like the other two
        public Pair<@Nullable IEnergyStorage, @Nullable IEnergyStorage> getEnergyStoragesOrNull(ServerLevel sLevel) {
            return new Pair<>(sLevel.getCapability(Capabilities.EnergyStorage.BLOCK, source, sourceDir),
                    sLevel.getCapability(Capabilities.EnergyStorage.BLOCK, sink, sinkDir));
        }
    }

    private final Conduit conduit;

    public ConduitIota(BlockPos source, Direction sourceDir, BlockPos sink, Direction sinkDir) {
        this(new Conduit(source, sourceDir, sink, sinkDir));
    }

    public ConduitIota(Conduit conduit) {
        super(() -> TYPE);
        this.conduit = conduit;
    }

    public Conduit getConduit() { return conduit; }

    @Override
    public boolean isTruthy(@Nullable CastingEnvironment env) { return true; }

    @Override
    protected boolean toleratesOther(Iota that) {
        return typesMatch(this, that) && that instanceof ConduitIota iota && conduit.equals(iota.conduit);
    }

    @Override
    public int hashCode() { return conduit.hashCode(); }

    @Override
    public @NotNull Component display() { return display(conduit); }

    public static Component display(Conduit conduit) {
        return Component.literal("(%d, %d, %d) [%s] -> (%d, %d, %d) [%s]".formatted(
                conduit.source.getX(), conduit.source.getY(), conduit.source.getZ(), conduit.sourceDir,
                conduit.sink.getX(), conduit.sink.getY(), conduit.sink.getZ(), conduit.sinkDir
        )).withStyle(ChatFormatting.GOLD);
    }

    public List<Iota> asActionResult() { return List.of(this); }

    public static final IotaType<ConduitIota> TYPE = new IotaType<>() {
        private final MapCodec<ConduitIota> codec = Conduit.CODEC.xmap(ConduitIota::new, ConduitIota::getConduit);
        private final StreamCodec<RegistryFriendlyByteBuf, ConduitIota> streamCodec = Conduit.STREAM_CODEC.map(ConduitIota::new, ConduitIota::getConduit);
        @Override public MapCodec<ConduitIota> codec() { return codec; }
        @Override public StreamCodec<RegistryFriendlyByteBuf, ConduitIota> streamCodec() { return streamCodec; }
        @Override public int color() { return 16755200; }
    };
}
