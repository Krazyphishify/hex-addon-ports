package miyucomics.hexpose.utils

import at.petrak.hexcasting.api.casting.iota.DoubleIota
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.iota.NullIota
import miyucomics.hexpose.iotas.DisplayIota
import net.neoforged.neoforge.event.ServerChatEvent
import net.minecraft.network.chat.Component
import java.time.Duration
import java.time.Instant
import kotlin.math.floor

object ChatHandler {
	const val MESSAGES_REMEMBERED = 128;

	// Fabric's CHAT_MESSAGE gave the signed message's timestamp; NeoForge's ServerChatEvent has none,
	// so the time the server received the message is used instead (same thing in practice).
	fun onChat(event: ServerChatEvent) {
		chatLog.add(Message(event.player.name, event.message, Instant.now()))
	}

	fun getIndexed(n: Int): List<Iota> {
		if (n < 0 || n >= chatLog.buffer.size)
			return listOf(NullIota())
		val indexFromStart = chatLog.buffer.size - 1 - n
		return chatLog.buffer.elementAt(indexFromStart).intoHex(Instant.now())
	}

	fun getLast(): List<Iota> = chatLog.last()?.intoHex(Instant.now()) ?: listOf(NullIota())

	val chatLog = RingBuffer<Message>(MESSAGES_REMEMBERED)
	data class Message(val sender: Component, val message: Component, val timestamp: Instant) {
		fun intoHex(now: Instant) = listOf(DisplayIota.createSanitized(sender), DisplayIota.createSanitized(message), DoubleIota(floor(Duration.between(now, timestamp).toMillis() / -50.0)))
	}
}