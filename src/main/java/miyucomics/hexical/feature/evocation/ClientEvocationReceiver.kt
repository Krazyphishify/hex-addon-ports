package miyucomics.hexical.feature.evocation

import miyucomics.hexical.misc.InitHook
import miyucomics.hexical.neoforge.fabric.ClientPlayNetworking

object ClientEvocationReceiver : InitHook() {
	override fun init() {
		ClientPlayNetworking.registerGlobalReceiver(ServerEvocationManager.START_EVOKE_CHANNEL) { client, _, packet, _ ->
			val player = client.level!!.getPlayerByUUID(packet.readUUID()) ?: return@registerGlobalReceiver
			player.evocationActive = true
		}

		ClientPlayNetworking.registerGlobalReceiver(ServerEvocationManager.END_EVOKING_CHANNEL) { client, _, packet, _ ->
			val player = client.level!!.getPlayerByUUID(packet.readUUID()) ?: return@registerGlobalReceiver
			player.evocationActive = false
		}
	}
}