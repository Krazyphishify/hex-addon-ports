package miyucomics.efhexs.c2s

import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.ComponentSerialization
import net.minecraft.network.codec.StreamCodec
import net.minecraft.resources.ResourceLocation
import net.minecraft.sounds.SoundSource
import net.minecraft.world.phys.Vec3

data class SoundC2S(val type: ResourceLocation, val category: SoundSource, val position: Vec3, val volume: Double, val pitch: Double, val subtitle: Component) {
	companion object {
		// Used to save the sound iota (the subtitle used to be stored as a JSON string)
		val CODEC: Codec<SoundC2S> = RecordCodecBuilder.create { instance ->
			instance.group(
				ResourceLocation.CODEC.fieldOf("type").forGetter(SoundC2S::type),
				Codec.STRING.fieldOf("category").xmap(SoundSource::valueOf, SoundSource::name).forGetter(SoundC2S::category),
				Vec3.CODEC.fieldOf("position").forGetter(SoundC2S::position),
				Codec.DOUBLE.fieldOf("volume").forGetter(SoundC2S::volume),
				Codec.DOUBLE.fieldOf("pitch").forGetter(SoundC2S::pitch),
				ComponentSerialization.CODEC.fieldOf("subtitle").forGetter(SoundC2S::subtitle)
			).apply(instance, ::SoundC2S)
		}

		val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, SoundC2S> = StreamCodec.of(
			{ buf, s ->
				buf.writeResourceLocation(s.type)
				buf.writeVarInt(s.category.ordinal)
				buf.writeDouble(s.position.x); buf.writeDouble(s.position.y); buf.writeDouble(s.position.z)
				buf.writeDouble(s.volume)
				buf.writeDouble(s.pitch)
				ComponentSerialization.STREAM_CODEC.encode(buf, s.subtitle)
			},
			{ buf ->
				SoundC2S(
					buf.readResourceLocation(),
					SoundSource.entries[buf.readVarInt()],
					Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble()),
					buf.readDouble(),
					buf.readDouble(),
					ComponentSerialization.STREAM_CODEC.decode(buf)
				)
			}
		)
	}
}
