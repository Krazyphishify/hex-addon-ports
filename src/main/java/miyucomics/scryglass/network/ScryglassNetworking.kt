package miyucomics.scryglass.network

import miyucomics.scryglass.ScryglassMain
import miyucomics.scryglass.misc.PlayerEntityMinterface
import miyucomics.scryglass.visions.AbstractVision
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.world.phys.Vec3
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent
import net.neoforged.neoforge.network.handling.IPayloadContext

// NeoForge replacements for the Fabric channels scryglass:dimensions, scryglass:full_sync and scryglass:update

/** Client -> server: scaled window width, height and FOV in radians. */
data class DimensionsPayload(val size: Vec3) : CustomPacketPayload {
	override fun type() = TYPE
	companion object {
		val TYPE = CustomPacketPayload.Type<DimensionsPayload>(ScryglassMain.id("dimensions"))
		val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, DimensionsPayload> = StreamCodec.of(
			{ buf, p -> buf.writeDouble(p.size.x); buf.writeDouble(p.size.y); buf.writeDouble(p.size.z) },
			{ buf -> DimensionsPayload(Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble())) }
		)
	}
}

/** Server -> client: every vision, sent on join. */
data class FullSyncPayload(val frame: Map<Int, AbstractVision>) : CustomPacketPayload {
	override fun type() = TYPE
	companion object {
		val TYPE = CustomPacketPayload.Type<FullSyncPayload>(ScryglassMain.id("full_sync"))
		val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, FullSyncPayload> = StreamCodec.of(
			{ buf, p ->
				buf.writeInt(p.frame.size)
				p.frame.forEach { (index, vision) -> buf.writeInt(index); vision.writeToBuf(buf) }
			},
			{ buf ->
				val frame = mutableMapOf<Int, AbstractVision>()
				repeat(buf.readInt()) { frame[buf.readInt()] = AbstractVision.createFromBuf(buf) }
				FullSyncPayload(frame)
			}
		)
	}
}

/** Server -> client: changes since the last tick. */
data class UpdatePayload(val removed: List<Int>, val added: Map<Int, AbstractVision>) : CustomPacketPayload {
	override fun type() = TYPE
	companion object {
		val TYPE = CustomPacketPayload.Type<UpdatePayload>(ScryglassMain.id("update"))
		val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, UpdatePayload> = StreamCodec.of(
			{ buf, p ->
				buf.writeInt(p.removed.size)
				p.removed.forEach(buf::writeInt)
				buf.writeInt(p.added.size)
				p.added.forEach { (index, vision) -> buf.writeInt(index); vision.writeToBuf(buf) }
			},
			{ buf ->
				val removed = List(buf.readInt()) { buf.readInt() }
				val added = mutableMapOf<Int, AbstractVision>()
				repeat(buf.readInt()) { added[buf.readInt()] = AbstractVision.createFromBuf(buf) }
				UpdatePayload(removed, added)
			}
		)
	}
}

object ScryglassNetworking {
	fun register(event: RegisterPayloadHandlersEvent) {
		val registrar = event.registrar("1")
		registrar.playToServer(DimensionsPayload.TYPE, DimensionsPayload.STREAM_CODEC) { payload, context ->
			context.enqueueWork { (context.player() as PlayerEntityMinterface).setWindowSize(payload.size) }
		}
		// The client handlers only run on the client; ClientManager is not touched on a dedicated server
		registrar.playToClient(FullSyncPayload.TYPE, FullSyncPayload.STREAM_CODEC) { payload, context ->
			context.enqueueWork { miyucomics.scryglass.client.ClientManager.onFullSync(payload) }
		}
		registrar.playToClient(UpdatePayload.TYPE, UpdatePayload.STREAM_CODEC) { payload, context ->
			context.enqueueWork { miyucomics.scryglass.client.ClientManager.onUpdate(payload) }
		}
	}
}
