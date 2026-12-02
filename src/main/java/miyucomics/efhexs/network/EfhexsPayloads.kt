package miyucomics.efhexs.network

import miyucomics.efhexs.EfhexsMain
import miyucomics.efhexs.c2s.ParticleC2S
import miyucomics.efhexs.c2s.SoundC2S
import miyucomics.efhexs.misc.PlayerEntityMinterface
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent
import net.neoforged.neoforge.network.handling.IPayloadContext

// NeoForge replacement for the Fabric "efhexs:c2s" channel. The original sent particles and sounds in
// one packet every tick; client->server packets are capped at 32 KiB, so they are split in two and
// only sent when they changed. The server keeps the last list it received, as before.
private const val MAX_ENTRIES = 128

data class ParticlesPayload(val particles: List<ParticleC2S>) : CustomPacketPayload {
	override fun type() = TYPE
	companion object {
		val TYPE = CustomPacketPayload.Type<ParticlesPayload>(EfhexsMain.id("particles"))
		val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, ParticlesPayload> =
			ParticleC2S.STREAM_CODEC.apply(ByteBufCodecs.list(MAX_ENTRIES)).map(::ParticlesPayload, ParticlesPayload::particles)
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
		val registrar = event.registrar("1")
		registrar.playToServer(ParticlesPayload.TYPE, ParticlesPayload.STREAM_CODEC, ::onParticles)
		registrar.playToServer(SoundsPayload.TYPE, SoundsPayload.STREAM_CODEC, ::onSounds)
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
