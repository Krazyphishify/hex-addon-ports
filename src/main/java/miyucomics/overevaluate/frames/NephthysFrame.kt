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

data class NephthysFrame(val original: TreeList<Iota>) : ContinuationFrame {
	override val type: ContinuationFrame.Type<*> = TYPE

	override fun breakDownwards(stack: TreeList<Iota>): Pair<Boolean, TreeList<Iota>> {
		return true to stack
	}

	override fun evaluate(continuation: SpellContinuation, level: ServerLevel, harness: CastingVM): CastResult {
		return CastResult(
			ListIota(original),
			continuation,
			harness.image.withResetEscape().copy(stack = harness.image.stack.appendedAll(original)),
			listOf(),
			ResolvedPatternType.EVALUATED,
			HexEvalSounds.HERMES.get()
		)
	}

	override fun size() = original.size

	companion object {
		@JvmField
		val TYPE: ContinuationFrame.Type<NephthysFrame> = object : ContinuationFrame.Type<NephthysFrame> {
			val CODEC: MapCodec<NephthysFrame> = TreeList.codecOf(IotaType.TYPED_CODEC).fieldOf("original").xmap(::NephthysFrame, NephthysFrame::original)
			val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, NephthysFrame> =
				IotaType.TYPED_STREAM_CODEC.apply(TreeList.streamCodecOp()).map(::NephthysFrame, NephthysFrame::original)
			override fun codec() = CODEC
			override fun streamCodec() = STREAM_CODEC
		}
	}
}
