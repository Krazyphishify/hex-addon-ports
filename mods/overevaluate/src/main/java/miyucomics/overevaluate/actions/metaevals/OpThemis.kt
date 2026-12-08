package miyucomics.overevaluate.actions.metaevals

import at.petrak.hexcasting.api.casting.getEvaluatable
import at.petrak.hexcasting.api.utils.TreeList
import at.petrak.hexcasting.api.casting.castables.Action
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.eval.OperationResult
import at.petrak.hexcasting.api.casting.eval.vm.CastingImage
import at.petrak.hexcasting.api.casting.eval.vm.SpellContinuation
import at.petrak.hexcasting.api.casting.getList
import at.petrak.hexcasting.api.casting.iota.ListIota
import at.petrak.hexcasting.api.casting.mishaps.MishapNotEnoughArgs
import at.petrak.hexcasting.common.lib.hex.HexEvalSounds
import miyucomics.overevaluate.frames.ThemisFrame

object OpThemis : Action {
	override fun operate(env: CastingEnvironment, image: CastingImage, continuation: SpellContinuation): OperationResult {
		val stack = image.stack.toMutableList()
		if (stack.size < 2)
			throw MishapNotEnoughArgs(2, stack.size)
		val code = stack.getEvaluatable(stack.lastIndex - 1, stack.size).map({ TreeList.from(listOf(it)) }, { it })
		val data = stack.getList(stack.lastIndex)
		stack.removeAt(stack.lastIndex)
		stack.removeAt(stack.lastIndex)

		if (data.isEmpty()) {
			stack.add(ListIota(TreeList.empty()))
			return OperationResult(image.withUsedOp().withResetEscape().copy(stack = TreeList.from(stack)), listOf(), continuation, HexEvalSounds.NORMAL_EXECUTE.get())
		}

		return OperationResult(
			image.withUsedOp().withResetEscape().copy(stack = TreeList.from(stack)),
			listOf(),
			continuation.pushFrame(ThemisFrame(data, code, null, mutableListOf(), mutableListOf())),
			HexEvalSounds.THOTH.get()
		)
	}
}