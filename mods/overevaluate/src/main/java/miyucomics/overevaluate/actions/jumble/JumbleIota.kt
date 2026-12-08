package miyucomics.overevaluate.actions.jumble

import at.petrak.hexcasting.api.casting.eval.CastResult
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.eval.ResolvedPatternType
import at.petrak.hexcasting.api.casting.eval.sideeffects.OperatorSideEffect.DoMishap
import at.petrak.hexcasting.api.casting.eval.vm.CastingVM
import at.petrak.hexcasting.api.casting.eval.vm.SpellContinuation
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.iota.IotaType
import at.petrak.hexcasting.api.casting.mishaps.Mishap
import at.petrak.hexcasting.api.casting.mishaps.MishapInvalidIota
import at.petrak.hexcasting.api.casting.mishaps.MishapNotEnoughArgs
import at.petrak.hexcasting.api.utils.TreeList
import at.petrak.hexcasting.common.lib.hex.HexEvalSounds
import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.ChatFormatting
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.chat.Component
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.server.level.ServerLevel
import java.util.function.Supplier

class JumbleIota(val jumble: Jumble) : Iota(Supplier { TYPE }) {
	override fun isTruthy(env: CastingEnvironment?) = true
	override fun toleratesOther(that: Iota) = (typesMatch(this, that) && that is JumbleIota) && this.jumble == that.jumble
	override fun display(): Component = Component.literal("${jumble.args} [${jumble.jumble.joinToString(" ")}]").withStyle(ChatFormatting.BLUE)
	override fun hashCode() = jumble.hashCode()

	override fun executable() = true
	override fun execute(vm: CastingVM, world: ServerLevel, continuation: SpellContinuation): CastResult {
		val stack = vm.image.stack.toMutableList()
		if (stack.size < jumble.args)
			return CastResult(this, continuation, null, listOf(
				DoMishap(MishapNotEnoughArgs(jumble.args, stack.size), Mishap.Context(null, null))
			), ResolvedPatternType.INVALID, HexEvalSounds.MISHAP.get())

		val reference = stack.takeLast(jumble.args)
		for (i in 0 until jumble.args)
			stack.removeAt(stack.lastIndex)
		stack.addAll(jumble.jumble.map { reference[it] })

		return CastResult(this, continuation, vm.image.copy(stack = TreeList.from(stack)), listOf(), ResolvedPatternType.EVALUATED, HexEvalSounds.NORMAL_EXECUTE.get())
	}

	companion object {
		@JvmField
		val TYPE: IotaType<JumbleIota> = object : IotaType<JumbleIota>() {
			private val CODEC: MapCodec<JumbleIota> = Jumble.CODEC.xmap(::JumbleIota, JumbleIota::jumble)
			private val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, JumbleIota> = Jumble.STREAM_CODEC.map(::JumbleIota, JumbleIota::jumble).mapStream { it }
			override fun codec() = CODEC
			override fun streamCodec() = STREAM_CODEC
			override fun color() = 0xff_4b0afc.toInt()
		}
	}
}

data class Jumble(val args: Int, val jumble: List<Int>) {
	companion object {
		val CODEC: MapCodec<Jumble> = RecordCodecBuilder.mapCodec { inst ->
			inst.group(
				Codec.INT.fieldOf("args").forGetter(Jumble::args),
				Codec.INT.listOf().fieldOf("jumble").forGetter(Jumble::jumble)
			).apply(inst, ::Jumble)
		}
		val STREAM_CODEC: StreamCodec<io.netty.buffer.ByteBuf, Jumble> = StreamCodec.composite(
			ByteBufCodecs.VAR_INT, Jumble::args,
			ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list()), Jumble::jumble,
			::Jumble
		)
	}
}

fun List<Iota>.getJumble(idx: Int, argc: Int = 0): Jumble {
	val x = this.getOrElse(idx) { throw MishapNotEnoughArgs(idx + 1, this.size) }
	if (x is JumbleIota)
		return x.jumble
	throw MishapInvalidIota.ofType(x, if (argc == 0) idx else argc - (idx + 1), "jumble")
}
