@file:JvmName("HexDebugClientAbstractions")
@file:Suppress("UNUSED_PARAMETER")

package gay.`object`.hexdebug

import net.minecraft.client.Minecraft

// upstream: @ExpectPlatform; the Forge implementation did nothing (Hexical's key events are Fabric-only)
fun sendHexicalKeyEvent(client: Minecraft, keyCode: Int, scanCode: Int, isPressed: Boolean) {}
