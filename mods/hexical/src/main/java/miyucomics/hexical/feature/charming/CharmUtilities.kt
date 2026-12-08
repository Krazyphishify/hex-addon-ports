package miyucomics.hexical.feature.charming

import miyucomics.hexical.neoforge.setCustomTag
import miyucomics.hexical.neoforge.customTag
import miyucomics.hexical.neoforge.hasCustomTag
import miyucomics.hexical.feature.curio.CurioItem
import miyucomics.hexical.misc.HexSerialization
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.nbt.CompoundTag
import net.minecraft.server.level.ServerLevel
import net.minecraft.network.chat.TextColor
import net.minecraft.world.InteractionHand

object CharmUtilities {
	val CHARMED_COLOR: TextColor = TextColor.fromRgb(0xe83d72)

	@JvmStatic
	fun getUseableCharmedItems(player: Player): List<Pair<InteractionHand, ItemStack>> {
		val options = mutableListOf<Pair<InteractionHand, ItemStack>>()
		if (isStackCharmed(player.getItemInHand(InteractionHand.MAIN_HAND)))
			options.add(Pair(InteractionHand.MAIN_HAND, player.getItemInHand(InteractionHand.MAIN_HAND)))
		if (isStackCharmed(player.getItemInHand(InteractionHand.OFF_HAND)))
			options.add(Pair(InteractionHand.OFF_HAND, player.getItemInHand(InteractionHand.OFF_HAND)))
		return options
	}

	@JvmStatic
	fun shouldIntercept(stack: ItemStack, button: Int, sneaking: Boolean): Boolean {
		val charmed = getCompound(stack)
		val inputs = if (sneaking) charmed.getIntArray("sneak_inputs") else charmed.getIntArray("normal_inputs")
		return inputs.contains(button)
	}

	fun removeCharm(stack: ItemStack) {
		// NeoForge 1.21.1 port: setCustomTag drops the custom_data component when the tag ends up empty
		stack.setCustomTag(stack.customTag?.also { it.remove("charmed") })
		if (stack.item is CurioItem)
			stack.shrink(1)
	}

	fun deductMedia(stack: ItemStack, cost: Long) {
		val oldMedia = getMedia(stack)
		if (oldMedia <= cost)
			removeCharm(stack)
		else
			getCompound(stack).putLong("media", oldMedia - cost)
	}

	@JvmStatic
	fun isStackCharmed(stack: ItemStack) = stack.hasCustomTag() && stack.customTag!!.contains("charmed")
	fun getCompound(stack: ItemStack): CompoundTag = stack.customTag!!.getCompound("charmed")
	fun getHex(stack: ItemStack, world: ServerLevel) = HexSerialization.backwardsCompatibleReadHex(getCompound(stack), "hex", world)

	@JvmStatic
	fun getMedia(stack: ItemStack) = getCompound(stack).getLong("media")
	@JvmStatic
	fun getMaxMedia(stack: ItemStack) = getCompound(stack).getLong("max_media")
}