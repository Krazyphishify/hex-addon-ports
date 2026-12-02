package miyucomics.hexical.feature.wristpocket

import miyucomics.hexical.neoforge.Registries
import at.petrak.hexcasting.api.utils.serializeToNBT
import miyucomics.hexical.feature.player_state.getHexicalPlayerState
import miyucomics.hexical.feature.player_state.types.PlayerField
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.nbt.CompoundTag

class WristpocketField : PlayerField {
	var wristpocket: ItemStack = ItemStack.EMPTY

	override fun readNbt(compound: CompoundTag) {
		if (!compound.contains("wristpocket"))
			return
		wristpocket = ItemStack.parseOptional(Registries.access(), compound.getCompound("wristpocket"))
	}

	override fun writeNbt(compound: CompoundTag) {
		// NeoForge 1.21.1 port: stacks need registry access to save; this uses the current server's
		compound.put("wristpocket", wristpocket.saveOptional(Registries.access()))
	}

	override fun handleRespawn(new: Player, old: Player) {
		new.wristpocket = old.wristpocket
	}
}

var Player.wristpocket: ItemStack
	get() = this.getHexicalPlayerState().get(WristpocketField::class).wristpocket
	set(stack) { this.getHexicalPlayerState().get(WristpocketField::class).wristpocket = stack }