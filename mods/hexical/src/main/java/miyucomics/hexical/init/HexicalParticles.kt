package miyucomics.hexical.init

import com.mojang.serialization.MapCodec
import miyucomics.hexical.HexicalMain
import miyucomics.hexical.feature.sparkle.SparkleParticleEffect
import miyucomics.hexical.feature.zap.ZapParticleEffect
import miyucomics.hexical.neoforge.HexicalRegistrar
import net.minecraft.core.particles.ParticleType
import net.minecraft.core.particles.SimpleParticleType
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.StreamCodec

object HexicalParticles {
	val CONFETTI_PARTICLE: SimpleParticleType = SimpleParticleType(true)
	val SPARKLE_PARTICLE: ParticleType<SparkleParticleEffect> = complex(SparkleParticleEffect.CODEC, SparkleParticleEffect.STREAM_CODEC)
	val ZAP_PARTICLE: ParticleType<ZapParticleEffect> = complex(ZapParticleEffect.CODEC, ZapParticleEffect.STREAM_CODEC)

	private fun <T : net.minecraft.core.particles.ParticleOptions> complex(codec: MapCodec<T>, streamCodec: StreamCodec<in RegistryFriendlyByteBuf, T>) =
		object : ParticleType<T>(false) {
			override fun codec() = codec
			@Suppress("UNCHECKED_CAST")
			override fun streamCodec() = streamCodec as StreamCodec<in RegistryFriendlyByteBuf, T>
		}

	fun init() {
		HexicalRegistrar.register(BuiltInRegistries.PARTICLE_TYPE, HexicalMain.id("confetti"), CONFETTI_PARTICLE)
		HexicalRegistrar.register(BuiltInRegistries.PARTICLE_TYPE, HexicalMain.id("sparkle"), SPARKLE_PARTICLE)
		HexicalRegistrar.register(BuiltInRegistries.PARTICLE_TYPE, HexicalMain.id("zap"), ZAP_PARTICLE)
	}
}
