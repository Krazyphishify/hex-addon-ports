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

data class SisyphusFrame(val code: TreeList<Iota>) : ContinuationFrame {
	override val type: ContinuationFrame.Type<*> = TYPE

	override fun breakDownwards(stack: TreeList<Iota>): Pair<Boolean, TreeList<Iota>> {
		return true to stack
	}

	override fun evaluate(continuation: SpellContinuation, level: ServerLevel, harness: CastingVM) = CastResult(
			ListIota(code),
			continuation
				.pushFrame(SisyphusFrame(code))
				.pushFrame(FrameEvaluate(code, true)),
			harness.image.withResetEscape().withUsedOp(),
			listOf(),
			ResolvedPatternType.EVALUATED,
			HexEvalSounds.THOTH.get()
		)

	override fun size() = code.size

	companion object {
		@JvmField
		val TYPE: ContinuationFrame.Type<SisyphusFrame> = object : ContinuationFrame.Type<SisyphusFrame> {
			val CODEC: MapCodec<SisyphusFrame> = TreeList.codecOf(IotaType.TYPED_CODEC).fieldOf("code").xmap(::SisyphusFrame, SisyphusFrame::code)
			val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, SisyphusFrame> =
				IotaType.TYPED_STREAM_CODEC.apply(TreeList.streamCodecOp()).map(::SisyphusFrame, SisyphusFrame::code)
			override fun codec() = CODEC
			override fun streamCodec() = STREAM_CODEC
		}
	}
}
