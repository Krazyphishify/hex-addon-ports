package miyucomics.hexcellular

import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.iota.IotaType
import at.petrak.hexcasting.api.casting.mishaps.MishapInvalidIota
import at.petrak.hexcasting.api.casting.mishaps.MishapNotEnoughArgs
import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.ChatFormatting
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.chat.Component
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import java.util.function.Supplier

class PropertyIota(val name: String, val readonly: Boolean = false) : Iota(Supplier { TYPE }) {
	override fun isTruthy(env: CastingEnvironment?) = true
	override fun toleratesOther(that: Iota) = that is PropertyIota && this.name == that.name && this.readonly == that.readonly
	override fun hashCode() = 31 * name.hashCode() + readonly.hashCode()

	// Hex 0.12 asks the iota itself for its display text (0.11 built it from the saved NBT)
	override fun display(): Component =
		Component.literal(name).withStyle(ChatFormatting.GREEN).withStyle(if (readonly) ChatFormatting.BOLD else ChatFormatting.GREEN)

	companion object {
		// same field names as the 1.20.1 NBT ("name", "readonly")
		private val CODEC: MapCodec<PropertyIota> = RecordCodecBuilder.mapCodec { inst ->
			inst.group(
				Codec.STRING.fieldOf("name").forGetter(PropertyIota::name),
				Codec.BOOL.optionalFieldOf("readonly", false).forGetter(PropertyIota::readonly)
			).apply(inst, ::PropertyIota)
		}
		private val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, PropertyIota> = StreamCodec.composite(
			ByteBufCodecs.STRING_UTF8, PropertyIota::name,
			ByteBufCodecs.BOOL, PropertyIota::readonly,
			::PropertyIota
		)

		@JvmField
		val TYPE: IotaType<PropertyIota> = object : IotaType<PropertyIota>() {
			override fun codec() = CODEC
			override fun streamCodec() = STREAM_CODEC
			override fun color() = -0x591c5f
		}
	}
}

fun List<Iota>.getProperty(idx: Int, argc: Int): String {
	val x = this.getOrElse(idx) { throw MishapNotEnoughArgs(idx + 1, this.size) }
	if (x is PropertyIota)
		return x.name
	throw MishapInvalidIota.ofType(x, if (argc == 0) idx else argc - (idx + 1), "property")
}
