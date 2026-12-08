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

data class ApepFrame(val data: TreeList<Iota>, val code: TreeList<Iota>, var acc: Iota, val baseStack: TreeList<Iota>?) : ContinuationFrame {
	override val type: ContinuationFrame.Type<*> = TYPE

	override fun breakDownwards(stack: TreeList<Iota>): Pair<Boolean, TreeList<Iota>> {
		acc = stack.lastOrNull() ?: NullIota()
		return true to (baseStack ?: TreeList.empty()).appended(acc)
	}

	override fun evaluate(continuation: SpellContinuation, level: ServerLevel, harness: CastingVM): CastResult {
		val stack = if (baseStack == null) {
			harness.image.stack
		} else {
			acc = harness.image.stack.lastOrNull() ?: NullIota()
			baseStack
		}

		val (newStack, newImage, newCont) = if (!data.isEmpty()) {
			Triple(stack.appended(acc).appended(data.head()), harness.image.withUsedOp(), continuation
				.pushFrame(ApepFrame(data.tail(), code, acc, stack))
				.pushFrame(FrameEvaluate(code, true)))
		} else {
			Triple(stack.appended(acc), harness.image, continuation)
		}

		return CastResult(
			ListIota(code),
			newCont,
			newImage.withResetEscape().copy(stack = TreeList.from(newStack)),
			listOf(),
			ResolvedPatternType.EVALUATED,
			HexEvalSounds.THOTH.get(),
		)
	}

	override fun size() = data.size + code.size + acc.size() + (baseStack?.size ?: 0)

	companion object {
		private val IOTAS = TreeList.codecOf(IotaType.TYPED_CODEC)
		private val IOTAS_STREAM = IotaType.TYPED_STREAM_CODEC.apply(TreeList.streamCodecOp())

		@JvmField
		val TYPE: ContinuationFrame.Type<ApepFrame> = object : ContinuationFrame.Type<ApepFrame> {
			val CODEC: MapCodec<ApepFrame> = RecordCodecBuilder.mapCodec { inst ->
				inst.group(
					IOTAS.fieldOf("data").forGetter { it.data },
					IOTAS.fieldOf("code").forGetter { it.code },
					IotaType.TYPED_CODEC.fieldOf("acc").forGetter { it.acc },
					IOTAS.optionalFieldOf("base").forGetter { Optional.ofNullable(it.baseStack) }
				).apply(inst) { data, code, acc, base -> ApepFrame(data, code, acc, base.orElse(null)) }
			}
			val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, ApepFrame> = StreamCodec.composite(
				IOTAS_STREAM, ApepFrame::data,
				IOTAS_STREAM, ApepFrame::code,
				IotaType.TYPED_STREAM_CODEC, ApepFrame::acc,
				ByteBufCodecs.optional(IOTAS_STREAM), { Optional.ofNullable(it.baseStack) }
			) { data, code, acc, base -> ApepFrame(data, code, acc, base.orElse(null)) }
			override fun codec() = CODEC
			override fun streamCodec() = STREAM_CODEC
		}
	}
}
