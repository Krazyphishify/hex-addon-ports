package miyucomics.hexcellular

import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.iota.IotaType
import at.petrak.hexcasting.api.casting.iota.NullIota
import net.minecraft.core.HolderLookup
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.NbtOps
import net.minecraft.nbt.Tag
import net.minecraft.resources.RegistryOps
import net.minecraft.server.MinecraftServer
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.level.saveddata.SavedData

/**
 * Properties are saved per server in the overworld's data folder (data/hexcellular.dat), as upstream.
 * Each value is the iota encoded with Hex 0.12's TYPED_CODEC; upstream stored Hex 0.11's NBT form.
 */
class StateStorage : SavedData() {
	val properties: HashMap<String, Tag> = HashMap()

	override fun save(nbt: CompoundTag, registries: HolderLookup.Provider): CompoundTag {
		properties.forEach { (key, element) -> nbt.put(key, element) }
		return nbt
	}

	companion object {
		private fun load(nbt: CompoundTag, registries: HolderLookup.Provider): StateStorage {
			val state = StateStorage()
			nbt.allKeys.forEach { key -> nbt.get(key)?.let { state.properties[key] = it } }
			return state
		}

		private val FACTORY = Factory(::StateStorage, ::load, null)

		fun getServerState(server: MinecraftServer): StateStorage =
			server.overworld().dataStorage.computeIfAbsent(FACTORY, HexcellularMain.MOD_ID)

		fun listProperties(world: ServerLevel) = getServerState(world.server).properties.keys.toList()

		fun setProperty(world: ServerLevel, name: String, iota: Iota) {
			val state = getServerState(world.server)
			val ops = RegistryOps.create(NbtOps.INSTANCE, world.registryAccess())
			state.properties[name] = IotaType.TYPED_CODEC.encodeStart(ops, iota).getOrThrow()
			state.setDirty()
		}

		fun removeProperty(world: ServerLevel, name: String) {
			val state = getServerState(world.server)
			state.properties.remove(name)
			state.setDirty()
		}

		fun getProperty(world: ServerLevel, name: String): Iota {
			val state = getServerState(world.server)
			val tag = state.properties[name] ?: return NullIota()
			val ops = RegistryOps.create(NbtOps.INSTANCE, world.registryAccess())
			// a value that can't be read (e.g. an iota type from a removed mod) reads as null, like a missing one
			return IotaType.TYPED_CODEC.parse(ops, tag).result().orElseGet { NullIota() }
		}
	}
}
