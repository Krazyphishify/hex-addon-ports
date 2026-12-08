package miyucomics.efhexs.iotas

import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.iota.IotaType
import at.petrak.hexcasting.api.casting.mishaps.MishapInvalidIota
import at.petrak.hexcasting.api.casting.mishaps.MishapNotEnoughArgs
import com.mojang.serialization.MapCodec
import miyucomics.efhexs.c2s.SoundC2S
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.chat.Component
import net.minecraft.network.codec.StreamCodec
import java.util.function.Supplier

class SoundIota(val sound: SoundC2S) : Iota(Supplier { TYPE }) {
	override fun isTruthy(env: CastingEnvironment?) = true
	override fun toleratesOther(that: Iota) = (typesMatch(this, that) && that is SoundIota) && this.sound == that.sound
	override fun display(): Component = sound.subtitle
	override fun hashCode() = sound.hashCode()

	companion object {
		@JvmField
		val TYPE: IotaType<SoundIota> = object : IotaType<SoundIota>() {
			private val CODEC: MapCodec<SoundIota> = SoundC2S.CODEC.fieldOf("sound").xmap(::SoundIota, SoundIota::sound)
			private val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, SoundIota> = SoundC2S.STREAM_CODEC.map(::SoundIota, SoundIota::sound)
			override fun codec() = CODEC
			override fun streamCodec() = STREAM_CODEC
			override fun color() = -1
		}
	}
}

fun List<Iota>.getSound(idx: Int, argc: Int = 0): SoundC2S {
	val x = this.getOrElse(idx) { throw MishapNotEnoughArgs(idx + 1, this.size) }
	if (x is SoundIota)
		return x.sound
	throw MishapInvalidIota.ofType(x, if (argc == 0) idx else argc - (idx + 1), "sound")
}
