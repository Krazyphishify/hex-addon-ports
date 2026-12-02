package miyucomics.hexical.feature.telepathy

import miyucomics.hexical.feature.player_state.getHexicalPlayerState
import miyucomics.hexical.feature.player_state.types.PlayerField
import net.minecraft.world.entity.player.Player

class KeybindField : PlayerField {
	var active: HashMap<String, Boolean> = HashMap()
	var duration: HashMap<String, Int> = HashMap()
	var scroll: Int = 0
}

fun Player.serverKeybindActive() = this.getHexicalPlayerState().get(KeybindField::class).active
fun Player.serverKeybindDuration() = this.getHexicalPlayerState().get(KeybindField::class).duration
var Player.serverScroll: Int
	get() = this.getHexicalPlayerState().get(KeybindField::class).scroll
	set(scroll) { this.getHexicalPlayerState().get(KeybindField::class).scroll = scroll }