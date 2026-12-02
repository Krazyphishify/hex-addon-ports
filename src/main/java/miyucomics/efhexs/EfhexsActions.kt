package miyucomics.efhexs

import at.petrak.hexcasting.api.casting.ActionRegistryEntry
import at.petrak.hexcasting.api.casting.castables.Action
import at.petrak.hexcasting.api.casting.math.HexDir
import at.petrak.hexcasting.api.casting.math.HexPattern
import miyucomics.efhexs.actions.OpGetSounds
import net.minecraft.resources.ResourceLocation

object EfhexsActions {
	fun init(sink: (ResourceLocation, ActionRegistryEntry) -> Unit) {
		fun register(name: String, signature: String, startDir: HexDir, action: Action) =
			sink(EfhexsMain.id(name), ActionRegistryEntry(HexPattern.fromAngleString(signature, startDir), action))

		register("get_sounds", "aeede", HexDir.WEST, OpGetSounds)
	}
}
