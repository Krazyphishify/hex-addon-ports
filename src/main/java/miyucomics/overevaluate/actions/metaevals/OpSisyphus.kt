package miyucomics.overevaluate.actions.metaevals

import at.petrak.hexcasting.api.utils.TreeList
import at.petrak.hexcasting.api.casting.castables.Action
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.eval.OperationResult
import at.petrak.hexcasting.api.casting.eval.vm.CastingImage
import at.petrak.hexcasting.api.casting.eval.vm.SpellContinuation
import at.petrak.hexcasting.api.casting.getList
import at.petrak.hexcasting.api.casting.mishaps.MishapNotEnoughArgs
import at.petrak.hexcasting.common.lib.hex.HexEvalSounds
import miyucomics.overevaluate.frames.SisyphusFrame

object OpSisyphus : Action {
	override fun operate(env: CastingEnvironment, image: CastingImage, continuation: SpellContinuation): OperationResult {
		val stack = image.stack.toMutableList()
		if (stack.isEmpty())
			throw MishapNotEnoughArgs(1, 0)
		val code = stack.getList(stack.lastIndex)
		stack.removeAt(stack.lastIndex)

		if (!code.isEmpty())
			return OperationResult(image.withUsedOp().copy(stack = TreeList.from(stack)), listOf(), continuation.pushFrame(SisyphusFrame(code)), HexEvalSounds.THOTH.get())

		return OperationResult(image.withUsedOp(), listOf(), continuation, HexEvalSounds.NORMAL_EXECUTE.get())
	}
}