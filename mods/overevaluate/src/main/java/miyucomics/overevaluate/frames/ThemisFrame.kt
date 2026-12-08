package miyucomics.overevaluate.frames

import at.petrak.hexcasting.api.casting.eval.CastResult
import at.petrak.hexcasting.api.casting.eval.ResolvedPatternType
import at.petrak.hexcasting.api.casting.eval.vm.CastingVM
import at.petrak.hexcasting.api.casting.eval.vm.ContinuationFrame
import at.petrak.hexcasting.api.casting.eval.vm.FrameEvaluate
import at.petrak.hexcasting.api.casting.eval.vm.SpellContinuation
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.iota.IotaType
import at.petrak.hexcasting.api.casting.iota.ListIota
import at.petrak.hexcasting.api.casting.iota.NullIota
import at.petrak.hexcasting.api.utils.TreeList
import at.petrak.hexcasting.common.lib.hex.HexEvalSounds
import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.server.level.ServerLevel
import java.util.Optional
import at.petrak.hexcasting.api.casting.eval.sideeffects.OperatorSideEffect
import at.petrak.hexcasting.api.casting.iota.DoubleIota
import at.petrak.hexcasting.api.casting.mishaps.Mishap
import miyucomics.overevaluate.mishaps.ThemisMishap

data class ThemisFrame(val data: TreeList<Iota>, val code: TreeList<Iota>, val baseStack: TreeList<Iota>?, val seen: MutableList<Iota>, val priorities: MutableList<Double>) : ContinuationFrame {
	override val type: ContinuationFrame.Type<*> = TYPE

	override fun breakDownwards(stack: TreeList<Iota>): Pair<Boolean, TreeList<Iota>> {
		val sorted = seen.zip(priorities).sortedBy { it.second }
		return true to (baseStack ?: TreeList.empty()).appended(ListIota(sorted.map { it.first }))
	}

	override fun evaluate(continuation: SpellContinuation, level: ServerLevel, harness: CastingVM): CastResult {
		val stack = if (baseStack == null) {
			harness.image.stack
		} else {
			val top = harness.image.stack.lastOrNull()
			if (top !is DoubleIota)
				return CastResult(
					ListIota(code),
					continuation,
					null,
					listOf(OperatorSideEffect.DoMishap(ThemisMishap(top), Mishap.Context(null, null))),
					ResolvedPatternType.ERRORED,
					HexEvalSounds.MISHAP.get(),
				)
			priorities.add(top.double)
			baseStack
		}

		val (stackTop, newImage, newCont) = if (!data.isEmpty()) {
			val cont2 = continuation
				.pushFrame(ThemisFrame(data.tail(), code, stack, seen, priorities))
				.pushFrame(FrameEvaluate(code, true))
			seen.add(data.head())
			Triple(data.head(), harness.image.withUsedOp(), cont2)
		} else {
			val sorted = seen.zip(priorities).sortedBy { it.second }
			Triple(ListIota(sorted.map { it.first }), harness.image, continuation)
		}

		return CastResult(
			ListIota(code),
			newCont,
			newImage.withResetEscape().copy(stack = stack.appended(stackTop)),
			listOf(),
			ResolvedPatternType.EVALUATED,
			HexEvalSounds.THOTH.get(),
		)
	}

	override fun size() = data.size + code.size + seen.size + (baseStack?.size ?: 0)

	companion object {
		private val IOTAS = TreeList.codecOf(IotaType.TYPED_CODEC)
		private val IOTAS_STREAM = IotaType.TYPED_STREAM_CODEC.apply(TreeList.streamCodecOp())

		@JvmField
		val TYPE: ContinuationFrame.Type<ThemisFrame> = object : ContinuationFrame.Type<ThemisFrame> {
			val CODEC: MapCodec<ThemisFrame> = RecordCodecBuilder.mapCodec { inst ->
				inst.group(
					IOTAS.fieldOf("data").forGetter { it.data },
					IOTAS.fieldOf("code").forGetter { it.code },
					IOTAS.optionalFieldOf("base").forGetter { Optional.ofNullable(it.baseStack) },
					IOTAS.fieldOf("seen").forGetter { TreeList.from(it.seen) },
					Codec.DOUBLE.listOf().fieldOf("priorities").forGetter { it.priorities }
				).apply(inst) { data, code, base, seen, priorities -> ThemisFrame(data, code, base.orElse(null), seen.toMutableList(), priorities.toMutableList()) }
			}
			val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, ThemisFrame> = StreamCodec.composite(
				IOTAS_STREAM, ThemisFrame::data,
				IOTAS_STREAM, ThemisFrame::code,
				ByteBufCodecs.optional(IOTAS_STREAM), { Optional.ofNullable(it.baseStack) },
				IOTAS_STREAM, { TreeList.from(it.seen) },
				ByteBufCodecs.DOUBLE.apply(ByteBufCodecs.list()), { it.priorities }
			) { data, code, base, seen, priorities -> ThemisFrame(data, code, base.orElse(null), seen.toMutableList(), priorities.toMutableList()) }
			override fun codec() = CODEC
			override fun streamCodec() = STREAM_CODEC
		}
	}
}
