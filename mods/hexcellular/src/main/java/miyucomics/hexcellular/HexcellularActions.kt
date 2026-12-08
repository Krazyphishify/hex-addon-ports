package miyucomics.hexcellular

import at.petrak.hexcasting.api.casting.ActionRegistryEntry
import at.petrak.hexcasting.api.casting.castables.Action
import at.petrak.hexcasting.api.casting.math.HexDir
import at.petrak.hexcasting.api.casting.math.HexPattern
import miyucomics.hexcellular.action.OpCreateProperty
import miyucomics.hexcellular.action.OpObserveProperty
import miyucomics.hexcellular.action.OpReadonlyProperty
import miyucomics.hexcellular.action.OpSetProperty
import net.minecraft.resources.ResourceLocation

object HexcellularActions {
	// NeoForge: collected here and registered by HexcellularMain inside RegisterEvent
	val actions = linkedMapOf<ResourceLocation, ActionRegistryEntry>()

	fun init() {
		if (actions.isNotEmpty()) return
		register("create_property", "aawe", HexDir.SOUTH_WEST, OpCreateProperty)
		register("observe_property", "aawd", HexDir.SOUTH_WEST, OpObserveProperty)
		register("set_property", "aawq", HexDir.SOUTH_WEST, OpSetProperty)
		register("readonly_property", "aawa", HexDir.SOUTH_WEST, OpReadonlyProperty)
	}

	private fun register(name: String, signature: String, startDir: HexDir, action: Action) {
		actions[HexcellularMain.id(name)] = ActionRegistryEntry(HexPattern.fromAngleString(signature, startDir), action)
	}
}
