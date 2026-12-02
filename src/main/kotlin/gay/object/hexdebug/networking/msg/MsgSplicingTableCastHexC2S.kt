package gay.`object`.hexdebug.networking.msg

import net.minecraft.network.FriendlyByteBuf
import net.minecraft.network.RegistryFriendlyByteBuf

class MsgSplicingTableCastHexC2S : HexDebugMessageC2S {
    companion object : HexDebugMessageCompanion<MsgSplicingTableCastHexC2S> {
        override val type = MsgSplicingTableCastHexC2S::class.java

        override fun decode(buf: RegistryFriendlyByteBuf) = MsgSplicingTableCastHexC2S()

        override fun MsgSplicingTableCastHexC2S.encode(buf: RegistryFriendlyByteBuf) {}
    }
}
