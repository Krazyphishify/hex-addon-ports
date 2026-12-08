package miyucomics.hexical.neoforge.fabric

import net.minecraft.resources.ResourceLocation
import net.minecraft.server.packs.PackType
import net.minecraft.server.packs.resources.ResourceManager
import net.minecraft.server.packs.resources.ResourceManagerReloadListener
import net.neoforged.neoforge.common.NeoForge
import net.neoforged.neoforge.event.AddReloadListenerEvent

/**
 * NeoForge 1.21.1 port: minimal stand-ins for Fabric's ResourceManagerHelper and
 * SimpleSynchronousResourceReloadListener. Server data listeners are added through NeoForge's AddReloadListenerEvent.
 */
interface SimpleSynchronousResourceReloadListener : ResourceManagerReloadListener {
	fun getFabricId(): ResourceLocation
	fun reload(manager: ResourceManager)
	override fun onResourceManagerReload(manager: ResourceManager) = reload(manager)
}

class ResourceManagerHelper private constructor() {
	fun registerReloadListener(listener: SimpleSynchronousResourceReloadListener) {
		serverListeners.add(listener)
	}

	companion object {
		private val serverListeners = mutableListOf<SimpleSynchronousResourceReloadListener>()
		private val SERVER = ResourceManagerHelper()

		init {
			NeoForge.EVENT_BUS.addListener { event: AddReloadListenerEvent -> serverListeners.forEach(event::addListener) }
		}

		@JvmStatic
		fun get(type: PackType): ResourceManagerHelper {
			require(type == PackType.SERVER_DATA) { "Only server data reload listeners are supported by this port" }
			return SERVER
		}
	}
}
