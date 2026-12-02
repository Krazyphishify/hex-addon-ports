package miyucomics.hexical.feature.confetti

import miyucomics.hexical.HexicalMain
import miyucomics.hexical.neoforge.fabric.PacketByteBufs
import miyucomics.hexical.neoforge.fabric.ServerPlayNetworking
import net.minecraft.server.level.ServerLevel
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.phys.Vec3

object ConfettiHelper {
	val CONFETTI_CHANNEL: ResourceLocation = HexicalMain.id("confetti")

	fun spawn(world: ServerLevel, pos: Vec3, dir: Vec3, speed: Double) {
		val packet = PacketByteBufs.create()
		packet.writeLong(HexicalMain.RANDOM.nextLong())
		packet.writeDouble(pos.x)
		packet.writeDouble(pos.y)
		packet.writeDouble(pos.z)
		packet.writeDouble(dir.x)
		packet.writeDouble(dir.y)
		packet.writeDouble(dir.z)
		packet.writeDouble(speed)
		ServerPlayNetworking.sendNear(world, pos.x, pos.y, pos.z, CONFETTI_CHANNEL, packet)
	}
}