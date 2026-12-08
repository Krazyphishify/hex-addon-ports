package miyucomics.hexical.feature.redstone_pin

import at.petrak.hexcasting.api.utils.putList
import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import miyucomics.hexical.misc.InitHook
import net.minecraft.core.HolderLookup
import net.neoforged.neoforge.common.NeoForge
import net.neoforged.neoforge.event.tick.LevelTickEvent
import net.minecraft.world.level.block.Blocks
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.Tag
import net.minecraft.nbt.ListTag
import net.minecraft.nbt.NbtOps
import net.minecraft.server.level.ServerLevel
import net.minecraft.core.BlockPos
import net.minecraft.world.level.saveddata.SavedData
import kotlin.jvm.optionals.getOrNull

object RedstonePinManager : InitHook() {
	fun pin(world: ServerLevel, position: BlockPos, power: Int, ticks: Int) = getPersistentState(world).pin(world, position, power, ticks)
	private fun getPersistentState(world: ServerLevel): DimensionalPins = world.dataStorage.computeIfAbsent(SavedData.Factory({ DimensionalPins() }, { nbt, _ -> DimensionalPins.createFromNbt(nbt) }), "pins")
	@JvmStatic fun hasMagicalPower(world: ServerLevel, position: BlockPos) = getPersistentState(world).isPinned(position)
	@JvmStatic fun getMagicalPower(world: ServerLevel, position: BlockPos) = getPersistentState(world).getPinnedStrength(position)

	override fun init() {
		// NeoForge 1.21.1 port: Fabric's END_WORLD_TICK is NeoForge's LevelTickEvent.Post (server levels only)
		NeoForge.EVENT_BUS.addListener { event: LevelTickEvent.Post -> (event.level as? ServerLevel)?.let { getPersistentState(it).tick(it) } }
	}
}

private class DimensionalPins(private val instances: HashMap<BlockPos, PinInstance> = HashMap()) : SavedData() {
	constructor() : this(HashMap())

	fun isPinned(position: BlockPos) = instances.containsKey(position)
	fun getPinnedStrength(position: BlockPos) = instances[position]!!.power

	fun pin(world: ServerLevel, position: BlockPos, power: Int, ticks: Int) {
		instances[position] = PinInstance(position, power, ticks)
		triggerBlockUpdate(world, position)
	}

	fun tick(world: ServerLevel) {
		instances.replaceAll { _, pin -> pin.copy(time = pin.time - 1) }
		val toRemove = instances.filter { (_, pin) -> pin.time <= 0 }.map { (position, _) -> position }
		toRemove.forEach(instances::remove)
		toRemove.forEach { triggerBlockUpdate(world, it) }
	}

	override fun save(nbt: CompoundTag, registries: HolderLookup.Provider): CompoundTag {
		val list = ListTag()
		instances.mapNotNull { (_, instance) -> PinInstance.CODEC.encodeStart(NbtOps.INSTANCE, instance).result().getOrNull() }.forEach(list::add)
		return CompoundTag().apply { putList("pins", list) }
	}

	companion object {
		fun createFromNbt(nbt: CompoundTag): DimensionalPins {
			val pins = nbt.getList("pins", Tag.TAG_COMPOUND.toInt())
				.mapNotNull { PinInstance.CODEC.parse(NbtOps.INSTANCE, it).result().getOrNull() }
				.associateBy { it.position }
			return DimensionalPins(HashMap(pins))
		}

		private fun triggerBlockUpdate(world: ServerLevel, pos: BlockPos) {
			world.getBlockState(pos).handleNeighborChanged(world, pos, Blocks.AIR, pos, false)
		}
	}
}

data class PinInstance(val position: BlockPos, val power: Int, val time: Int) {
	companion object {
		val CODEC: Codec<PinInstance> = RecordCodecBuilder.create { it.group(
			BlockPos.CODEC.fieldOf("position").forGetter(PinInstance::position),
			Codec.INT.fieldOf("power").forGetter(PinInstance::power),
			Codec.INT.fieldOf("time").forGetter(PinInstance::time)
		).apply(it, ::PinInstance) }
	}
}