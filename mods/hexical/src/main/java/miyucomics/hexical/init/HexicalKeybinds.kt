package miyucomics.hexical.init

import net.minecraft.client.KeyMapping
import org.lwjgl.glfw.GLFW

object HexicalKeybinds {
	val TELEPATHY_KEYBIND = KeyMapping("key.hexical.telepathy", GLFW.GLFW_KEY_G, "key.categories.hexical")
	val EVOKE_KEYBIND = KeyMapping("key.hexical.evoke", GLFW.GLFW_KEY_R, "key.categories.hexical")

	fun clientInit(modBus: net.neoforged.bus.api.IEventBus) {
		modBus.addListener { event: net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent ->
			event.register(EVOKE_KEYBIND)
			event.register(TELEPATHY_KEYBIND)
		}
	}
}