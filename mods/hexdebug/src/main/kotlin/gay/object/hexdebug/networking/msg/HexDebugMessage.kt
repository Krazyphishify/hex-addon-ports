package gay.`object`.hexdebug.networking.msg

import gay.`object`.hexdebug.HexDebug
import gay.`object`.hexdebug.networking.HexDebugNetworking
import gay.`object`.hexdebug.networking.handler.applyOnClient
import gay.`object`.hexdebug.networking.handler.applyOnServer
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.server.level.ServerPlayer
import net.neoforged.neoforge.network.PacketDistributor
import net.neoforged.neoforge.network.handling.IPayloadContext

// NeoForge port: Architectury's NetworkChannel is replaced with NeoForge custom payloads.
// Each message is registered as its own payload type (hexdebug:<snake_case_class_name>).

sealed interface HexDebugMessage : CustomPacketPayload {
    override fun type(): CustomPacketPayload.Type<out CustomPacketPayload> = HexDebugNetworking.typeOf(this)
}

sealed interface HexDebugMessageC2S : HexDebugMessage {
    fun sendToServer() {
        PacketDistributor.sendToServer(this)
    }
}

sealed interface HexDebugMessageS2C : HexDebugMessage {
    fun sendToPlayer(player: ServerPlayer) {
        PacketDistributor.sendToPlayer(player, this)
    }

    fun sendToPlayers(players: Iterable<ServerPlayer>) {
        for (player in players) {
            PacketDistributor.sendToPlayer(player, this)
        }
    }
}

sealed interface HexDebugMessageCompanion<T : HexDebugMessage> {
    val type: Class<T>

    fun decode(buf: RegistryFriendlyByteBuf): T

    fun T.encode(buf: RegistryFriendlyByteBuf)

    val streamCodec: StreamCodec<RegistryFriendlyByteBuf, T>
        get() = StreamCodec.of({ buf, msg -> msg.encode(buf) }, ::decode)

    fun apply(msg: T, ctx: IPayloadContext) {
        if (ctx.flow().isServerbound) {
            HexDebug.LOGGER.debug("Server received packet from {}: {}", ctx.player().name.string, this)
            when (msg) {
                is HexDebugMessageC2S -> msg.applyOnServer(ctx)
                else -> HexDebug.LOGGER.warn("Message not handled on server: {}", msg::class)
            }
        } else {
            HexDebug.LOGGER.debug("Client received packet: {}", this)
            when (msg) {
                is HexDebugMessageS2C -> msg.applyOnClient(ctx)
                else -> HexDebug.LOGGER.warn("Message not handled on client: {}", msg::class)
            }
        }
    }
}

