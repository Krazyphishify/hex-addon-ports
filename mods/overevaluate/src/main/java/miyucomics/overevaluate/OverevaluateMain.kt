package miyucomics.overevaluate

import at.petrak.hexcasting.common.lib.HexRegistries
import miyucomics.overevaluate.actions.jumble.JumbleIota
import miyucomics.overevaluate.frames.*
import miyucomics.overevaluate.utils.UserData
import net.minecraft.resources.ResourceLocation
import net.neoforged.fml.ModContainer
import net.neoforged.fml.common.Mod
import net.neoforged.neoforge.registries.RegisterEvent

@Mod(OverevaluateMain.MOD_ID)
class OverevaluateMain(container: ModContainer) {
	init {
		container.eventBus!!.addListener { event: RegisterEvent ->
			event.register(HexRegistries.ACTION) { helper ->
				OverevaluateActions.init()
				OverevaluateActions.actions.forEach { (id, entry) -> helper.register(id, entry) }
			}
			event.register(HexRegistries.SPECIAL_HANDLER) { helper ->
				OverevaluateActions.init()
				OverevaluateActions.specialHandlers.forEach { (id, factory) -> helper.register(id, factory) }
			}
			event.register(HexRegistries.CONTINUATION_TYPE) { helper ->
				helper.register(id("apep"), ApepFrame.TYPE)
				helper.register(id("athena"), AthenaFrame.TYPE)
				helper.register(id("nephthys"), NephthysFrame.TYPE)
				helper.register(id("sisyphus"), SisyphusFrame.TYPE)
				helper.register(id("themis"), ThemisFrame.TYPE)
			}
			event.register(HexRegistries.IOTA_TYPE) { helper ->
				helper.register(id("jumble"), JumbleIota.TYPE)
			}
			// Hex Casting 0.12: replaces CastingImage.userData (see utils/UserData.kt)
			event.register(HexRegistries.IMAGE_COMPONENT) { helper ->
				helper.register(id("user_data"), UserData.TYPE)
			}
		}
	}

	companion object {
		const val MOD_ID: String = "overevaluate"
		fun id(string: String): ResourceLocation = ResourceLocation.fromNamespaceAndPath(MOD_ID, string)
	}
}
