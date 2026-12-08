package miyucomics.hexical

import miyucomics.hexical.init.*
import miyucomics.hexical.misc.ClientStorage
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.IEventBus
import net.neoforged.fml.common.Mod
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent
import net.neoforged.neoforge.client.event.ClientTickEvent
import net.neoforged.neoforge.common.NeoForge

// NeoForge client entrypoint (was a Fabric ClientModInitializer)
@Mod(HexicalMain.MOD_ID, dist = [Dist.CLIENT])
class HexicalClient(modBus: IEventBus) {
	init {
		modBus.addListener { event: FMLClientSetupEvent ->
			event.enqueueWork {
				HexicalRenderLayers.clientInit()
				HexicalBlocksClient.clientInit()
			}
		}
		modBus.addListener(miyucomics.hexical.feature.media_jar.MediaJarItemExtensions::register)
		HexicalEntitiesClient.clientInit(modBus)
		// Client hooks touch Hexical's items, so they wait for the same point as the content (see HexicalRegistrar)
		HexicalHooksClient.modBus = modBus
		miyucomics.hexical.neoforge.HexicalRegistrar.beforeFirstRegister { HexicalHooksClient.init(modBus) }
		HexicalKeybinds.clientInit(modBus)
		HexicalParticlesClient.clientInit(modBus)

		NeoForge.EVENT_BUS.addListener { _: ClientTickEvent.Post -> ClientStorage.ticks += 1 }
	}
}
