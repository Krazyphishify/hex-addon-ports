package miyucomics.hexical.feature.dyeing

import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.iota.IotaType
import at.petrak.hexcasting.api.casting.mishaps.MishapInvalidIota
import at.petrak.hexcasting.api.casting.mishaps.MishapNotEnoughArgs
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import java.util.function.Supplier
import net.minecraft.nbt.Tag
import net.minecraft.nbt.IntTag
import net.minecraft.server.level.ServerLevel
import net.minecraft.network.chat.Component
import net.minecraft.world.item.DyeColor
import kotlin.enums.enumEntries

// NeoForge 1.21.1 port: Hex 0.12 iotas are (de)serialized with codecs; the dye is still stored by ordinal like upstream
class DyeIota(val dye: DyeOption) : Iota(Supplier { TYPE }) {
	override fun isTruthy(env: CastingEnvironment?) = true
	override fun toleratesOther(that: Iota) = (typesMatch(this, that) && that is DyeIota) && this.dye == that.dye
	override fun display(): Component = dye.text
	override fun hashCode() = dye.hashCode()

	companion object {
		@JvmField
		val TYPE: IotaType<DyeIota> = object : IotaType<DyeIota>() {
			override fun color() = -1
			override fun codec(): MapCodec<DyeIota> = Codec.INT.fieldOf("dye").xmap({ DyeIota(enumEntries<DyeOption>()[it]) }, { it.dye.ordinal })
			override fun streamCodec(): StreamCodec<RegistryFriendlyByteBuf, DyeIota> = ByteBufCodecs.VAR_INT.map({ DyeIota(enumEntries<DyeOption>()[it]) }, { it.dye.ordinal }).cast()
		}
	}
}

fun List<Iota>.getDye(idx: Int, argc: Int = 0): DyeOption {
	val x = this.getOrElse(idx) { throw MishapNotEnoughArgs(idx + 1, this.size) }
	if (x is DyeIota)
		return x.dye
	throw MishapInvalidIota.ofType(x, if (argc == 0) idx else argc - (idx + 1), "dye")
}

fun List<Iota>.getColoredDye(idx: Int, argc: Int = 0): DyeColor {
	val dye = getDye(idx, argc)
	if (dye != DyeOption.UNCOLORED)
		return dye.dye!!
	throw MishapInvalidIota.of(this[idx], if (argc == 0) idx else argc - (idx + 1), "colored_dye")
}