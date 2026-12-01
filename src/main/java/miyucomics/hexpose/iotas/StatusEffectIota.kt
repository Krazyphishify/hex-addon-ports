package miyucomics.hexpose.iotas

import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.iota.IotaType
import at.petrak.hexcasting.api.casting.mishaps.MishapInvalidIota
import at.petrak.hexcasting.api.casting.mishaps.MishapNotEnoughArgs
import com.mojang.serialization.MapCodec
import net.minecraft.ChatFormatting
import net.minecraft.core.Holder
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.chat.Component
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.world.effect.MobEffect
import java.util.function.Supplier

// 1.21: effects are passed around as Holder<MobEffect>
class StatusEffectIota(val effect: Holder<MobEffect>) : Iota(Supplier { TYPE }) {
	override fun isTruthy(env: CastingEnvironment?) = true
	override fun toleratesOther(that: Iota) = that is StatusEffectIota && this.effect == that.effect
	override fun display(): Component = effect.value().displayName.copy().withStyle(ChatFormatting.RED)
	override fun hashCode() = effect.hashCode()

	companion object {
		@JvmField
		val TYPE: IotaType<StatusEffectIota> = object : IotaType<StatusEffectIota>() {
			private val CODEC: MapCodec<StatusEffectIota> = BuiltInRegistries.MOB_EFFECT.holderByNameCodec().xmap(::StatusEffectIota, StatusEffectIota::effect).fieldOf("effect")
			private val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, StatusEffectIota> =
				ByteBufCodecs.holderRegistry(Registries.MOB_EFFECT).map(::StatusEffectIota, StatusEffectIota::effect)
			override fun codec() = CODEC
			override fun streamCodec() = STREAM_CODEC
			override fun color() = 0xff_db3f30.toInt()
		}
	}
}

inline val Holder<MobEffect>.asActionResult get() = listOf(StatusEffectIota(this))

fun List<Iota>.getStatusEffect(idx: Int, argc: Int = 0): Holder<MobEffect> {
	val x = this.getOrElse(idx) { throw MishapNotEnoughArgs(idx + 1, this.size) }
	if (x is StatusEffectIota)
		return x.effect
	throw MishapInvalidIota.ofType(x, if (argc == 0) idx else argc - (idx + 1), "status_effect")
}
