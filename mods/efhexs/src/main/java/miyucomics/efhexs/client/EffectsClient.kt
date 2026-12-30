package miyucomics.efhexs.client

import miyucomics.efhexs.network.ItemPickupPayload
import miyucomics.efhexs.network.ParticleEffectPayload
import miyucomics.efhexs.network.SoundEffectPayload
import net.minecraft.client.Minecraft
import net.minecraft.client.particle.ItemPickupParticle
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.world.entity.item.ItemEntity

/** Applies the effects the server sends (upstream's Serializer.apply methods). */
object EffectsClient {
	fun particle(p: ParticleEffectPayload) {
		val mc = Minecraft.getInstance()
		// created with zero speed and then given the exact velocity, as upstream did
		val particle = mc.particleEngine.createParticle(p.options, p.position.x, p.position.y, p.position.z, 0.0, 0.0, 0.0)
		particle?.setParticleSpeed(p.velocity.x, p.velocity.y, p.velocity.z)
	}

	fun sound(p: SoundEffectPayload) {
		val level = Minecraft.getInstance().level ?: return
		// sounds outside the registry (like ExtraSounds' generated ones) still play by their ID
		val event = BuiltInRegistries.SOUND_EVENT.get(p.sound) ?: SoundEvent.createVariableRangeEvent(p.sound)
		level.playLocalSound(p.position.x, p.position.y, p.position.z, event, SoundSource.MASTER, p.volume, p.pitch, false)
	}

	fun itemPickup(p: ItemPickupPayload) {
		val mc = Minecraft.getInstance()
		val level = mc.level ?: return
		val receiver = level.getEntity(p.receiver) ?: return
		val item = ItemEntity(level, p.position.x, p.position.y, p.position.z, p.stack)
		mc.particleEngine.add(ItemPickupParticle(mc.entityRenderDispatcher, mc.renderBuffers(), level, item, receiver))
	}
}
