package miyucomics.hexical.feature.pigment

import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.iota.IotaType
import at.petrak.hexcasting.api.casting.mishaps.MishapInvalidIota
import at.petrak.hexcasting.api.casting.mishaps.MishapNotEnoughArgs
import at.petrak.hexcasting.api.pigment.FrozenPigment
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import com.mojang.serialization.MapCodec
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import java.util.function.Supplier
import miyucomics.hexical.misc.TextUtilities.getPigmentedText
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.Tag
import net.minecraft.server.level.ServerLevel
import net.minecraft.network.chat.Component

// NeoForge 1.21.1 port: Hex 0.12 iotas are (de)serialized with codecs instead of NBT
class PigmentIota(val pigment: FrozenPigment) : Iota(Supplier { TYPE }) {
	override fun isTruthy(env: CastingEnvironment?) = true
	override fun toleratesOther(that: Iota) = typesMatch(this, that) && this.pigment == (that as PigmentIota).pigment
	override fun display(): Component = getPigmentedText(Component.translatable(pigment.item.descriptionId).string, pigment)
	override fun hashCode() = pigment.hashCode()

	companion object {
		@JvmField
		val TYPE: IotaType<PigmentIota> = object : IotaType<PigmentIota>() {
			override fun color() = 0xff_c466e3.toInt()
			override fun codec(): MapCodec<PigmentIota> = FrozenPigment.CODEC.fieldOf("pigment").xmap(::PigmentIota, PigmentIota::pigment)
			override fun streamCodec(): StreamCodec<RegistryFriendlyByteBuf, PigmentIota> = FrozenPigment.STREAM_CODEC.map(::PigmentIota, PigmentIota::pigment)
		}
	}
}

inline val FrozenPigment.asActionResult get() = listOf(PigmentIota(this))

fun List<Iota>.getPigment(idx: Int, argc: Int = 0): FrozenPigment {
	val x = this.getOrElse(idx) { throw MishapNotEnoughArgs(idx + 1, this.size) }
	if (x is PigmentIota)
		return x.pigment
	throw MishapInvalidIota.ofType(x, if (argc == 0) idx else argc - (idx + 1), "pigment")
}