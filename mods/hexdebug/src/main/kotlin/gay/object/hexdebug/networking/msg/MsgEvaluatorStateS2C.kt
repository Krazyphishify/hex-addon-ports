package gay.`object`.hexdebug.networking.msg

import gay.`object`.hexdebug.items.EvaluatorItem.EvalState
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.network.RegistryFriendlyByteBuf

data class MsgEvaluatorStateS2C(val threadId: Int, val evalState: EvalState) : HexDebugMessageS2C {
    companion object : HexDebugMessageCompanion<MsgEvaluatorStateS2C> {
        override val type = MsgEvaluatorStateS2C::class.java

        override fun decode(buf: RegistryFriendlyByteBuf) = MsgEvaluatorStateS2C(
            buf.readInt(),
            buf.readEnum(EvalState::class.java),
        )

        override fun MsgEvaluatorStateS2C.encode(buf: RegistryFriendlyByteBuf) {
            buf.writeInt(threadId)
            buf.writeEnum(evalState)
        }
    }
}
