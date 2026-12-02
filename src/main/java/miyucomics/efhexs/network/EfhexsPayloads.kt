package miyucomics.efhexs.network

import miyucomics.efhexs.EfhexsMain
import net.minecraft.resources.ResourceLocation
import miyucomics.efhexs.c2s.SoundC2S
import miyucomics.efhexs.misc.PlayerEntityMinterface
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent
import net.neoforged.neoforge.network.handling.IPayloadContext

// Client -> server: the particle types and sounds the player has recently seen/heard (the last 16
// unique ones, as the book says), sent only when they change. The server keeps the last list.
private const val MAX_ENTRIES = 16

data class ParticlesPayload(val particles: List<ResourceLocation>) : CustomPacketPayload {
	override fun type() = TYPE
	companion object {
		val TYPE = CustomPacketPayload.Type<ParticlesPayload>(EfhexsMain.id("particles"))
		val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, ParticlesPayload> =
			ResourceLocation.STREAM_CODEC.apply(ByteBufCodecs.list(MAX_ENTRIES)).map(::ParticlesPayload, ParticlesPayload::particles).cast()
	}
}

data class SoundsPayload(val sounds: List<SoundC2S>) : CustomPacketPayload {
	override fun type() = TYPE
	companion object {
		val TYPE = CustomPacketPayload.Type<SoundsPayload>(EfhexsMain.id("sounds"))
		val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, SoundsPayload> =
			SoundC2S.STREAM_CODEC.apply(ByteBufCodecs.list(MAX_ENTRIES)).map(::SoundsPayload, SoundsPayload::sounds)
	}
}

object EfhexsNetworking {
	fun register(event: RegisterPayloadHandlersEvent) {
		val registrar = event.registrar("2")
		registrar.playToServer(ParticlesPayload.TYPE, ParticlesPayload.STREAM_CODEC, ::onParticles)
		registrar.playToServer(SoundsPayload.TYPE, SoundsPayload.STREAM_CODEC, ::onSounds)
		// Effects; the handlers only touch client classes when they run, on the client
		registrar.playToClient(ParticleEffectPayload.TYPE, ParticleEffectPayload.STREAM_CODEC) { p, c -> c.enqueueWork { miyucomics.efhexs.client.EffectsClient.particle(p) } }
		registrar.playToClient(SoundEffectPayload.TYPE, SoundEffectPayload.STREAM_CODEC) { p, c -> c.enqueueWork { miyucomics.efhexs.client.EffectsClient.sound(p) } }
		registrar.playToClient(ItemPickupPayload.TYPE, ItemPickupPayload.STREAM_CODEC) { p, c -> c.enqueueWork { miyucomics.efhexs.client.EffectsClient.itemPickup(p) } }
	}

	private fun onParticles(payload: ParticlesPayload, context: IPayloadContext) {
		context.enqueueWork {
			val list = (context.player() as PlayerEntityMinterface).getParticles()
			list.clear()
			list.addAll(payload.particles)
		}
	}

	private fun onSounds(payload: SoundsPayload, context: IPayloadContext) {
		context.enqueueWork {
			val list = (context.player() as PlayerEntityMinterface).getSounds()
			list.clear()
			list.addAll(payload.sounds)
		}
	}
}
