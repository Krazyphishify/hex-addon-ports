@file:JvmName("FabricNetShims")
package miyucomics.hexical.neoforge.fabric

import miyucomics.hexical.neoforge.Net
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.network.protocol.Packet
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.MinecraftServer
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.phys.Vec3

// NeoForge 1.21.1 port: stand-ins with the shapes of the Fabric API networking classes upstream used, backed by
// NeoForge payloads (see Net). Unused handler/responseSender arguments are always null.

object PacketByteBufs {
	@JvmStatic fun create(): FriendlyByteBuf = Net.create()
}

object ServerPlayNetworking {
	@JvmStatic
	fun registerGlobalReceiver(id: ResourceLocation, handler: (MinecraftServer, ServerPlayer, Any?, FriendlyByteBuf, Any?) -> Unit) {
		Net.registerServerReceiver(id) { player, buf -> handler(player.server, player, null, buf, null) }
	}

	@JvmStatic fun send(player: ServerPlayer, id: ResourceLocation, buf: FriendlyByteBuf) = Net.sendToPlayer(player, id, buf)
	@JvmStatic fun tell(player: ServerPlayer, id: ResourceLocation, buf: FriendlyByteBuf) = Net.sendToPlayer(player, id, buf)
	@JvmStatic fun createS2CPacket(id: ResourceLocation, buf: FriendlyByteBuf): Packet<*> = Net.createS2CPacket(id, buf)

	/**
	 * Sends to the players within 32 blocks of a point. Upstream did this with ServerLevel.sendParticles(player, false, ...)
	 * carrying a custom packet; that method is private in 1.21, so this repeats its distance check.
	 */
	@JvmStatic
	fun sendNear(world: ServerLevel, x: Double, y: Double, z: Double, id: ResourceLocation, buf: FriendlyByteBuf) {
		for (player in world.players())
			if (player.blockPosition().closerToCenterThan(Vec3(x, y, z), 32.0))
				Net.sendToPlayer(player, id, buf)
	}
}
