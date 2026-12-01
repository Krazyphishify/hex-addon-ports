package miyucomics.hexpose.iotas

import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.iota.IotaType
import at.petrak.hexcasting.api.casting.mishaps.MishapInvalidIota
import at.petrak.hexcasting.api.casting.mishaps.MishapNotEnoughArgs
import com.mojang.serialization.MapCodec
import miyucomics.hexpose.utils.wordify
import net.minecraft.ChatFormatting
import net.minecraft.core.registries.Registries
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.chat.Component
import net.minecraft.network.codec.StreamCodec
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.level.Level
import java.util.function.Supplier

class DimensionIota(val dimension: ResourceLocation) : Iota(Supplier { TYPE }) {
	override fun isTruthy(env: CastingEnvironment?) = true
	override fun toleratesOther(that: Iota) = that is DimensionIota && this.dimension == that.dimension
	override fun display(): Component = dimension.toString().wordify().withStyle(ChatFormatting.LIGHT_PURPLE)
	override fun hashCode() = dimension.hashCode()

	companion object {
		@JvmField
		val TYPE: IotaType<DimensionIota> = object : IotaType<DimensionIota>() {
			private val CODEC: MapCodec<DimensionIota> = ResourceLocation.CODEC.xmap(::DimensionIota, DimensionIota::dimension).fieldOf("dimension")
			private val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, DimensionIota> =
				ResourceLocation.STREAM_CODEC.map(::DimensionIota, DimensionIota::dimension).mapStream { it }
			override fun codec() = CODEC
			override fun streamCodec() = STREAM_CODEC
			override fun color() = 0xff_db3f30.toInt()
		}
	}
}

inline val Level.asActionResult get() = listOf(DimensionIota(this.dimension().location()))

fun List<Iota>.getWorld(idx: Int, env: CastingEnvironment, argc: Int = 0): ServerLevel {
	val x = this.getOrElse(idx) { throw MishapNotEnoughArgs(idx + 1, this.size) }
	if (x is DimensionIota)
		return env.world.server.getLevel(ResourceKey.create(Registries.DIMENSION, x.dimension))!!
	throw MishapInvalidIota.ofType(x, if (argc == 0) idx else argc - (idx + 1), "dimension")
}
