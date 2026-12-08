package miyucomics.hexical.feature.zap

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
class ZapParticleEffect(val offset: Vector3f, val color: Vector3f) : ParticleOptions {
	override fun getType() = HexicalParticles.ZAP_PARTICLE

	companion object {
		@JvmField
		val CODEC: MapCodec<ZapParticleEffect> = RecordCodecBuilder.mapCodec { inst ->
			inst.group(
				ExtraCodecs.VECTOR3F.fieldOf("offset").forGetter(ZapParticleEffect::offset),
				ExtraCodecs.VECTOR3F.fieldOf("color").forGetter(ZapParticleEffect::color)
			).apply(inst, ::ZapParticleEffect)
		}

		@JvmField
		val STREAM_CODEC: StreamCodec<ByteBuf, ZapParticleEffect> = StreamCodec.composite(
			ByteBufCodecs.VECTOR3F, ZapParticleEffect::offset,
			ByteBufCodecs.VECTOR3F, ZapParticleEffect::color,
			::ZapParticleEffect
		)
	}
}
