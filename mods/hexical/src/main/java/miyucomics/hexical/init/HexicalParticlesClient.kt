package miyucomics.hexical.init

import miyucomics.hexical.feature.confetti.ConfettiParticle
import miyucomics.hexical.feature.sparkle.SparkleParticle
import miyucomics.hexical.feature.zap.ZapParticle

object HexicalParticlesClient {
	fun clientInit(modBus: net.neoforged.bus.api.IEventBus) {
		modBus.addListener { event: net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent ->
			event.registerSpriteSet(HexicalParticles.CONFETTI_PARTICLE, ConfettiParticle::Factory)
			event.registerSpriteSet(HexicalParticles.SPARKLE_PARTICLE, SparkleParticle::Factory)
			event.registerSpriteSet(HexicalParticles.ZAP_PARTICLE, ZapParticle::Factory)
		}
	}
}