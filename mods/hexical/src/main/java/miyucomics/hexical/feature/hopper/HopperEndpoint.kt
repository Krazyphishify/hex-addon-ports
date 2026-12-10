package miyucomics.hexical.feature.hopper

import net.minecraft.world.item.ItemStack

interface HopperEndpoint

interface HopperSource : HopperEndpoint {
	fun getItems(): List<ItemStack>
	fun withdraw(stack: ItemStack, amount: Int): Boolean
}

interface HopperDestination : HopperEndpoint {
	fun simulateDeposits(stacks: List<ItemStack>): Map<ItemStack, Int>
	fun deposit(stack: ItemStack): ItemStack
}
