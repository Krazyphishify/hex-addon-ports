package miyucomics.efhexs.client

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap
import miyucomics.efhexs.c2s.SoundC2S
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.ResourceLocation
import miyucomics.efhexs.network.ParticlesPayload
import miyucomics.efhexs.network.SoundsPayload
import net.minecraft.client.particle.Particle
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.world.phys.Vec3
import net.neoforged.neoforge.network.PacketDistributor

object ClientState {
	// last 16 unique particle types / sounds (by sound event), newest last
	private val particles = ArrayList<ResourceLocation>()
	private val sounds = ArrayList<SoundC2S>()
	private var particlesChanged = false
	private var soundsChanged = false

	@JvmStatic
	fun pushParticle(type: ParticleOptions) {
		val id = BuiltInRegistries.PARTICLE_TYPE.getKey(type.type) ?: return
		if (particles.lastOrNull() == id) return
		particles.remove(id)
		particles.add(id)
		if (particles.size > 16) particles.removeAt(0)
		particlesChanged = true
	}

	fun pushSound(sound: SoundC2S) {
		sounds.removeIf { it.type == sound.type }
		sounds.add(sound)
		if (sounds.size > 16) sounds.removeAt(0)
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
	}
}
