package miyucomics.hexical.feature.item_cache

import miyucomics.hexical.neoforge.customTag
import miyucomics.hexical.neoforge.hasCustomTag
import miyucomics.hexical.neoforge.getCompound
import miyucomics.hexical.neoforge.getList
import miyucomics.hexical.neoforge.getString
import miyucomics.hexical.feature.player_state.types.PlayerTicker
import miyucomics.hexical.feature.wristpocket.wristpocket
import miyucomics.hexical.init.HexicalItems
import miyucomics.hexical.misc.HexSerialization
import net.minecraft.world.entity.player.Player
import net.minecraft.nbt.Tag
import net.minecraft.server.level.ServerPlayer

// Hexical adds a lot of items that require quick and easy access, e.g. driver dots, babelbugs, and grimoires
// Rather than do an inventory scan *per-pattern* which would outrageously tank performance,
// there is an item cache that is mixined into every player and updates at the start of every tick
// Then, it is trivial to look up whether a driver dot hex is registered for a given pattern
// or if a given pattern has a grimoire expansion associated with it
// or if the player has a babelbug
class PlayerItemCacheTicker : PlayerTicker {
	override fun tick(player: Player) {
		if (player !is ServerPlayer)
			return

		val cache = player.itemCache()

		cache.babelbugProgram = null
		cache.grimoireMacros.clear()
		cache.copperDriverDotMacros.clear()
		cache.ironDriverDotMacros.clear()
		cache.goldDriverDotMacros.clear()
		cache.netheriteDriverDotProgram = null

		val inventory = player.inventory
		inventory.offhand.plus(inventory.items).plus(inventory.armor).plus(player.wristpocket).plus(player.enderChestInventory.items).reversed().forEach { stack ->
			when {
				stack.`is`(HexicalItems.BABELBUG_ITEM) && stack.hasCustomTag() && stack.customTag!!.getBoolean("active") && stack.customTag!!.contains("program") -> {
					cache.babelbugProgram = HexSerialization.deserializeHex(stack.getList("program", Tag.TAG_COMPOUND.toInt()) ?: return@forEach, player.serverLevel())
				}
				stack.`is`(HexicalItems.GRIMOIRE_ITEM) -> {
					val expansions = stack.getCompound("expansions") ?: return@forEach
					expansions.allKeys.forEach { cache.grimoireMacros[it] = HexSerialization.backwardsCompatibleReadHex(expansions, it, player.serverLevel()) }
				}
				stack.`is`(HexicalItems.COPPER_DRIVER_DOT_ITEM) && stack.hasCustomTag() && stack.customTag!!.contains("pattern") -> {
					cache.copperDriverDotMacros[stack.getString("pattern") ?: return@forEach] = HexSerialization.deserializeHex(stack.getList("program", Tag.TAG_COMPOUND.toInt()) ?: return@forEach, player.serverLevel())
				}
				stack.`is`(HexicalItems.IRON_DRIVER_DOT_ITEM) && stack.hasCustomTag() && stack.customTag!!.contains("pattern") -> {
					cache.ironDriverDotMacros[stack.getString("pattern") ?: return@forEach] = HexSerialization.deserializeHex(stack.getList("program", Tag.TAG_COMPOUND.toInt()) ?: return@forEach, player.serverLevel())
				}
				stack.`is`(HexicalItems.GOLD_DRIVER_DOT_ITEM) && stack.hasCustomTag() && stack.customTag!!.contains("pattern") -> {
					cache.goldDriverDotMacros[stack.getString("pattern") ?: return@forEach] = HexSerialization.deserializeHex(stack.getList("program", Tag.TAG_COMPOUND.toInt()) ?: return@forEach, player.serverLevel())
				}
				stack.`is`(HexicalItems.NETHERITE_DRIVER_DOT_ITEM) && stack.hasCustomTag() && stack.customTag!!.contains("program") -> {
					cache.netheriteDriverDotProgram = HexSerialization.deserializeHex(stack.getList("program", Tag.TAG_COMPOUND.toInt()) ?: return@forEach, player.serverLevel())
				}
			}
		}
	}
}