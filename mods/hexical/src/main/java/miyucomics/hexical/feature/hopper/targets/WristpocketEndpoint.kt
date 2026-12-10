package miyucomics.hexical.feature.hopper.targets

import miyucomics.hexical.feature.hopper.HopperDestination
import miyucomics.hexical.feature.hopper.HopperSource
import miyucomics.hexical.feature.wristpocket.wristpocket
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack

class WristpocketEndpoint(private val player: Player) : HopperSource, HopperDestination {
	override fun getItems(): List<ItemStack> {
		val stack = player.wristpocket
		return if (stack.isEmpty) emptyList() else listOf(stack.copy())
	}

	override fun withdraw(stack: ItemStack, amount: Int): Boolean {
		val existing = player.wristpocket
		if (!ItemStack.isSameItem(existing, stack)) return false
		if (existing.count < amount) return false
		existing.shrink(amount)
		player.wristpocket = if (existing.isEmpty) ItemStack.EMPTY else existing
		return true
	}

	override fun deposit(stack: ItemStack): ItemStack {
		val current = player.wristpocket

		if (current.isEmpty) {
			val insertCount = stack.count.coerceAtMost(stack.maxStackSize)
			player.wristpocket = stack.copyWithCount(insertCount)
			return stack.copy().apply { shrink(insertCount) }.takeIf { !it.isEmpty } ?: ItemStack.EMPTY
		}

		if (ItemStack.isSameItemSameComponents(current, stack)) {
			val space = current.maxStackSize - current.count
			if (space > 0) {
				val toAdd = stack.count.coerceAtMost(space)
				current.grow(toAdd)
				stack.shrink(toAdd)
				player.wristpocket = current
			}
		}

		return stack
	}

	override fun simulateDeposits(stacks: List<ItemStack>): Map<ItemStack, Int> {
		val simulatedTransfers = LinkedHashMap<ItemStack, Int>()
		var current = player.wristpocket
		for (stack in stacks) {
			var remaining = stack.count
			if (current.isEmpty) {
				// Port fix: upstream let a simulated deposit into an empty wristpocket exceed the stack size.
				val toInsert = stack.count.coerceAtMost(stack.maxStackSize)
				remaining -= toInsert
				current = stack.copyWithCount(toInsert)
			} else if (ItemStack.isSameItemSameComponents(current, stack)) {
				val toInsert = (current.maxStackSize - current.count).coerceAtLeast(0).coerceAtMost(stack.count)
				remaining -= toInsert
				current = stack.copyWithCount(current.count + toInsert)
			}
			if (remaining < stack.count)
				simulatedTransfers[stack] = stack.count - remaining
		}
		return simulatedTransfers
	}
}
