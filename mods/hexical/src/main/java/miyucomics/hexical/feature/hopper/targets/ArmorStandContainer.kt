package miyucomics.hexical.feature.hopper.targets

import net.minecraft.world.Container
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.decoration.ArmorStand
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack

/** Was ArmorStandEndpoint. 1.21.1 keeps the armor stand's item lists private, so this goes through its equipment slots. Slots 0-3 are boots to helmet, 4 and 5 are main and off hand, as upstream. */
class ArmorStandContainer(private val stand: ArmorStand) : Container {
	private fun slotOf(slot: Int) = when (slot) {
		0 -> EquipmentSlot.FEET
		1 -> EquipmentSlot.LEGS
		2 -> EquipmentSlot.CHEST
		3 -> EquipmentSlot.HEAD
		4 -> EquipmentSlot.MAINHAND
		5 -> EquipmentSlot.OFFHAND
		else -> throw IndexOutOfBoundsException("$slot out of bounds for ArmorStandContainer")
	}

	override fun getItem(slot: Int): ItemStack = stand.getItemBySlot(slotOf(slot))

	override fun removeItem(slot: Int, amount: Int): ItemStack {
		val stack = getItem(slot)
		return if (stack.isEmpty) ItemStack.EMPTY else stack.split(amount)
	}

	override fun removeItemNoUpdate(slot: Int): ItemStack {
		val result = getItem(slot)
		setItem(slot, ItemStack.EMPTY)
		return result
	}

	override fun setItem(slot: Int, stack: ItemStack) = stand.setItemSlot(slotOf(slot), stack)

	override fun clearContent() {
		for (i in 0 until containerSize)
			setItem(i, ItemStack.EMPTY)
	}

	override fun getContainerSize() = 6
	override fun setChanged() {}
	override fun stillValid(player: Player) = true
	override fun isEmpty() = (0 until containerSize).all { getItem(it).isEmpty }
}
