package miyucomics.hexpose.iotas

import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.iota.IotaType
import at.petrak.hexcasting.api.casting.mishaps.MishapInvalidIota
import at.petrak.hexcasting.api.casting.mishaps.MishapNotEnoughArgs
import com.mojang.serialization.MapCodec
import net.minecraft.ChatFormatting
import net.minecraft.core.Holder
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.chat.Component
import net.minecraft.network.codec.StreamCodec
import net.minecraft.world.item.enchantment.Enchantment
import java.util.function.Supplier

// 1.21: enchantments are data-driven (a dynamic registry), so this holds a Holder instead of the object
class EnchantmentIota(val enchantment: Holder<Enchantment>) : Iota(Supplier { TYPE }) {
	override fun isTruthy(env: CastingEnvironment?) = true
	override fun toleratesOther(that: Iota) = that is EnchantmentIota && this.enchantment == that.enchantment
	override fun display(): Component = enchantment.value().description().copy().withStyle(ChatFormatting.BLUE)
	override fun hashCode() = enchantment.hashCode()

	companion object {
		@JvmField
		val TYPE: IotaType<EnchantmentIota> = object : IotaType<EnchantmentIota>() {
			private val CODEC: MapCodec<EnchantmentIota> = Enchantment.CODEC.xmap(::EnchantmentIota, EnchantmentIota::enchantment).fieldOf("enchantment")
			private val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, EnchantmentIota> =
				Enchantment.STREAM_CODEC.map(::EnchantmentIota, EnchantmentIota::enchantment)
			override fun codec() = CODEC
			override fun streamCodec() = STREAM_CODEC
			override fun color() = 0xff_db3f30.toInt()
		}
	}
}

inline val Holder<Enchantment>.asActionResult get() = listOf(EnchantmentIota(this))

fun List<Iota>.getEnchantment(idx: Int, argc: Int = 0): Holder<Enchantment> {
	val x = this.getOrElse(idx) { throw MishapNotEnoughArgs(idx + 1, this.size) }
	if (x is EnchantmentIota)
		return x.enchantment
	throw MishapInvalidIota.ofType(x, if (argc == 0) idx else argc - (idx + 1), "enchantment")
}
