package miyucomics.hexical.feature.telepathy

import miyucomics.hexical.HexicalMain
import miyucomics.hexical.feature.evocation.ServerEvocationManager
import miyucomics.hexical.misc.InitHook
import miyucomics.hexical.neoforge.fabric.ServerPlayNetworking
import net.minecraft.resources.ResourceLocation

object ServerPeripheralReceiver : InitHook() {
	val PRESSED_KEY_CHANNEL: ResourceLocation = HexicalMain.id("press_key")
	val RELEASED_KEY_CHANNEL: ResourceLocation = HexicalMain.id("release_key")
	val SCROLL_CHANNEL: ResourceLocation = HexicalMain.id("scroll")

	override fun init() {
		ServerPlayNetworking.registerGlobalReceiver(PRESSED_KEY_CHANNEL) { server, player, _, buf, _ ->
			val key = buf.readUtf()
			player.serverKeybindActive()[key] = true
			player.serverKeybindDuration()[key] = 0
			if (key == "key.hexical.telepathy")
				player.serverScroll = 0
			if (key == "key.hexical.evoke")
				ServerEvocationManager.startEvocation(player, server)
		}

		ServerPlayNetworking.registerGlobalReceiver(RELEASED_KEY_CHANNEL) { server, player, _, buf, _ ->
			val key = buf.readUtf()
			player.serverKeybindActive()[key] = false
			player.serverKeybindDuration()[key] = 0
			if (key == "key.hexical.evoke")
				ServerEvocationManager.endEvocation(player, server)
		}

		ServerPlayNetworking.registerGlobalReceiver(SCROLL_CHANNEL) { _, player, _, buf, _ ->
			player.serverScroll += buf.readInt()
		}
	}
}