package miyucomics.overevaluate.actions.modifiers

import miyucomics.overevaluate.utils.withUserData
import miyucomics.overevaluate.utils.userData
import at.petrak.hexcasting.api.casting.castables.Action
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.eval.OperationResult
import at.petrak.hexcasting.api.casting.eval.vm.CastingImage
import at.petrak.hexcasting.api.casting.eval.vm.SpellContinuation
import at.petrak.hexcasting.common.lib.hex.HexEvalSounds
import net.minecraft.nbt.Tag

object OpKeepArguments : Action {
	override fun operate(env: CastingEnvironment, image: CastingImage, continuation: SpellContinuation) = OperationResult(
		image.withUserData { putInt("pondering", 2) }.withUsedOp(), listOf(), continuation, HexEvalSounds.NORMAL_EXECUTE.get()
	)

	@JvmStatic
	fun shouldKeepArguments(image: CastingImage) = image.userData.contains("pondering", Tag.TAG_INT.toInt()) && image.userData.getInt("pondering") == 1

	/**
	 * Hex Casting 0.12 stacks are immutable, so instead of putting the arguments back onto a mutable
	 * stack inside the action (as the 0.11 mixins did), the result is rebuilt afterwards:
	 * the stack from before the action, plus whatever the action pushed.
	 */
	@JvmStatic
	fun keepArguments(before: CastingImage, result: OperationResult, argc: Int): OperationResult {
		val after = result.newImage.stack
		val pushed = after.size - (before.stack.size - argc)
		if (argc < 0 || pushed < 0 || argc > before.stack.size)
			return result
		val newStack = before.stack.appendedAll(after.takeLast(pushed))
		return result.copy(newImage = result.newImage.copy(stack = newStack))
	}

	/** Called after each executed frame: 2 -> 1 (the next action keeps its arguments), 1 -> removed. */
	@JvmStatic
	fun tickPondering(image: CastingImage): CastingImage {
		val data = image.userData
		if (!data.contains("pondering", Tag.TAG_INT.toInt()))
			return image
		return when (data.getInt("pondering")) {
			2 -> image.withUserData { putInt("pondering", 1) }
			1 -> image.withUserData { remove("pondering") }
			else -> image
		}
	}
}