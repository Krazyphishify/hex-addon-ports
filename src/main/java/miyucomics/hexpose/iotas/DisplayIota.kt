package miyucomics.hexpose.iotas

import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.iota.IotaType
import at.petrak.hexcasting.api.casting.mishaps.MishapInvalidIota
import at.petrak.hexcasting.api.casting.mishaps.MishapNotEnoughArgs
import com.mojang.serialization.MapCodec
import miyucomics.hexpose.utils.cleanName
import miyucomics.hexpose.utils.makeIndependent
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.ComponentSerialization
import net.minecraft.network.codec.StreamCodec
import java.util.function.Supplier

// The Fabric version refused to save text whose JSON was over 32000 chars and showed an obfuscated
// placeholder instead. With codecs, Hex Casting's own size limits (isTooLargeToSerialize) apply instead.
class DisplayIota(val text: Component) : Iota(Supplier { TYPE }) {
	override fun isTruthy(env: CastingEnvironment?) = true
	override fun toleratesOther(that: Iota) = that is DisplayIota && this.text == that.text
	override fun display(): Component = text.makeIndependent()
	override fun hashCode() = text.hashCode()

	fun getWithNewChildren(children: List<Component>): Component {
		return this.text.copy().also {
			it.siblings.clear()
			it.siblings.addAll(children)
		}
	}

	companion object {
		@JvmField
		val TYPE: IotaType<DisplayIota> = object : IotaType<DisplayIota>() {
			private val CODEC: MapCodec<DisplayIota> = ComponentSerialization.CODEC.xmap(::DisplayIota, DisplayIota::text).fieldOf("text")
			private val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, DisplayIota> =
				ComponentSerialization.STREAM_CODEC.map(::DisplayIota, DisplayIota::text)
			override fun codec() = CODEC
			override fun streamCodec() = STREAM_CODEC
			override fun color() = 0xff_db3f30.toInt()
		}

		fun createSanitized(text: Component) = DisplayIota(text.cleanName())
	}
}

inline val Component.asActionResult get() = listOf(DisplayIota.createSanitized(this))

fun List<Iota>.getDisplay(idx: Int, argc: Int = 0): Component {
	val x = this.getOrElse(idx) { throw MishapNotEnoughArgs(idx + 1, this.size) }
	if (x is DisplayIota)
		return x.text
	throw MishapInvalidIota.ofType(x, if (argc == 0) idx else argc - (idx + 1), "display")
}
