package miyucomics.overevaluate

import at.petrak.hexcasting.api.casting.ActionRegistryEntry
import at.petrak.hexcasting.api.casting.castables.Action
import at.petrak.hexcasting.api.casting.castables.SpecialHandler
import at.petrak.hexcasting.api.casting.math.HexDir
import at.petrak.hexcasting.api.casting.math.HexPattern
import at.petrak.hexcasting.common.casting.actions.stack.OpTwiddling
import miyucomics.overevaluate.actions.OpDioscuriII
import miyucomics.overevaluate.actions.jumble.OpCreateJumble
import miyucomics.overevaluate.actions.jumble.OpDissolveJumble
import miyucomics.overevaluate.actions.list_utils.OpRotateList
import miyucomics.overevaluate.actions.list_utils.OpSnapList
import miyucomics.overevaluate.actions.math.OpBetween
import miyucomics.overevaluate.actions.math.OpHadamard
import miyucomics.overevaluate.actions.metaevals.*
import miyucomics.overevaluate.actions.modifiers.OpKeepArguments
import miyucomics.overevaluate.actions.soroban.OpSorobanIncrement
import miyucomics.overevaluate.actions.soroban.OpSorobanReset
import miyucomics.overevaluate.actions.soroban.OpSorobanSet
import miyucomics.overevaluate.handlers.*
import net.minecraft.resources.ResourceLocation

object OverevaluateActions {
	// NeoForge: collected here and registered by OverevaluateMain inside RegisterEvent
	val actions = linkedMapOf<ResourceLocation, ActionRegistryEntry>()
	val specialHandlers = linkedMapOf<ResourceLocation, SpecialHandler.Factory<*>>()

	fun init() {
		if (actions.isNotEmpty()) return
		register("ponder", "ddq", HexDir.NORTH_WEST, OpKeepArguments)

		register("athena", "dweaqqw", HexDir.SOUTH_EAST, OpAthena)
		register("maat", "qed", HexDir.NORTH_EAST, OpMaat)
		register("athena_print", "dweaqqqqa", HexDir.SOUTH_EAST, OpAthenaPrint)
		register("athena_log", "dweaqqqqd", HexDir.SOUTH_EAST, OpAthenaLog)

		register("create_jumble", "deaqd", HexDir.WEST, OpCreateJumble)
		register("dissolve_jumble", "aedqa", HexDir.SOUTH_WEST, OpDissolveJumble)

		register("soroban_increment", "wdeaqq", HexDir.NORTH_EAST, OpSorobanIncrement)
		register("soroban_reset", "qdeeaae", HexDir.NORTH_EAST, OpSorobanReset)
		register("soroban_set", "waqdee", HexDir.SOUTH_EAST, OpSorobanSet)

		register("rotate_list", "wwaadaqadae", HexDir.EAST, OpRotateList)
		register("snap_list", "eawdq", HexDir.EAST, OpSnapList)
		register("apep", "dqd", HexDir.EAST, OpApep)
		register("themis", "dwaad", HexDir.WEST, OpThemis)

		registerSpecialHandler("root", RootHandler.Factory())
		register("hadamard", "waqaww", HexDir.SOUTH_EAST, OpHadamard)
		register("between", "wqw", HexDir.EAST, OpBetween)

		register("tutu", "eedqa", HexDir.WEST, OpTutu)
		register("janus", "aadee", HexDir.SOUTH_WEST, OpJanus)
		registerSpecialHandler("pluto", PlutoHandler.Factory())
		registerSpecialHandler("nephthys", NephthysHandler.Factory())
		register("atalanta", "aqdea", HexDir.SOUTH_WEST, OpAtalanta)
		register("castor", "adadee", HexDir.NORTH_WEST, OpCastor)
		register("pollux", "dadaqq", HexDir.NORTH_EAST, OpPollux)
		register("sisyphus", "qaqwede", HexDir.NORTH_EAST, OpSisyphus)

		registerSpecialHandler("sekhmet", SekhmetHandler.Factory())
		registerSpecialHandler("geb", GebHandler.Factory())
		registerSpecialHandler("nut", NutHandler.Factory())
		register("swap_one_three", "ddwqaq", HexDir.NORTH_EAST, OpTwiddling(3, intArrayOf(2, 1, 0)))
		register("swap_two_three", "aawede", HexDir.EAST, OpTwiddling(3, intArrayOf(1, 0, 2)))
		register("dup_many", "waadadaa", HexDir.EAST, OpDioscuriII)
	}

	private fun register(name: String, signature: String, startDir: HexDir, action: Action) {
		actions[OverevaluateMain.id(name)] = ActionRegistryEntry(HexPattern.fromAngleString(signature, startDir), action)
	}
	private fun <T : SpecialHandler> registerSpecialHandler(name: String, handler: SpecialHandler.Factory<T>) {
		specialHandlers[OverevaluateMain.id(name)] = handler
	}
}