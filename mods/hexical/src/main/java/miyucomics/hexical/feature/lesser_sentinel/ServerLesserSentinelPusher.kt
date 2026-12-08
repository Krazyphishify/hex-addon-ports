package miyucomics.hexical.feature.lesser_sentinel

import miyucomics.hexical.HexicalMain
import miyucomics.hexical.misc.InitHook
import net.minecraft.server.level.ServerPlayer
import net.neoforged.neoforge.common.NeoForge
import net.neoforged.neoforge.event.entity.player.PlayerEvent

object ServerLesserSentinelPusher : InitHook() {
	val LESSER_SENTINEL_CHANNEL = HexicalMain.id("lesser_sentinels")

	override fun init() {
		// NeoForge 1.21.1 port: Fabric's JOIN / AFTER_PLAYER_CHANGE_WORLD become NeoForge's PlayerLoggedIn / PlayerChangedDimension
		NeoForge.EVENT_BUS.addListener { event: PlayerEvent.PlayerLoggedInEvent -> (event.entity as? ServerPlayer)?.syncLesserSentinels() }
		NeoForge.EVENT_BUS.addListener { event: PlayerEvent.PlayerChangedDimensionEvent -> (event.entity as? ServerPlayer)?.syncLesserSentinels() }
	}
}