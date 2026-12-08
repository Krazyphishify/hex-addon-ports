package miyucomics.hexical.feature.player_state.types

import net.minecraft.world.entity.player.Player

interface PlayerTicker {
	fun tick(player: Player) {}
}