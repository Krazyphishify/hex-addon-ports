package miyucomics.hexical.feature.jailbreak

import miyucomics.hexical.neoforge.IotaNbt
import miyucomics.hexical.neoforge.customTag
import at.petrak.hexcasting.api.casting.iota.IotaType
import at.petrak.hexcasting.api.utils.asCompound
import at.petrak.hexcasting.api.utils.asTranslatedComponent
import at.petrak.hexcasting.common.items.magic.ItemPackagedHex
import miyucomics.hexical.feature.charming.CharmUtilities
import miyucomics.hexical.feature.curio.CurioItem
import miyucomics.hexical.misc.InitHook
import miyucomics.hexical.neoforge.fabric.ItemTooltipCallback
import net.minecraft.nbt.Tag
import net.minecraft.nbt.ListTag
import at.petrak.hexcasting.common.lib.HexDataComponents
import net.minecraft.network.chat.Component
import net.minecraft.ChatFormatting

object JailbrokenItemTooltip : InitHook() {
	override fun init() {
		ItemTooltipCallback.EVENT.register { stack, _, lines ->
			val nbt = stack.customTag ?: return@register
			if (stack.item !is ItemPackagedHex || !nbt.getBoolean("cracked"))
				return@register
			// NeoForge 1.21.1 port: Hex 0.12 keeps a trinket/cypher/artifact's hex in a data component
			val program = stack.get(HexDataComponents.HEX_HOLDER_PATTERNS.get())
			if (program != null)
				lines.add("hexical.cracked.hex".asTranslatedComponent(program.fold(Component.empty()) { acc, curr -> acc.append(curr.display()) }))
			else
				lines.add("hexical.cracked.cracked".asTranslatedComponent.withStyle(ChatFormatting.GOLD))
		}

		ItemTooltipCallback.EVENT.register { stack, _, lines ->
			val nbt = stack.customTag ?: return@register
			if (stack.item !is CurioItem || !nbt.getBoolean("cracked"))
				return@register
			if (CharmUtilities.isStackCharmed(stack))
				lines.add("hexical.cracked.hex".asTranslatedComponent(getText(CharmUtilities.getCompound(stack).getList("hex", Tag.TAG_COMPOUND.toInt()))))
			else
				lines.add("hexical.cracked.cracked".asTranslatedComponent.withStyle(ChatFormatting.GOLD))
		}
	}

	private fun getText(hex: ListTag) = hex.fold(Component.empty()) { acc, curr -> acc.append(IotaNbt.display(curr.asCompound)) }
}