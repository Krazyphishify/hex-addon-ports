package dev.kineticcat.hexportation.api

import dev.kineticcat.hexportation.api.casting.iota.StorageViewIota.GenericStorageView
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.LiquidBlock
import net.minecraft.world.level.block.state.properties.BlockStateProperties
import net.minecraft.world.level.material.Fluids
import net.minecraft.world.phys.AABB
import net.neoforged.neoforge.energy.IEnergyStorage
import net.neoforged.neoforge.fluids.FluidStack
import net.neoforged.neoforge.fluids.FluidUtil
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction
import net.neoforged.neoforge.items.IItemHandler
import net.neoforged.neoforge.items.ItemHandlerHelper

// Upstream used the Fabric Transfer API (Storage<ItemVariant>/Storage<FluidVariant> with transactions) and
// Tech Reborn's energy API. This uses NeoForge's IItemHandler/IFluidHandler/IEnergyStorage with
// simulate-then-execute. Fluid amounts are millibuckets instead of droplets.

/** Moves up to [amount] items from [source] to [sink], from as many slots as needed. Returns how many moved. */
fun moveItems(source: IItemHandler, sink: IItemHandler, amount: Long, onlySlot: Int? = null): Long {
    var remaining = amount
    val slots = if (onlySlot != null) listOf(onlySlot) else (0 until source.slots).toList()
    for (slot in slots) {
        if (remaining <= 0) break
        if (slot !in 0 until source.slots) continue
        val simulated = source.extractItem(slot, remaining.coerceAtMost(Int.MAX_VALUE.toLong()).toInt(), true)
        if (simulated.isEmpty) continue
        val accepted = simulated.count - ItemHandlerHelper.insertItemStacked(sink, simulated, true).count
        if (accepted <= 0) continue
        val taken = source.extractItem(slot, accepted, false)
        val leftover = ItemHandlerHelper.insertItemStacked(sink, taken, false)
        if (!leftover.isEmpty) source.insertItem(slot, leftover, false) // put back what didn't fit after all
        remaining -= taken.count - leftover.count
    }
    return amount - remaining
}

/** Moves up to [amount] mB of fluid (the first fluid the source gives, or [fluid] if set). */
fun moveFluid(source: net.neoforged.neoforge.fluids.capability.IFluidHandler, sink: net.neoforged.neoforge.fluids.capability.IFluidHandler, amount: Long, fluid: FluidStack? = null): Long {
    val max = amount.coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
    if (max <= 0) return 0
    val moved = if (fluid == null) FluidUtil.tryFluidTransfer(sink, source, max, true)
                else FluidUtil.tryFluidTransfer(sink, source, fluid.copyWithAmount(max), true)
    return moved.amount.toLong()
}

fun moveEnergy(source: IEnergyStorage, sink: IEnergyStorage, amount: Long): Long {
    val max = amount.coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
    val accepted = sink.receiveEnergy(source.extractEnergy(max, true), true)
    val taken = source.extractEnergy(accepted, false)
    sink.receiveEnergy(taken, false)
    return taken.toLong()
}

class Storage(val conduit: Conduit, val sLevel: ServerLevel) {
    enum class Modes {
        ITEM, FLUID, ENERGY
    }

    val mode = getModeOrNull()

    fun cost(count: Long) = when (mode) {
        Modes.ITEM -> ITEM_COST(count)
        Modes.FLUID -> FLUID_COST(count)
        Modes.ENERGY -> ENERGY_COST(count)
        else -> null
    }

    fun getModeOrNull(): Modes? {
        return when {
            conduit.getItemStoragesOrNull(sLevel).let { (source, sink) -> source != null && sink != null } -> Modes.ITEM
            conduit.getFluidStoragesOrNull(sLevel).let { (source, sink) -> source != null && sink != null } -> Modes.FLUID
            conduit.getEnergyStoragesOrNull(sLevel).let { (source, sink) -> source != null && sink != null } -> Modes.ENERGY
            else -> null
        }
    }

    fun move(amt: Long) {
        when (mode) {
            Modes.ITEM -> conduit.getItemStoragesOrNull(sLevel).let { (source, sink) -> moveItems(source!!, sink!!, amt) }
            Modes.FLUID -> conduit.getFluidStoragesOrNull(sLevel).let { (source, sink) -> moveFluid(source!!, sink!!, amt) }
            Modes.ENERGY -> conduit.getEnergyStoragesOrNull(sLevel).let { (source, sink) -> moveEnergy(source!!, sink!!, amt) }
            null -> {}
        }
    }

    /** One view per slot / tank, or the energy buffer (upstream: the storage's StorageViews). */
    fun views(sink: Boolean = false): List<GenericStorageView> {
        fun <T> pick(p: Pair<T?, T?>) = if (sink) p.second else p.first
        return when (mode) {
            Modes.ITEM -> pick(conduit.getItemStoragesOrNull(sLevel))?.let { h ->
                (0 until h.slots).map { GenericStorageView.ofItem(h.getStackInSlot(it), h.getSlotLimit(it)) }
            } ?: listOf()
            Modes.FLUID -> pick(conduit.getFluidStoragesOrNull(sLevel))?.let { h ->
                (0 until h.tanks).map { GenericStorageView.ofFluid(h.getFluidInTank(it), h.getTankCapacity(it)) }
            } ?: listOf()
            Modes.ENERGY -> pick(conduit.getEnergyStoragesOrNull(sLevel))?.let { listOf(GenericStorageView.ofEnergy(it)) } ?: listOf()
            null -> listOf()
        }
    }
}

/** Slurp: no storage at the source, so take from the world there (an item entity, or a fluid source block). */
class OpenFrontedStorage(val conduit: Conduit, val sLevel: ServerLevel) {
    enum class Modes {
        ITEM, FLUID
    }

    val mode = getModeOrNull()

    fun cost() = when (mode) {
        // as upstream: priced by the first non-empty slot of the sink
        Modes.ITEM -> conduit.getItemStoragesOrNull(sLevel).second?.let { sink ->
            (0 until sink.slots).map { sink.getStackInSlot(it) }.firstOrNull { !it.isEmpty }?.let { ITEM_COST(it.count.toLong()) }
        }
        Modes.FLUID -> FLUID_COST(BUCKET_MB)
        else -> null
    }

    fun getModeOrNull(): Modes? {
        return when {
            conduit.getItemStoragesOrNull(sLevel).let { (source, sink) -> source == null && sink != null } -> Modes.ITEM
            conduit.getFluidStoragesOrNull(sLevel).let { (source, sink) -> source == null && sink != null } -> Modes.FLUID
            else -> null
        }
    }

    fun move() {
        when (mode) {
            Modes.ITEM -> {
                val sink = conduit.getItemStoragesOrNull(sLevel).second ?: return
                val item = sLevel.getEntities(null, AABB(conduit.source)) { it is ItemEntity }
                    .map { it as ItemEntity }
                    .sortedBy { it.age }
                    .getOrNull(0)
                    ?: return
                val leftover = ItemHandlerHelper.insertItemStacked(sink, item.item.copy(), false)
                item.item.count = leftover.count
            }
            Modes.FLUID -> {
                val sink = conduit.getFluidStoragesOrNull(sLevel).second ?: return
                val state = sLevel.getBlockState(conduit.source)
                val fstate = state.fluidState
                val waterlogged = state.hasProperty(BlockStateProperties.WATERLOGGED)
                if (fstate.isEmpty || !fstate.isSource) return
                val bucket = FluidStack(fstate.type, BUCKET_MB.toInt())
                // upstream aborted its transaction here but then still removed the fluid; this stops instead
                if (sink.fill(bucket, FluidAction.SIMULATE) < BUCKET_MB) return
                sink.fill(bucket, FluidAction.EXECUTE)
                if (waterlogged) {
                    sLevel.setBlockAndUpdate(conduit.source, state.setValue(BlockStateProperties.WATERLOGGED, false))
                } else {
                    val newState = fstate.createLegacyBlock().setValue(LiquidBlock.LEVEL, 14)
                    sLevel.setBlockAndUpdate(conduit.source, newState)
                }
            }
            null -> {}
        }
    }
}

/** Spit: no storage at the sink, so put into the world there (drop the items, or place a bucket of fluid). */
class OpenEndedStorage(val conduit: Conduit, val sLevel: ServerLevel) {
    enum class Modes {
        ITEM, FLUID
    }

    val mode = getModeOrNull()

    fun cost() = when (mode) {
        Modes.ITEM -> conduit.getItemStoragesOrNull(sLevel).first?.let { source ->
            (0 until source.slots).map { source.getStackInSlot(it) }.firstOrNull { !it.isEmpty }?.let { ITEM_COST(it.count.toLong()) }
        }
        Modes.FLUID -> FLUID_COST(BUCKET_MB)
        else -> null
    }

    fun getModeOrNull(): Modes? {
        return when {
            conduit.getItemStoragesOrNull(sLevel).let { (source, sink) -> source != null && sink == null } -> Modes.ITEM
            conduit.getFluidStoragesOrNull(sLevel).let { (source, sink) -> source != null && sink == null } -> Modes.FLUID
            else -> null
        }
    }

    fun move() {
        when (mode) {
            Modes.ITEM -> {
                val source = conduit.getItemStoragesOrNull(sLevel).first ?: return
                val slot = (0 until source.slots).firstOrNull { !source.getStackInSlot(it).isEmpty } ?: return
                val taken = source.extractItem(slot, source.getStackInSlot(slot).count, false)
                if (!taken.isEmpty)
                    Block.popResourceFromFace(sLevel, conduit.sink, conduit.sinkDir.opposite, taken)
            }
            Modes.FLUID -> {
                val source = conduit.getFluidStoragesOrNull(sLevel).first ?: return
                val tank = (0 until source.tanks).firstOrNull { !source.getFluidInTank(it).isEmpty } ?: return
                val fluid = source.getFluidInTank(tank).copyWithAmount(BUCKET_MB.toInt())
                if (source.drain(fluid, FluidAction.SIMULATE).amount.toLong() != BUCKET_MB) return
                val state = sLevel.getBlockState(conduit.sink)
                val newState = when {
                    state.hasProperty(BlockStateProperties.WATERLOGGED) && fluid.fluid == Fluids.WATER ->
                        state.setValue(BlockStateProperties.WATERLOGGED, true)
                    state.isAir -> fluid.fluid.defaultFluidState().createLegacyBlock()
                    else -> return // upstream aborted here but still committed; this changes nothing
                }
                source.drain(fluid, FluidAction.EXECUTE)
                sLevel.setBlockAndUpdate(conduit.sink, newState)
            }
            null -> {}
        }
    }
}
