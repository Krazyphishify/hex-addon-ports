package gay.`object`.hexdebug.networking.msg

import gay.`object`.hexdebug.api.splicing.SplicingTableIotaClientView
import gay.`object`.hexdebug.splicing.Selection
import gay.`object`.hexdebug.splicing.SplicingTableClientView
import gay.`object`.hexdebug.splicing.readSelection
import gay.`object`.hexdebug.splicing.writeSelection
import at.petrak.hexcasting.api.casting.iota.IotaType
import net.minecraft.network.chat.ComponentSerialization
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.network.RegistryFriendlyByteBuf

/** The result of running a splicing table action on the server. */
data class MsgSplicingTableNewDataS2C(
    val data: SplicingTableClientView,
    // these are sent in the container data, but we also need to send them in this packet to avoid weird flickering
    val selection: Selection?,
    val viewStartIndex: Int,
) : HexDebugMessageS2C {
    companion object : HexDebugMessageCompanion<MsgSplicingTableNewDataS2C> {
        override val type = MsgSplicingTableNewDataS2C::class.java

        override fun decode(buf: RegistryFriendlyByteBuf) = MsgSplicingTableNewDataS2C(
            data = SplicingTableClientView(
                list = buf.readNullable {
                    buf.readList {
                        SplicingTableIotaClientView(
                            IotaType.TYPED_STREAM_CODEC.decode(buf),
                            buf.registryAccess(),
                            ComponentSerialization.TRUSTED_STREAM_CODEC.decode(buf),
                            buf.readUtf(),
                            buf.readInt(),
                            buf.readInt(),
                        )
                    }
                },
                clipboard = buf.readNullable { IotaType.TYPED_STREAM_CODEC.decode(buf) },
                isListWritable = buf.readBoolean(),
                isClipboardWritable = buf.readBoolean(),
                isEnlightened = buf.readBoolean(),
                hasHex = buf.readBoolean(),
                undoSize = buf.readInt(),
                undoIndex = buf.readInt(),
            ),
            selection = buf.readSelection(),
            viewStartIndex = buf.readInt(),
        )

        override fun MsgSplicingTableNewDataS2C.encode(buf: RegistryFriendlyByteBuf) {
            data.apply {
                buf.writeNullable(list) { _, list ->
                    buf.writeCollection(list) { _, it ->
                        IotaType.TYPED_STREAM_CODEC.encode(buf, it.iota)
                        ComponentSerialization.TRUSTED_STREAM_CODEC.encode(buf, it.display)
                        buf.writeUtf(it.hexpatternSource)
                        buf.writeInt(it.index)
                        buf.writeInt(it.depth)
                    }
                }
                buf.writeNullable(clipboard) { _, it -> IotaType.TYPED_STREAM_CODEC.encode(buf, it) }
                buf.writeBoolean(isListWritable)
                buf.writeBoolean(isClipboardWritable)
                buf.writeBoolean(isEnlightened)
                buf.writeBoolean(hasHex)
                buf.writeInt(undoSize)
                buf.writeInt(undoIndex)
                buf.writeSelection(selection)
                buf.writeInt(viewStartIndex)
            }
        }
    }
}
