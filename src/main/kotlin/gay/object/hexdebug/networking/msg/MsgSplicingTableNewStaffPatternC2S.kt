package gay.`object`.hexdebug.networking.msg

import at.petrak.hexcasting.api.casting.math.HexPattern
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.network.RegistryFriendlyByteBuf

/** Requests the server to run a splicing table action. */
data class MsgSplicingTableNewStaffPatternC2S(
    val pattern: HexPattern,
    val index: Int,
) : HexDebugMessageC2S {
    companion object : HexDebugMessageCompanion<MsgSplicingTableNewStaffPatternC2S> {
        override val type = MsgSplicingTableNewStaffPatternC2S::class.java

        override fun decode(buf: RegistryFriendlyByteBuf) = MsgSplicingTableNewStaffPatternC2S(
            pattern = HexPattern.STREAM_CODEC.decode(buf),
            index = buf.readInt(),
        )

        override fun MsgSplicingTableNewStaffPatternC2S.encode(buf: RegistryFriendlyByteBuf) {
            HexPattern.STREAM_CODEC.encode(buf, pattern)
            buf.writeInt(index)
        }
    }
}
