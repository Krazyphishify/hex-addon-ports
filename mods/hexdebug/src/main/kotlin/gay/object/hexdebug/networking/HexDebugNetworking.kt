package gay.`object`.hexdebug.networking

import gay.`object`.hexdebug.HexDebug
import gay.`object`.hexdebug.networking.msg.HexDebugMessage
import gay.`object`.hexdebug.networking.msg.HexDebugMessageCompanion
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent

object HexDebugNetworking {
    private val types = mutableMapOf<Class<*>, CustomPacketPayload.Type<*>>()

    private val companions get() = HexDebugMessageCompanion::class.sealedSubclasses.mapNotNull { it.objectInstance }

    fun typeOf(msg: HexDebugMessage): CustomPacketPayload.Type<out CustomPacketPayload> =
        types[msg.javaClass] ?: throw IllegalStateException("Unregistered HexDebug message: ${msg.javaClass}")

    fun init() {
        for (companion in companions) {
            val name = companion.type.simpleName
                .replace(Regex("([a-z0-9])([A-Z])"), "$1_$2")
                .lowercase()
            types[companion.type] = CustomPacketPayload.Type<HexDebugMessage>(HexDebug.id(name))
        }
    }

    fun register(event: RegisterPayloadHandlersEvent) {
        val registrar = event.registrar("1")
        for (companion in companions) {
            registerOne(registrar, companion)
        }
    }

    @Suppress("UNCHECKED_CAST")
    private fun <T : HexDebugMessage> registerOne(
        registrar: net.neoforged.neoforge.network.registration.PayloadRegistrar,
        companion: HexDebugMessageCompanion<T>,
    ) {
        val type = types[companion.type] as CustomPacketPayload.Type<T>
        registrar.playBidirectional(type, companion.streamCodec) { msg, ctx -> companion.apply(msg, ctx) }
    }
}
