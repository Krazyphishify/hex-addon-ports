package miyucomics.efhexs.network

import miyucomics.efhexs.EfhexsMain
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.ItemStack
import net.minecraft.world.phys.Vec3
import org.joml.Vector3f

// Server -> client effects. Upstream batched these per chunk into one "efhexs:effects" stream with
// its own serializer enum; on NeoForge each effect is a payload, and particle options of every kind
// (simple, dust, block, item, potion, Hex's conjure) share vanilla's ParticleTypes.STREAM_CODEC.

private val VEC3: StreamCodec<RegistryFriendlyByteBuf, Vec3> =
	ByteBufCodecs.VECTOR3F.map({ Vec3(it) }, { it.toVector3f() }).cast()

data class ParticleEffectPayload(val options: ParticleOptions, val position: Vec3, val velocity: Vec3) : CustomPacketPayload {
	override fun type() = TYPE
	companion object {
		val TYPE = CustomPacketPayload.Type<ParticleEffectPayload>(EfhexsMain.id("particle_effect"))
		val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, ParticleEffectPayload> = StreamCodec.composite(
			ParticleTypes.STREAM_CODEC, ParticleEffectPayload::options,
			VEC3, ParticleEffectPayload::position,
			VEC3, ParticleEffectPayload::velocity,
			::ParticleEffectPayload
		)
	}
}

data class SoundEffectPayload(val sound: ResourceLocation, val position: Vec3, val volume: Float, val pitch: Float) : CustomPacketPayload {
	override fun type() = TYPE
	companion object {
		val TYPE = CustomPacketPayload.Type<SoundEffectPayload>(EfhexsMain.id("sound_effect"))
		val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, SoundEffectPayload> = StreamCodec.composite(
			ResourceLocation.STREAM_CODEC.cast(), SoundEffectPayload::sound,
			VEC3, SoundEffectPayload::position,
			ByteBufCodecs.FLOAT.cast(), SoundEffectPayload::volume,
			ByteBufCodecs.FLOAT.cast(), SoundEffectPayload::pitch,
			::SoundEffectPayload
		)
	}
}

data class ItemPickupPayload(val stack: ItemStack, val position: Vec3, val receiver: Int) : CustomPacketPayload {
	override fun type() = TYPE
	companion object {
		val TYPE = CustomPacketPayload.Type<ItemPickupPayload>(EfhexsMain.id("item_pickup"))
		val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, ItemPickupPayload> = StreamCodec.composite(
			ItemStack.STREAM_CODEC, ItemPickupPayload::stack,
			VEC3, ItemPickupPayload::position,
			ByteBufCodecs.VAR_INT.cast(), ItemPickupPayload::receiver,
			::ItemPickupPayload
		)
	}
}
