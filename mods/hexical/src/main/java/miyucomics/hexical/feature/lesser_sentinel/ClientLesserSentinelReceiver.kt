package miyucomics.hexical.feature.lesser_sentinel

import miyucomics.hexical.misc.ClientStorage
import miyucomics.hexical.misc.InitHook
import miyucomics.hexical.neoforge.fabric.ClientPlayNetworking
import net.minecraft.world.phys.Vec3

object ClientLesserSentinelReceiver : InitHook() {
	override fun init() {
		ClientPlayNetworking.registerGlobalReceiver(ServerLesserSentinelPusher.LESSER_SENTINEL_CHANNEL) { client, _, packet, _ ->
			val count = packet.readInt()
			val list = mutableListOf<Vec3>()

			repeat(count) {
				val x = packet.readDouble()
				val y = packet.readDouble()
				val z = packet.readDouble()
				list.add(Vec3(x, y, z))
			}

			client.execute {
				ClientStorage.lesserSentinels.clear()
				ClientStorage.lesserSentinels.addAll(list)
			}
		}
	}
}