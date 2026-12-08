package miyucomics.hexical.feature.player_state

import miyucomics.hexical.misc.InitHook
import net.minecraft.server.level.ServerPlayer
import net.neoforged.neoforge.common.NeoForge
import net.neoforged.neoforge.event.entity.player.PlayerEvent

object RespawnPersistHook : InitHook() {
	override fun init() {
		// NeoForge 1.21.1 port: Fabric's AFTER_RESPAWN (old player, new player) is NeoForge's PlayerEvent.Clone,
		// which fires with the original and the new player when the player entity is recreated
		NeoForge.EVENT_BUS.addListener { event: PlayerEvent.Clone ->
			val new = event.entity as? ServerPlayer ?: return@addListener
			val old = event.original as? ServerPlayer ?: return@addListener
			new.getHexicalPlayerState().handleRespawn(new, old)
		}
	}
}