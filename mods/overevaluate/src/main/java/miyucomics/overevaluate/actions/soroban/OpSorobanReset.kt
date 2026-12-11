package miyucomics.overevaluate.actions.soroban

import at.petrak.hexcasting.api.casting.castables.Action
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.eval.OperationResult
import at.petrak.hexcasting.api.casting.eval.vm.CastingImage
import at.petrak.hexcasting.api.casting.eval.vm.SpellContinuation
import at.petrak.hexcasting.common.lib.hex.HexEvalSounds
import miyucomics.overevaluate.utils.userData
import miyucomics.overevaluate.utils.withUserData

// NeoForge 1.21.1 port: the single-counter soroban from Overevaluate 1.0.0 (before upstream 0f8005c / f36b19c,
// January 2026), restored on request in issue #12. Same patterns, names and behaviour as 1.0.0.
object OpSorobanReset : Action {
	override fun operate(env: CastingEnvironment, image: CastingImage, continuation: SpellContinuation) =
		OperationResult(image.withUsedOp().withUserData { putDouble("soroban", 0.0) }, listOf(), continuation, HexEvalSounds.NORMAL_EXECUTE.get())
}
