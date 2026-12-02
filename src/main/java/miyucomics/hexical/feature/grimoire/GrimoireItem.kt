package miyucomics.hexical.feature.grimoire

import miyucomics.hexical.neoforge.customTag
import miyucomics.hexical.neoforge.hasCustomTag
import at.petrak.hexcasting.api.casting.iota.PatternIota
import at.petrak.hexcasting.api.casting.math.HexDir
import at.petrak.hexcasting.api.casting.math.HexPattern
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.network.chat.Component
import net.minecraft.ChatFormatting
import net.minecraft.world.level.Level

object GrimoireItem : Item(Properties().stacksTo(1)) {
	override fun appendHoverText(stack: ItemStack, tooltipCtx: Item.TooltipContext, list: MutableList<Component>, tooltipContext: TooltipFlag) {
		if (!stack.hasCustomTag()) {
			super.appendHoverText(stack, tooltipCtx, list, tooltipContext)
			return
		}

		val metadata = stack.customTag!!.getCompound("metadata")
		val text = Component.translatable("hexical.grimoire.contains")

		val components = metadata.allKeys.map { key -> PatternIota(
			HexPattern.fromAngleString(
				key,
				HexDir.entries[metadata.getCompound(key).getInt("direction")]
			)
		).display() }

		if (components.isNotEmpty()) {
			text.append(components[0])
			for (i in 1 until components.size) {
				text.append(", ").append(components[i])
			}
		}

		list.add(text.withStyle(ChatFormatting.GRAY))
		super.appendHoverText(stack, tooltipCtx, list, tooltipContext)
	}
}