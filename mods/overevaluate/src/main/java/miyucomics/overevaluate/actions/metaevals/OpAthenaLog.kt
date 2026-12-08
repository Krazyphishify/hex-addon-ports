package miyucomics.overevaluate.actions.metaevals

import miyucomics.overevaluate.utils.userData
import at.petrak.hexcasting.api.casting.castables.Action
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.eval.OperationResult
import at.petrak.hexcasting.api.casting.eval.vm.CastingImage
import at.petrak.hexcasting.api.casting.eval.vm.SpellContinuation
import at.petrak.hexcasting.api.casting.iota.GarbageIota
import at.petrak.hexcasting.api.casting.iota.NullIota
import at.petrak.hexcasting.common.lib.hex.HexEvalSounds
import miyucomics.hexpose.iotas.DisplayIota
import net.neoforged.fml.ModList
import net.minecraft.network.chat.Component

object OpAthenaLog : Action {
	override fun operate(env: CastingEnvironment, image: CastingImage, continuation: SpellContinuation): OperationResult {
		if (!image.userData.contains("last_mishap"))
			return OperationResult(image.withUsedOp().copy(stack = image.stack.appended(NullIota())), listOf(), continuation, HexEvalSounds.NORMAL_EXECUTE.get())

		// Hexpose 3 renamed TextIota to DisplayIota ("the great text rework")
		val newIota = if (ModList.get().isLoaded("hexpose")) DisplayIota(Component.Serializer.fromJson(image.userData.getString("last_mishap"), env.world.registryAccess())!!) else GarbageIota()
		return OperationResult(image.withUsedOp().copy(stack = image.stack.appended(newIota)), listOf(), continuation, HexEvalSounds.NORMAL_EXECUTE.get())
	}
}