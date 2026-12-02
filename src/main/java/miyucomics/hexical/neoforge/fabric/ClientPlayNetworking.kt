package miyucomics.hexical.neoforge.fabric

import miyucomics.hexical.neoforge.Net
import net.minecraft.client.Minecraft
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.resources.ResourceLocation

/** NeoForge 1.21.1 port: client-only stand-in for Fabric's ClientPlayNetworking, backed by Net. */
object ClientPlayNetworking {
	@JvmStatic
	fun registerGlobalReceiver(id: ResourceLocation, handler: (Minecraft, Any?, FriendlyByteBuf, Any?) -> Unit) {
		Net.registerClientReceiver(id) { buf -> handler(Minecraft.getInstance(), null, buf, null) }
	}

	@JvmStatic fun send(id: ResourceLocation, buf: FriendlyByteBuf) = Net.sendToServer(id, buf)
	@JvmStatic fun tell(id: ResourceLocation, buf: FriendlyByteBuf) = Net.sendToServer(id, buf)
}
