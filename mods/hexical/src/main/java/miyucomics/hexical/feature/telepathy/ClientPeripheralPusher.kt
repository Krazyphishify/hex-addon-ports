package miyucomics.hexical.feature.telepathy

import miyucomics.hexical.init.HexicalKeybinds
import miyucomics.hexical.misc.InitHook
import net.neoforged.neoforge.client.event.ClientTickEvent
import net.neoforged.neoforge.client.event.InputEvent
import net.neoforged.neoforge.common.NeoForge
import miyucomics.hexical.neoforge.fabric.ClientPlayNetworking
import miyucomics.hexical.neoforge.fabric.PacketByteBufs
import net.minecraft.client.Minecraft

object ClientPeripheralPusher : InitHook() {
	private var previousState = mutableMapOf<String, Boolean>()

	override fun init() {
		// NeoForge 1.21.1 port: Fabric's END_CLIENT_TICK is NeoForge's ClientTickEvent.Post
		NeoForge.EVENT_BUS.addListener { _: ClientTickEvent.Post ->
			val client = Minecraft.getInstance()
			if (client.player == null)
				return@addListener

			for (key in listOf(client.options.keyUp, client.options.keyLeft, client.options.keyRight, client.options.keyDown, client.options.keyJump, client.options.keyShift, client.options.keyUse, client.options.keyAttack, client.options.keySprint, HexicalKeybinds.TELEPATHY_KEYBIND, HexicalKeybinds.EVOKE_KEYBIND)) {
				if (previousState[key.name] != key.isDown) {
					val channel = when (key.isDown) {
						true -> ServerPeripheralReceiver.PRESSED_KEY_CHANNEL
						false -> ServerPeripheralReceiver.RELEASED_KEY_CHANNEL
					}
					ClientPlayNetworking.tell(channel, PacketByteBufs.create().also { it.writeUtf(key.name) })
					previousState[key.name] = key.isDown
				}
			}
		}

		// NeoForge 1.21.1 port: was Hex's Fabric MouseScrollCallback; cancelling the event swallows the scroll
		NeoForge.EVENT_BUS.addListener { event: InputEvent.MouseScrollingEvent ->
			if (HexicalKeybinds.TELEPATHY_KEYBIND.isDown) {
				val buf = PacketByteBufs.create()
				buf.writeInt(event.scrollDeltaY.toInt())
				ClientPlayNetworking.tell(ServerPeripheralReceiver.SCROLL_CHANNEL, buf)
				event.isCanceled = true
			}
		}
	}
}