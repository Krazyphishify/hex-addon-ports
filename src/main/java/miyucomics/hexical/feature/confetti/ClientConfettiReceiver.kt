package miyucomics.hexical.feature.confetti

import miyucomics.hexical.init.HexicalParticles
import miyucomics.hexical.misc.InitHook
import miyucomics.hexical.neoforge.fabric.ClientPlayNetworking
import net.minecraft.sounds.SoundSource
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.phys.Vec3
import kotlin.random.Random

object ClientConfettiReceiver : InitHook() {
	override fun init() {
		ClientPlayNetworking.registerGlobalReceiver(ConfettiHelper.CONFETTI_CHANNEL) { client, _, packet, _ ->
			val random = Random(packet.readLong())
			val pos = Vec3(packet.readDouble(), packet.readDouble(), packet.readDouble())
			val dir = Vec3(packet.readDouble(), packet.readDouble(), packet.readDouble())
			val speed = packet.readDouble()
			client.execute {
				client.level!!.playLocalSound(pos.x, pos.y, pos.z, SoundEvents.FIREWORK_ROCKET_BLAST, SoundSource.MASTER, 1f, 1f, true)
				for (i in 0..99) {
					val alteredVelocity = if (dir == Vec3.ZERO) {
						Vec3.directionFromRotation(random.nextFloat() * 180f - 90f, random.nextFloat() * 360f).scale(speed)
					} else {
						dir.add(
							(random.nextDouble() * 2 - 1) / 5,
							(random.nextDouble() * 2 - 1) / 5,
							(random.nextDouble() * 2 - 1) / 5
						).scale((random.nextFloat() * 0.25 + 0.75) * speed)
					}
					client.level!!.addParticle(HexicalParticles.CONFETTI_PARTICLE, pos.x, pos.y, pos.z, alteredVelocity.x, alteredVelocity.y, alteredVelocity.z)
				}
			}
		}
	}
}