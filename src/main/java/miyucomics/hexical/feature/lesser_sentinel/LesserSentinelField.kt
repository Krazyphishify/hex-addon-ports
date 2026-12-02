package miyucomics.hexical.feature.lesser_sentinel

import at.petrak.hexcasting.api.utils.asCompound
import at.petrak.hexcasting.api.utils.putList
import miyucomics.hexical.feature.player_state.getHexicalPlayerState
import miyucomics.hexical.feature.player_state.types.PlayerField
import miyucomics.hexical.neoforge.fabric.PacketByteBufs
import miyucomics.hexical.neoforge.fabric.ServerPlayNetworking
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.DoubleTag
import net.minecraft.nbt.Tag
import net.minecraft.nbt.ListTag
import net.minecraft.resources.ResourceKey
import net.minecraft.core.registries.Registries
import net.minecraft.server.level.ServerPlayer
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.phys.Vec3
import net.minecraft.world.level.Level

class LesserSentinelField : PlayerField {
	var instances: HashMap<ResourceKey<Level>, DimensionalLesserSentinelInstance> = hashMapOf()

	override fun readNbt(compound: CompoundTag) {
		instances.clear()
		if (!compound.contains("lesser_sentinels"))
			return
		compound.getList("lesser_sentinels", Tag.TAG_COMPOUND.toInt()).forEach {
			val instance = DimensionalLesserSentinelInstance.createFromNbt(it.asCompound)
			instances[instance.dimension] = instance
		}
	}

	override fun writeNbt(compound: CompoundTag) {
		compound.putList("lesser_sentinels", ListTag().also {
			instances.values.forEach { instance -> it.add(instance.toNbt()) }
		})
	}

	fun getCurrentInstance(player: ServerPlayer) = instances.getOrPut(player.serverLevel().dimension()) { DimensionalLesserSentinelInstance(mutableListOf(), player.serverLevel().dimension()) }
}

data class DimensionalLesserSentinelInstance(var lesserSentinels: MutableList<Vec3>, val dimension: ResourceKey<Level>) {
	fun toNbt(): CompoundTag {
		val compound = CompoundTag()

		val location = ListTag()
		lesserSentinels.forEach { pos ->
			location.add(DoubleTag.valueOf(pos.x))
			location.add(DoubleTag.valueOf(pos.y))
			location.add(DoubleTag.valueOf(pos.z))
		}

		compound.putString("dimension", dimension.location().toString())
		compound.putList("positional", location)
		return compound
	}

	companion object {
		fun createFromNbt(compound: CompoundTag): DimensionalLesserSentinelInstance {
			val raw = compound.getList("positional", Tag.TAG_DOUBLE.toInt())
			val lesserSentinels = mutableListOf<Vec3>()
			var i = 0
			while (i + 2 < raw.size) {
				lesserSentinels.add(Vec3(raw.getDouble(i), raw.getDouble(i + 1), raw.getDouble(i + 2)))
				i += 3
			}
			return DimensionalLesserSentinelInstance(lesserSentinels, ResourceKey.create(Registries.DIMENSION, ResourceLocation.parse(compound.getString("dimension"))))
		}
	}
}

var ServerPlayer.currentLesserSentinels: MutableList<Vec3>
	get() = this.getHexicalPlayerState().get(LesserSentinelField::class).getCurrentInstance(this).lesserSentinels
	set(sentinels) { this.getHexicalPlayerState().get(LesserSentinelField::class).getCurrentInstance(this).lesserSentinels = sentinels }
fun ServerPlayer.syncLesserSentinels() {
	val buf = PacketByteBufs.create()
	val instance = this.currentLesserSentinels
	buf.writeInt(instance.size)
	instance.forEach { pos ->
		buf.writeDouble(pos.x)
		buf.writeDouble(pos.y)
		buf.writeDouble(pos.z)
	}
	ServerPlayNetworking.send(this, ServerLesserSentinelPusher.LESSER_SENTINEL_CHANNEL, buf)
}