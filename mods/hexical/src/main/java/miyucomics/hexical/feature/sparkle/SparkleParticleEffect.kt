package miyucomics.hexical.feature.sparkle

import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import io.netty.buffer.ByteBuf
import miyucomics.hexical.init.HexicalParticles
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.util.ExtraCodecs
import org.joml.Vector3f

// NeoForge 1.21.1 port: particle options are described by codecs instead of read/write/asString.
class SparkleParticleEffect(val color: Vector3f, val lifespan: Int) : ParticleOptions {
	override fun getType() = HexicalParticles.SPARKLE_PARTICLE

	companion object {
		@JvmField
		val CODEC: MapCodec<SparkleParticleEffect> = RecordCodecBuilder.mapCodec { inst ->
			inst.group(
				ExtraCodecs.VECTOR3F.fieldOf("color").forGetter(SparkleParticleEffect::color),
				Codec.INT.fieldOf("lifespan").forGetter(SparkleParticleEffect::lifespan)
			).apply(inst, ::SparkleParticleEffect)
		}

		@JvmField
		val STREAM_CODEC: StreamCodec<ByteBuf, SparkleParticleEffect> = StreamCodec.composite(
			ByteBufCodecs.VECTOR3F, SparkleParticleEffect::color,
			ByteBufCodecs.VAR_INT, SparkleParticleEffect::lifespan,
			::SparkleParticleEffect
		)
	}
}
