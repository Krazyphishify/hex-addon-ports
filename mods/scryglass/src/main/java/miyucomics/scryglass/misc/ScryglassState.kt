package miyucomics.scryglass.misc

import miyucomics.scryglass.network.FullSyncPayload
import miyucomics.scryglass.network.UpdatePayload
import miyucomics.scryglass.visions.AbstractVision
import miyucomics.scryglass.visions.Visions
import net.minecraft.core.HolderLookup
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.ListTag
import net.minecraft.server.level.ServerPlayer
import net.neoforged.neoforge.network.PacketDistributor

class ScryglassState(val frame: MutableMap<Int, AbstractVision>) {
	private val additions: MutableMap<Int, AbstractVision> = mutableMapOf()
	private val removals: MutableList<Int> = mutableListOf()

	constructor() : this(mutableMapOf())

	fun setVision(index: Int, vision: AbstractVision) {
		frame[index] = vision
		additions[index] = vision
		removals.remove(index)
	}

	fun removeVision(index: Int) {
		frame.remove(index)
		additions.remove(index)
		removals.add(index)
	}

	fun prime(player: ServerPlayer) {
		PacketDistributor.sendToPlayer(player, FullSyncPayload(frame.toMap()))
	}

	fun push(player: ServerPlayer) {
		if (additions.isEmpty() && removals.isEmpty())
			return
		PacketDistributor.sendToPlayer(player, UpdatePayload(removals.toList(), additions.toMap()))
		additions.clear()
		removals.clear()
	}

	fun serialize(registries: HolderLookup.Provider): ListTag {
		val list = ListTag()
		for ((index, vision) in frame) {
			list.add(CompoundTag().apply {
				putInt("index", index)
				putString("type", vision.type.identifier.toString())
				vision.writeToCompound(this, registries)
			})
		}
		return list
	}

	companion object {
		@JvmStatic
		fun deserialize(list: ListTag, registries: HolderLookup.Provider): ScryglassState {
			val frame = mutableMapOf<Int, AbstractVision>()
			for (tag in list) {
				val compound = tag as CompoundTag
				val vision = AbstractVision.createFromNbt(compound, registries) ?: continue
				frame[compound.getInt("index")] = vision
			}
			return ScryglassState(frame)
		}
	}
}
