package miyucomics.hexical.feature.hopper.targets

import miyucomics.hexical.feature.hopper.HopperDestination
import miyucomics.hexical.feature.hopper.HopperSource
import net.minecraft.world.entity.decoration.ItemFrame
import net.minecraft.world.item.ItemStack

class ItemFrameEndpoint(val frame: ItemFrame) : HopperSource, HopperDestination {
	override fun getItems(): List<ItemStack> {
		val stack = frame.item
		return if (stack.isEmpty) emptyList() else listOf(stack.copy())
	}

	override fun withdraw(stack: ItemStack, amount: Int): Boolean {
		val existing = frame.item
		if (!ItemStack.isSameItem(existing, stack) || existing.count < amount || amount != 1)
			return false
		frame.setItem(ItemStack.EMPTY, true)
		return true
	}

	override fun deposit(stack: ItemStack): ItemStack {
		if (!frame.item.isEmpty)
			return stack
		frame.setItem(stack.copyWithCount(1), true)
		return if (stack.count > 1) stack.copy().apply { shrink(1) } else ItemStack.EMPTY
	}

	override fun simulateDeposits(stacks: List<ItemStack>): Map<ItemStack, Int> {
		if (!frame.item.isEmpty)
			return mapOf()
		val firstItem = stacks.getOrNull(0) ?: return mapOf()
		return mapOf(firstItem to 1)
	}
}
