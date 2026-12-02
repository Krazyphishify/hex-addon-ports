package miyucomics.efhexs.client

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap
import miyucomics.efhexs.c2s.ParticleC2S
import miyucomics.efhexs.c2s.SoundC2S
import miyucomics.efhexs.misc.RingBuffer
import miyucomics.efhexs.network.ParticlesPayload
import miyucomics.efhexs.network.SoundsPayload
import net.minecraft.client.particle.Particle
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.world.phys.Vec3
import net.neoforged.neoforge.network.PacketDistributor

object ClientState {
	private var incrementingID = 0L
	private val particleLookup = Long2ObjectOpenHashMap<Particle>()
	private val particles = RingBuffer<ParticleC2S>(128)
	private val sounds = RingBuffer<SoundC2S>(128)
	private var particlesChanged = false
	private var soundsChanged = false

	@JvmStatic
	fun pushParticle(type: ParticleOptions, particle: Particle) {
		particles.add(ParticleC2S(type.type, Vec3(particle.x, particle.y, particle.z), Vec3(particle.xd, particle.yd, particle.zd), particle.age, incrementingID))
		particleLookup[incrementingID] = particle
		incrementingID += 1
		particlesChanged = true
	}

	fun pushSound(sound: SoundC2S) {
		sounds.add(sound)
		soundsChanged = true
	}

	fun tick() {
		if (particlesChanged) {
			PacketDistributor.sendToServer(ParticlesPayload(particles.toList()))
			particlesChanged = false
		}
		if (soundsChanged) {
			PacketDistributor.sendToServer(SoundsPayload(sounds.toList()))
			soundsChanged = false
		}
		particleLookup.values.removeIf { !it.isAlive }
	}
}
