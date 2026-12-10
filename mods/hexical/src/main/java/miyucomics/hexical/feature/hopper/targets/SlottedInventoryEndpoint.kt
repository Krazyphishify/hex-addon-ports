package miyucomics.hexical.feature.hopper.targets

import at.petrak.hexcasting.api.casting.iota.Iota
import miyucomics.hexical.feature.hopper.HopperDestination
import miyucomics.hexical.feature.hopper.HopperSource
import miyucomics.hexical.feature.hopper.InvalidSlotMishap
import net.minecraft.world.Container
import net.minecraft.world.item.ItemStack

class SlottedInventoryEndpoint(private val inventory: Container, private val slot: Int, iota: Iota) : HopperSource, HopperDestination {
	init {
		if (slot !in 0 until inventory.containerSize)
			throw InvalidSlotMishap(iota, slot)
	}

	override fun getItems(): List<ItemStack> {
		val stack = inventory.getItem(slot)
		return if (stack.isEmpty) emptyList() else listOf(stack.copy())
	}

	override fun withdraw(stack: ItemStack, amount: Int): Boolean {
		val existing = inventory.getItem(slot)
		if (!ItemStack.isSameItem(existing, stack)) return false
		if (existing.count < amount) return false
		if (!inventory.canPlaceItem(slot, stack)) return false
		existing.shrink(amount)
		inventory.setChanged()
		return true
	}

	override fun deposit(stack: ItemStack): ItemStack {
		if (!inventory.canPlaceItem(slot, stack)) return stack.copy()
		val slotLimit = inventory.getMaxStackSize(stack)

		val existingStack = inventory.getItem(slot)
		if (existingStack.isEmpty) {
			val amount = stack.count.coerceAtMost(slotLimit)
			inventory.setItem(slot, stack.copyWithCount(amount))
			inventory.setChanged()
			return if (stack.count > amount) stack.copy().apply { shrink(amount) } else ItemStack.EMPTY
		}

		if (!ItemStack.isSameItemSameComponents(existingStack, stack)) return stack.copy()
		val space = slotLimit - existingStack.count
		if (space <= 0) return stack.copy()
		val inserted = stack.count.coerceAtMost(space)
		existingStack.grow(inserted)
		inventory.setChanged()
		return if (stack.count > inserted) stack.copy().apply { shrink(inserted) } else ItemStack.EMPTY
	}

	override fun simulateDeposits(stacks: List<ItemStack>): Map<ItemStack, Int> {
		val simulatedTransfers = LinkedHashMap<ItemStack, Int>()
		var target = inventory.getItem(slot)
		for (stack in stacks) {
			var remaining = stack.count
			if (!inventory.canPlaceItem(slot, stack))
				continue
			val slotLimit = inventory.getMaxStackSize(stack)
			if (target.isEmpty) {
				val toInsert = stack.count.coerceAtMost(slotLimit)
				remaining -= toInsert
				target = stack.copyWithCount(toInsert)
			} else if (ItemStack.isSameItemSameComponents(target, stack)) {
				val toInsert = stack.count.coerceAtMost(slotLimit - target.count).coerceAtLeast(0)
				remaining -= toInsert
				target = target.copyWithCount(target.count + toInsert)
			}
			if (remaining < stack.count)
				simulatedTransfers[stack] = stack.count - remaining
		}
		return simulatedTransfers
	}
}
