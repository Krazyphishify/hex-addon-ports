package gay.`object`.hexdebug.networking.msg

import at.petrak.hexcasting.api.casting.eval.ExecutionClientView
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.network.RegistryFriendlyByteBuf

/**
 * Similar to [at.petrak.hexcasting.common.msgs.MsgNewSpellPatternS2C], but is only applied if holding an Evaluator.
 * This avoids interfering with other staves' client view when stepping through a debug session.
 */
data class MsgEvaluatorClientInfoS2C(val threadId: Int?, val info: ExecutionClientView) : HexDebugMessageS2C {
    companion object : HexDebugMessageCompanion<MsgEvaluatorClientInfoS2C> {
        override val type = MsgEvaluatorClientInfoS2C::class.java

        override fun decode(buf: RegistryFriendlyByteBuf) = MsgEvaluatorClientInfoS2C(
            threadId = buf.readNullable(FriendlyByteBuf::readInt),
            info = ExecutionClientView.STREAM_CODEC.decode(buf),
        )

        override fun MsgEvaluatorClientInfoS2C.encode(buf: RegistryFriendlyByteBuf) {
            buf.writeNullable(threadId, FriendlyByteBuf::writeInt)
            ExecutionClientView.STREAM_CODEC.encode(buf, info)
        }
    }
}
