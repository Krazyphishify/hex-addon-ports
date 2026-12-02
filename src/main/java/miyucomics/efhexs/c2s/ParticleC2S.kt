package miyucomics.efhexs.c2s

import net.minecraft.core.particles.ParticleType
import net.minecraft.core.registries.Registries
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.world.phys.Vec3

data class ParticleC2S(val type: ParticleType<*>, val position: Vec3, val velocity: Vec3, val age: Int, val id: Long) {
	companion object {
		private val TYPE_CODEC: StreamCodec<RegistryFriendlyByteBuf, ParticleType<*>> = ByteBufCodecs.registry(Registries.PARTICLE_TYPE)

		val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, ParticleC2S> = StreamCodec.of(
			{ buf, p ->
				TYPE_CODEC.encode(buf, p.type)
				buf.writeDouble(p.position.x); buf.writeDouble(p.position.y); buf.writeDouble(p.position.z)
				buf.writeDouble(p.velocity.x); buf.writeDouble(p.velocity.y); buf.writeDouble(p.velocity.z)
				buf.writeVarInt(p.age)
				buf.writeLong(p.id)
			},
			{ buf ->
				ParticleC2S(
					TYPE_CODEC.decode(buf),
					Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble()),
					Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble()),
					buf.readVarInt(),
					buf.readLong()
				)
			}
		)
	}
}
