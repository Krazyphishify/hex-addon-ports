package miyucomics.hexical.feature.hopper.targets

import miyucomics.hexical.feature.hopper.HopperDestination
import miyucomics.hexical.feature.hopper.HopperSource
import net.minecraft.world.Container
import net.minecraft.world.item.ItemStack

class InventoryEndpoint(val inventory: Container) : HopperSource, HopperDestination {
	override fun getItems(): List<ItemStack> = (0 until inventory.containerSize).map { inventory.getItem(it).copy() }.filterNot { it.isEmpty }

	override fun withdraw(stack: ItemStack, amount: Int): Boolean {
		var remaining = amount
		for (i in 0 until inventory.containerSize) {
			val existing = inventory.getItem(i)
			if (existing.isEmpty || !ItemStack.isSameItem(existing, stack)) continue
			val toTake = remaining.coerceAtMost(existing.count)
			remaining -= inventory.removeItem(i, toTake).count
			if (remaining <= 0) {
				inventory.setChanged()
				return true
			}
		}
		inventory.setChanged()
		return false
	}

	override fun deposit(stack: ItemStack): ItemStack {
		val remaining = stack.copy()

		// First, try to merge into existing stacks
		for (slot in 0 until inventory.containerSize) {
			if (!inventory.canPlaceItem(slot, remaining)) continue
			val existing = inventory.getItem(slot)
			if (!ItemStack.isSameItemSameComponents(existing, remaining)) continue
			val canAdd = inventory.getMaxStackSize(remaining) - existing.count
			val toAdd = remaining.count.coerceAtMost(canAdd)
			if (toAdd > 0) {
				existing.grow(toAdd)
				remaining.shrink(toAdd)
				if (remaining.isEmpty) break
			}
		}

		if (!remaining.isEmpty) {
			for (i in 0 until inventory.containerSize) {
				if (!inventory.canPlaceItem(i, remaining)) continue
				if (!inventory.getItem(i).isEmpty) continue
				val placedCount = remaining.count.coerceAtMost(inventory.getMaxStackSize(remaining))
				inventory.setItem(i, remaining.copyWithCount(placedCount))
				remaining.shrink(placedCount)
				if (remaining.isEmpty) break
			}
		}

		inventory.setChanged()
		return if (remaining.isEmpty) ItemStack.EMPTY else remaining
	}

	override fun simulateDeposits(stacks: List<ItemStack>): Map<ItemStack, Int> {
		val simulatedTransfers = LinkedHashMap<ItemStack, Int>()
		val modifiedSlotStacks = HashMap<Int, ItemStack>()
		stackloop@ for (stack in stacks) {
			if (stack.isEmpty)
				continue
			var remaining = stack.count
			val slotLimit = inventory.getMaxStackSize(stack)

			// First, try to merge into existing stacks
			for (i in 0 until inventory.containerSize) {
				val existing = modifiedSlotStacks[i] ?: inventory.getItem(i)
				if (!inventory.canPlaceItem(i, stack)) continue
				if (ItemStack.isSameItemSameComponents(existing, stack)) {
					val toInsert = remaining.coerceAtMost(slotLimit - existing.count).coerceAtLeast(0)
					remaining -= toInsert
					modifiedSlotStacks[i] = existing.copyWithCount(existing.count + toInsert)
					if (remaining <= 0) {
						simulatedTransfers[stack] = stack.count
						continue@stackloop
					}
				}
			}

			for (i in 0 until inventory.containerSize) {
				val existing = modifiedSlotStacks[i] ?: inventory.getItem(i)
				if (!inventory.canPlaceItem(i, stack)) continue
				if (!existing.isEmpty) continue
				val toInsert = remaining.coerceAtMost(slotLimit)
				remaining -= toInsert
				modifiedSlotStacks[i] = stack.copyWithCount(toInsert)
				if (remaining <= 0) {
					simulatedTransfers[stack] = stack.count
					continue@stackloop
				}
			}

			simulatedTransfers[stack] = stack.count - remaining
		}
		return simulatedTransfers
	}
}
