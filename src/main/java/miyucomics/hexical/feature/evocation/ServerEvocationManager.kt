package miyucomics.hexical.feature.evocation

import miyucomics.hexical.HexicalMain
import miyucomics.hexical.init.HexicalSounds
import miyucomics.hexical.misc.CastingUtils
import miyucomics.hexical.neoforge.fabric.PacketByteBufs
import miyucomics.hexical.neoforge.fabric.ServerPlayNetworking
import net.minecraft.server.MinecraftServer
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundSource
import net.minecraft.resources.ResourceLocation

object ServerEvocationManager {
	val START_EVOKE_CHANNEL: ResourceLocation = HexicalMain.id("start_evoking")
	val END_EVOKING_CHANNEL: ResourceLocation = HexicalMain.id("end_evoking")
	const val EVOKE_DURATION: Int = 20

	fun startEvocation(player: ServerPlayer, server: MinecraftServer) {
		if (!CastingUtils.isEnlightened(player))
			return
		player.evocationActive = true
		player.evocationDuration = EVOKE_DURATION
		player.level().playSound(null, player.x, player.y, player.z, HexicalSounds.EVOKING_MURMUR, SoundSource.PLAYERS, 1f, 1f)
		for (receiver in server.playerList.players)
			ServerPlayNetworking.tell(receiver, START_EVOKE_CHANNEL, PacketByteBufs.create().also { it.writeUUID(player.uuid) })
	}

	fun endEvocation(player: ServerPlayer, server: MinecraftServer) {
		if (!CastingUtils.isEnlightened(player))
			return
		player.evocationActive = false
		for (receiver in server.playerList.players)
			ServerPlayNetworking.tell(receiver, END_EVOKING_CHANNEL, PacketByteBufs.create().also { it.writeUUID(player.uuid) })
	}
}