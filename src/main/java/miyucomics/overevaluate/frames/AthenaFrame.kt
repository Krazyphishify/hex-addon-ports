package miyucomics.overevaluate.frames

import at.petrak.hexcasting.api.casting.eval.CastResult
import at.petrak.hexcasting.api.casting.eval.ResolvedPatternType
import at.petrak.hexcasting.api.casting.eval.sideeffects.OperatorSideEffect
import at.petrak.hexcasting.api.casting.eval.vm.CastingVM
import at.petrak.hexcasting.api.casting.eval.vm.ContinuationFrame
import at.petrak.hexcasting.api.casting.eval.vm.SpellContinuation
import at.petrak.hexcasting.api.casting.eval.vm.SpellContinuation.NotDone
import at.petrak.hexcasting.api.casting.iota.BooleanIota
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.iota.NullIota
import at.petrak.hexcasting.common.lib.hex.HexEvalSounds
import com.llamalad7.mixinextras.injector.wrapoperation.Operation
import at.petrak.hexcasting.api.utils.TreeList
import com.mojang.serialization.MapCodec
import miyucomics.overevaluate.utils.withUserData
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import net.minecraft.server.level.ServerLevel
import net.minecraft.network.chat.Component

object AthenaFrame : ContinuationFrame {
	@JvmField
	val TYPE: ContinuationFrame.Type<AthenaFrame> = object : ContinuationFrame.Type<AthenaFrame> {
		val CODEC: MapCodec<AthenaFrame> = MapCodec.unit(AthenaFrame)
		val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, AthenaFrame> = StreamCodec.unit(AthenaFrame)
		override fun codec() = CODEC
		override fun streamCodec() = STREAM_CODEC
	}

	override val type: ContinuationFrame.Type<*> = TYPE

	override fun evaluate(continuation: SpellContinuation, level: ServerLevel, harness: CastingVM): CastResult {
		return CastResult(
			NullIota(),
			continuation,
			harness.image.copy(stack = harness.image.stack.appended(BooleanIota(false))),
			listOf(),
			ResolvedPatternType.EVALUATED,
			HexEvalSounds.NOTHING.get(),
		)
	}

	override fun breakDownwards(stack: TreeList<Iota>): Pair<Boolean, TreeList<Iota>> {
		return true to stack.appended(BooleanIota(false))
	}

	override fun size() = 0

	@JvmStatic
	fun handleAthena(iota: Iota, vm: CastingVM, world: ServerLevel, continuation: SpellContinuation, originalMethod: Operation<CastResult>): CastResult {
		val original = originalMethod.call(iota, world, continuation)
		when (original.resolutionType) {
			// Explicitly list out all types in case the enum is later expanded
			// SIMULATED is new in Hex Casting 0.12 and is a success, like EVALUATED
			ResolvedPatternType.EVALUATED, ResolvedPatternType.ESCAPED, ResolvedPatternType.SIMULATED, ResolvedPatternType.UNDONE -> {
				return original
			}

			ResolvedPatternType.UNRESOLVED, ResolvedPatternType.ERRORED, ResolvedPatternType.INVALID -> {}
		}
		val newCont = findResumePoint(continuation) ?: return original

		var newImage = vm.image.copy(stack = vm.image.stack.appended(BooleanIota(true)))

		val mishap = original.sideEffects.find { it is OperatorSideEffect.DoMishap }
		if (mishap != null) {
			// 1.21: text <-> JSON needs registry access
			val json = Component.Serializer.toJson((mishap as OperatorSideEffect.DoMishap).mishap.errorMessageWithName(vm.env, mishap.errorCtx), world.registryAccess())
			newImage = newImage.withUserData { putString("last_mishap", json) }
		}

		return CastResult(iota, newCont, newImage, listOf(), ResolvedPatternType.EVALUATED, HexEvalSounds.NORMAL_EXECUTE.get())
	}

	private fun findResumePoint(continuation: SpellContinuation): SpellContinuation? {
		var cont = continuation
		while (cont is NotDone) {
			if (cont.frame is AthenaFrame)
				return cont.next
			cont = cont.next
		}
		return null
	}
}