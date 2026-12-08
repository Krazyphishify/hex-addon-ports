package org.agent.hexstruction

import at.petrak.hexcasting.common.lib.HexRegistries
import net.minecraft.resources.ResourceLocation
import net.neoforged.fml.ModContainer
import net.neoforged.fml.common.Mod
import net.neoforged.fml.config.ModConfig
import net.neoforged.neoforge.common.NeoForge
import net.neoforged.neoforge.event.RegisterCommandsEvent
import net.neoforged.neoforge.registries.RegisterEvent
import org.agent.hexstruction.config.HexstructionConfig
import org.agent.hexstruction.registry.HexstructionActions
import org.agent.hexstruction.registry.HexstructionCommands
import org.agent.hexstruction.registry.HexstructionIotaTypes
import org.apache.logging.log4j.LogManager
import org.apache.logging.log4j.Logger

/**
 * NeoForge entry point. Upstream was an Architectury multiloader project with the shared code in
 * `common`; the port is one NeoForge module. Its Cloth/AutoConfig config with a custom sync packet is a
 * NeoForge server config, which NeoForge syncs to clients itself.
 */
@Mod(Hexstruction.MODID)
class Hexstruction(container: ModContainer) {
    init {
        container.registerConfig(ModConfig.Type.SERVER, HexstructionConfig.SPEC)
        container.eventBus!!.addListener { event: RegisterEvent ->
            event.register(HexRegistries.ACTION) { helper -> HexstructionActions.init { id, entry -> helper.register(id, entry) } }
            event.register(HexRegistries.IOTA_TYPE) { helper -> HexstructionIotaTypes.init { id, type -> helper.register(id, type) } }
        }
        NeoForge.EVENT_BUS.addListener { event: RegisterCommandsEvent -> HexstructionCommands.register(event.dispatcher) }
    }

    companion object {
        const val MODID = "hexstruction"
        @JvmField
        val LOGGER: Logger = LogManager.getLogger(MODID)
        @JvmStatic
        fun id(path: String): ResourceLocation = ResourceLocation.fromNamespaceAndPath(MODID, path)
    }
}
