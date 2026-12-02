package miyucomics.hexical.feature.telepathy

import miyucomics.hexical.feature.player_state.types.PlayerTicker
import net.minecraft.world.entity.player.Player

class KeybindTicker : PlayerTicker {
	override fun tick(player: Player) {
		player.serverKeybindActive().keys.filter { player.serverKeybindActive()[it] == true }.forEach { key ->
			player.serverKeybindDuration()[key] = player.serverKeybindDuration()[key]!! + 1
		}
	}
}