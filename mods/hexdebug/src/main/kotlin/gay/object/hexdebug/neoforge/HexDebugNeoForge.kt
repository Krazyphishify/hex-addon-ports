package gay.`object`.hexdebug.neoforge

import gay.`object`.hexdebug.HexDebug
import gay.`object`.hexdebug.HexDebugClient
import gay.`object`.hexdebug.resources.splicing.SplicingTableIotasResourceReloadListener
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.IEventBus
import net.neoforged.fml.ModContainer
import net.neoforged.fml.common.Mod
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent
import net.neoforged.fml.event.lifecycle.FMLDedicatedServerSetupEvent
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent
import net.neoforged.neoforge.client.gui.IConfigScreenFactory

/** NeoForge entry point (upstream: the Forge module's HexDebugForge, minus the Architectury event-bus hookup). */
@Mod(HexDebug.MODID)
class HexDebugNeoForge(container: ModContainer) {
    init {
        modBus = container.eventBus!!
        modBus.addListener { _: FMLDedicatedServerSetupEvent -> HexDebug.initServer() }
        modBus.addListener(gay.`object`.hexdebug.networking.HexDebugNetworking::register)
        HexDebug.init()
    }

    companion object {
        lateinit var modBus: IEventBus
    }
}

@Mod(value = HexDebug.MODID, dist = [Dist.CLIENT])
class HexDebugNeoForgeClient(container: ModContainer) {
    init {
        val bus = container.eventBus!!
        bus.addListener { _: FMLClientSetupEvent -> HexDebugClient.init() }
        bus.addListener { event: RegisterClientReloadListenersEvent ->
            event.registerReloadListener(SplicingTableIotasResourceReloadListener)
        }
        container.registerExtensionPoint(IConfigScreenFactory::class.java, IConfigScreenFactory { _, parent -> HexDebugClient.getConfigScreen(parent) })
    }
}
