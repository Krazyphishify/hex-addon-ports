package miyucomics.hexical.feature.hopper.targets

import miyucomics.hexical.feature.hopper.HopperDestination
import miyucomics.hexical.feature.hopper.HopperSource
import net.minecraft.core.Direction
import net.minecraft.world.WorldlyContainer
import net.minecraft.world.item.ItemStack

class SidedInventoryEndpoint(private val inventory: WorldlyContainer, private val direction: Direction) : HopperSource, HopperDestination {
	override fun getItems() = inventory.getSlotsForFace(direction).map { inventory.getItem(it).copy() }.filterNot { it.isEmpty }

	override fun withdraw(stack: ItemStack, amount: Int): Boolean {
		var remaining = amount
		for (slot in inventory.getSlotsForFace(direction)) {
			val existing = inventory.getItem(slot)
			if (!ItemStack.isSameItem(existing, stack)) continue
			if (!inventory.canTakeItemThroughFace(slot, stack, direction)) continue
			val toTake = remaining.coerceAtMost(existing.count)
			existing.shrink(toTake)
			remaining -= toTake
			if (remaining <= 0) {
				inventory.setChanged()
				return true
			}
		}
		inventory.setChanged()
		return false
	}

	override fun simulateDeposits(stacks: List<ItemStack>): Map<ItemStack, Int> {
		val simulatedTransfers = LinkedHashMap<ItemStack, Int>()
		val modifiedSlotStacks = HashMap<Int, ItemStack>()
		stackloop@ for (stack in stacks) {
			if (stack.isEmpty)
				continue
			var remaining = stack.count
			val slotLimit = inventory.getMaxStackSize(stack)

			for (slot in inventory.getSlotsForFace(direction)) {
				if (!inventory.canPlaceItemThroughFace(slot, stack, direction)) continue
				val existing = modifiedSlotStacks[slot] ?: inventory.getItem(slot)

				if (existing.isEmpty) {
					val toInsert = remaining.coerceAtMost(slotLimit)
					remaining -= toInsert
					modifiedSlotStacks[slot] = stack.copyWithCount(toInsert)
				} else if (ItemStack.isSameItemSameComponents(existing, stack)) {
					val toInsert = remaining.coerceAtMost(slotLimit - existing.count).coerceAtLeast(0)
					remaining -= toInsert
					modifiedSlotStacks[slot] = existing.copyWithCount(existing.count + toInsert)
				}

				if (remaining <= 0) {
					simulatedTransfers[stack] = stack.count
					continue@stackloop
				}
			}

			simulatedTransfers[stack] = stack.count - remaining
		}
		return simulatedTransfers
	}

	override fun deposit(stack: ItemStack): ItemStack {
		val working = stack.copy()
		val slotLimit = inventory.getMaxStackSize(stack)

		for (slot in inventory.getSlotsForFace(direction)) {
			if (!inventory.canPlaceItemThroughFace(slot, working, direction)) continue
			val existing = inventory.getItem(slot)

			if (existing.isEmpty) {
				val toPlace = working.count.coerceAtMost(slotLimit)
				inventory.setItem(slot, working.copyWithCount(toPlace))
				working.shrink(toPlace)
			} else if (ItemStack.isSameItemSameComponents(existing, working)) {
				val toAdd = working.count.coerceAtMost(slotLimit - existing.count).coerceAtLeast(0)
				existing.grow(toAdd)
				working.shrink(toAdd)
			}

			if (working.isEmpty) break
		}

		inventory.setChanged()
		return if (working.isEmpty) ItemStack.EMPTY else working
	}
}
