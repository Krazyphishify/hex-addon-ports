package miyucomics.efhexs

import at.petrak.hexcasting.common.lib.HexRegistries
import miyucomics.efhexs.iotas.SoundIota
import miyucomics.efhexs.network.EfhexsNetworking
import net.minecraft.resources.ResourceLocation
import net.neoforged.fml.ModContainer
import net.neoforged.fml.common.Mod
import net.neoforged.neoforge.registries.RegisterEvent

@Mod(EfhexsMain.MOD_ID)
class EfhexsMain(container: ModContainer) {
	init {
		val bus = container.eventBus!!
		bus.addListener { event: RegisterEvent ->
			event.register(HexRegistries.ACTION) { helper ->
				EfhexsActions.init { id, entry -> helper.register(id, entry) }
			}
			// Not registered in the Fabric original; Hex Casting 0.12 needs every iota type registered
			// to sync the stack to the client
			event.register(HexRegistries.IOTA_TYPE) { helper ->
				helper.register(id("sound"), SoundIota.TYPE)
			}
			// Haunt's target list (upstream: CastingImage.userData "efhexs_targets")
			event.register(HexRegistries.IMAGE_COMPONENT) { helper ->
				helper.register(id("targets"), miyucomics.efhexs.misc.Targets.TYPE)
			}
		}
		bus.addListener(EfhexsNetworking::register)
	}

	companion object {
		const val MOD_ID = "efhexs"
		fun id(string: String): ResourceLocation = ResourceLocation.fromNamespaceAndPath(MOD_ID, string)
	}
}
