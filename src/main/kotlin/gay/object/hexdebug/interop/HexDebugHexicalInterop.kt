package gay.`object`.hexdebug.interop

import miyucomics.hexical.feature.telepathy.ServerPeripheralReceiver
import miyucomics.hexical.init.HexicalKeybinds
import miyucomics.hexical.neoforge.fabric.ClientPlayNetworking
import miyucomics.hexical.neoforge.fabric.PacketByteBufs
import net.minecraft.client.KeyMapping
import net.minecraft.client.Minecraft

/**
 * NeoForge 1.21.1 port of upstream's FabricHexDebugHexicalInterop, written against the Hexical NeoForge port.
 * Only loaded when Hexical is installed (see sendHexicalKeyEvent).
 *
 * Sends Hexical telepathy key presses while the splicing table is open, since Hexical only polls keys outside GUIs.
 * Upstream also opened the hex book with Hexical's OPEN_HEXBOOK keybind; the Hexical version that was ported has no
 * such keybind, so that part is left out.
 */
object HexDebugHexicalInterop {
    private val previousState = mutableMapOf<String, Boolean>()

    fun sendKeyEvent(client: Minecraft, keyCode: Int, scanCode: Int, isPressed: Boolean) {
        if (client.player == null) return
        val key = getTelepathyKey(client, keyCode, scanCode) ?: return

        if (previousState[key.name] != isPressed) {
            previousState[key.name] = isPressed
            val channel = when (isPressed) {
                true -> ServerPeripheralReceiver.PRESSED_KEY_CHANNEL
                false -> ServerPeripheralReceiver.RELEASED_KEY_CHANNEL
            }
            ClientPlayNetworking.tell(channel, PacketByteBufs.create().also { it.writeUtf(key.name) })
        }
    }

    private fun getTelepathyKey(client: Minecraft, keyCode: Int, scanCode: Int): KeyMapping? {
        for (key in arrayOf(
            client.options.keyUp,
            client.options.keyLeft,
            client.options.keyRight,
            client.options.keyDown,
            client.options.keyJump,
            client.options.keyShift,
            client.options.keyUse,
            client.options.keyAttack,
            HexicalKeybinds.TELEPATHY_KEYBIND,
            // omitted evocation (as upstream)
        )) {
            if (key.matches(keyCode, scanCode)) return key
        }
        return null
    }
}
