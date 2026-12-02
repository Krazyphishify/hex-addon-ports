package gay.`object`.hexdebug.networking.msg

import gay.`object`.hexdebug.config.HexDebugServerConfig
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.network.RegistryFriendlyByteBuf

data class MsgSyncConfigS2C(val serverConfig: HexDebugServerConfig.ServerConfig) : HexDebugMessageS2C {
    companion object : HexDebugMessageCompanion<MsgSyncConfigS2C> {
        override val type = MsgSyncConfigS2C::class.java

        override fun decode(buf: RegistryFriendlyByteBuf) = MsgSyncConfigS2C(
            serverConfig = HexDebugServerConfig.ServerConfig().also { it.decode(buf) },
        )

        override fun MsgSyncConfigS2C.encode(buf: RegistryFriendlyByteBuf) {
            serverConfig.encode(buf)
        }
    }
}
