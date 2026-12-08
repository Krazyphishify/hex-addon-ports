package dev.kineticcat.hexportation

import at.petrak.hexcasting.common.lib.HexRegistries
import dev.kineticcat.hexportation.api.casting.iota.HexportationIotaTypes
import dev.kineticcat.hexportation.casting.HexportationPatternRegistry
import net.minecraft.resources.ResourceLocation
import net.neoforged.fml.ModContainer
import net.neoforged.fml.common.Mod
import net.neoforged.neoforge.registries.RegisterEvent
import org.apache.logging.log4j.LogManager
import org.apache.logging.log4j.Logger

/**
 * NeoForge entry point. Upstream was an Architectury project whose working code lived in the Fabric
 * module (the Forge module only had an empty config); this port is a single NeoForge module.
 */
@Mod(Hexportation.MOD_ID)
class Hexportation(container: ModContainer) {
	init {
		container.eventBus!!.addListener { event: RegisterEvent ->
			event.register(HexRegistries.ACTION) { helper -> HexportationPatternRegistry.init { id, entry -> helper.register(id, entry) } }
			event.register(HexRegistries.IOTA_TYPE) { helper -> HexportationIotaTypes.init { id, type -> helper.register(id, type) } }
		}
	}

	companion object {
		const val MOD_ID = "hexportation"
		@JvmField
		val LOGGER: Logger = LogManager.getLogger(MOD_ID)
		@JvmStatic
		fun id(string: String): ResourceLocation = ResourceLocation.fromNamespaceAndPath(MOD_ID, string)
	}
}
