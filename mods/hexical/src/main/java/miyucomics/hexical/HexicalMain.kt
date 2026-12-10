package miyucomics.hexical

import miyucomics.hexical.init.*
import miyucomics.hexical.neoforge.HexicalRegistrar
import miyucomics.hexical.neoforge.Net
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.RandomSource
import net.neoforged.bus.api.IEventBus
import net.neoforged.fml.common.Mod
import org.slf4j.Logger
import org.slf4j.LoggerFactory

// NeoForge entrypoint (was a Fabric ModInitializer). The init() calls queue their registrations, which
// HexicalRegistrar flushes from NeoForge's RegisterEvent.
@Mod(HexicalMain.MOD_ID)
class HexicalMain(modBus: IEventBus) {
	init {
		modBus.addListener(HexicalRegistrar::onRegister)
		modBus.addListener(Net::register)
		declareChannels()

		HexicalRegistrar.beforeFirstRegister {
			HexicalActions.init()
			HexicalAdvancements.init()
			HexicalBlocks.init()
			HexicalEntities.init()
			HexicalIota.init()
			HexicalItems.init()
			HexicalParticles.init()
			HexicalSounds.init()
			HexicalHooksServer.init()
			miyucomics.hexical.feature.spell_circle.HexicalImageComponents.init()
		}
		miyucomics.hexical.init.HexicalAttachments.init(modBus)
	}

	// NeoForge needs every payload type up front, on both sides
	private fun declareChannels() {
		for (s2c in listOf("lesser_sentinels", "confetti", "shader", "handbell", "toast", "start_evoking", "end_evoking", "media_log"))
			Net.declareS2C(id(s2c))
		for (c2s in listOf("charmed_item", "press_key", "release_key", "scroll"))
			Net.declareC2S(id(c2s))
	}

	companion object {
		const val MOD_ID: String = "hexical"
		@JvmField val LOGGER: Logger = LoggerFactory.getLogger("Hexical")
		@JvmField val RANDOM: RandomSource = RandomSource.create()
		@JvmStatic fun id(string: String): ResourceLocation = ResourceLocation.fromNamespaceAndPath(MOD_ID, string)
	}
}
