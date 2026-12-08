@file:JvmName("HexDebugClientAbstractions")
@file:Suppress("UNUSED_PARAMETER")

package gay.`object`.hexdebug

import net.minecraft.client.Minecraft

// upstream: @ExpectPlatform (Fabric-only). NeoForge port: forwards to the interop when the Hexical NeoForge port is
// installed. Only that port's class names are supported, so other Hexical builds are skipped with one log line.
private var hexicalInteropFailed = false

fun sendHexicalKeyEvent(client: Minecraft, keyCode: Int, scanCode: Int, isPressed: Boolean) {
    if (hexicalInteropFailed || !net.neoforged.fml.ModList.get().isLoaded("hexical")) return
    try {
        gay.`object`.hexdebug.interop.HexDebugHexicalInterop.sendKeyEvent(client, keyCode, scanCode, isPressed)
    } catch (e: LinkageError) {
        hexicalInteropFailed = true
        gay.`object`.hexdebug.HexDebug.LOGGER.error("Hexical splicing table interop needs the Hexical NeoForge port; disabling it", e)
    }
}
