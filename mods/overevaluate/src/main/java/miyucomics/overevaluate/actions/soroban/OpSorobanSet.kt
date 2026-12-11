package miyucomics.overevaluate.actions.soroban

import at.petrak.hexcasting.api.casting.castables.Action
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.eval.OperationResult
import at.petrak.hexcasting.api.casting.eval.vm.CastingImage
import at.petrak.hexcasting.api.casting.eval.vm.SpellContinuation
import at.petrak.hexcasting.common.lib.hex.HexEvalSounds
import miyucomics.overevaluate.utils.userData
import miyucomics.overevaluate.utils.withUserData
import at.petrak.hexcasting.api.casting.iota.DoubleIota
import at.petrak.hexcasting.api.casting.mishaps.MishapInvalidIota
import at.petrak.hexcasting.api.casting.mishaps.MishapNotEnoughArgs
import at.petrak.hexcasting.api.utils.TreeList

// NeoForge 1.21.1 port: the single-counter soroban from Overevaluate 1.0.0 (before upstream 0f8005c / f36b19c,
// January 2026), restored on request in issue #12. Same patterns, names and behaviour as 1.0.0.
object OpSorobanSet : Action {
	override fun operate(env: CastingEnvironment, image: CastingImage, continuation: SpellContinuation): OperationResult {
		val stack = image.stack.toMutableList()
		if (stack.isEmpty())
			throw MishapNotEnoughArgs(1, 0)
		val new = stack.removeAt(stack.lastIndex)
		if (new !is DoubleIota)
			throw MishapInvalidIota.ofType(new, 0, "double")
		return OperationResult(image.withUsedOp().copy(stack = TreeList.from(stack)).withUserData { putDouble("soroban", new.double) }, listOf(), continuation, HexEvalSounds.NORMAL_EXECUTE.get())
	}
}
