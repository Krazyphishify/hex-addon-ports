package gay.`object`.hexdebug.networking.msg

import net.minecraft.network.FriendlyByteBuf
import net.minecraft.network.RegistryFriendlyByteBuf

data class MsgDebugAdapterProxy(val content: String) : HexDebugMessageC2S, HexDebugMessageS2C {
    companion object : HexDebugMessageCompanion<MsgDebugAdapterProxy> {
        override val type = MsgDebugAdapterProxy::class.java

        override fun decode(buf: RegistryFriendlyByteBuf) = MsgDebugAdapterProxy(
            buf.readUtf(),
        )

        override fun MsgDebugAdapterProxy.encode(buf: RegistryFriendlyByteBuf) {
            buf.writeUtf(content)
        }
    }
}
