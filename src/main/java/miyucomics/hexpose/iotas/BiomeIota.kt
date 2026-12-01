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
import net.minecraft.world.level.biome.Biome
import java.util.function.Supplier

class BiomeIota(val biome: ResourceKey<Biome>) : Iota(Supplier { TYPE }) {
	override fun isTruthy(env: CastingEnvironment?) = true
	override fun toleratesOther(that: Iota) = that is BiomeIota && this.biome == that.biome
	override fun display(): Component = biome.location().toString().wordify().withStyle(ChatFormatting.GREEN)
	override fun hashCode() = biome.hashCode()

	companion object {
		@JvmField
		val TYPE: IotaType<BiomeIota> = object : IotaType<BiomeIota>() {
			private val CODEC: MapCodec<BiomeIota> = ResourceKey.codec(Registries.BIOME).xmap(::BiomeIota, BiomeIota::biome).fieldOf("biome")
			private val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, BiomeIota> =
				ResourceKey.streamCodec(Registries.BIOME).map(::BiomeIota, BiomeIota::biome).mapStream { it }
			override fun codec() = CODEC
			override fun streamCodec() = STREAM_CODEC
			override fun color() = 0xff_db3f30.toInt()
		}
	}
}

inline val ResourceKey<Biome>.asActionResult get() = listOf(BiomeIota(this))

fun List<Iota>.getBiome(idx: Int, argc: Int = 0): ResourceKey<Biome> {
	val x = this.getOrElse(idx) { throw MishapNotEnoughArgs(idx + 1, this.size) }
	if (x is BiomeIota)
		return x.biome
	throw MishapInvalidIota.ofType(x, if (argc == 0) idx else argc - (idx + 1), "biome")
}
