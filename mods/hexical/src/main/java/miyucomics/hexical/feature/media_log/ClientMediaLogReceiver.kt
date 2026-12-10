package miyucomics.hexical.feature.media_log

import miyucomics.hexical.misc.ClientStorage
import miyucomics.hexical.misc.InitHook
import miyucomics.hexical.neoforge.fabric.ClientPlayNetworking

object ClientMediaLogReceiver : InitHook() {
	override fun init() {
		ClientPlayNetworking.registerGlobalReceiver(MediaLogField.MEDIA_LOG_CHANNEL) { client, _, packet, _ ->
			val tag = packet.readNbt() ?: return@registerGlobalReceiver
			client.execute { ClientStorage.mediaLog = MediaLogField().also { it.fromNbt(tag) } }
		}
	}
}
