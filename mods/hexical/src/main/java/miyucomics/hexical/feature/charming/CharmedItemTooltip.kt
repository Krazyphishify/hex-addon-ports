package miyucomics.hexical.feature.charming

import at.petrak.hexcasting.api.misc.MediaConstants
import at.petrak.hexcasting.api.utils.mediaBarColor
import at.petrak.hexcasting.common.items.magic.ItemMediaHolder
import miyucomics.hexical.misc.InitHook
import miyucomics.hexical.misc.TextUtilities
import miyucomics.hexical.neoforge.fabric.ItemTooltipCallback
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.TextColor

object CharmedItemTooltip : InitHook() {
	override fun init() {
		ItemTooltipCallback.EVENT.register { stack, _, lines ->
			if (!CharmUtilities.isStackCharmed(stack))
				return@register
			val media = CharmUtilities.getMedia(stack)
			val maxMedia = CharmUtilities.getMaxMedia(stack)
			lines.add(Component.translatable("hexical.charmed").withStyle { style -> style.withColor(CharmUtilities.CHARMED_COLOR) })
			lines.add(Component.translatable("hexcasting.tooltip.media_amount.advanced",
				Component.literal(TextUtilities.DUST_AMOUNT.format((media / MediaConstants.DUST_UNIT.toFloat()).toDouble())).withStyle { style -> style.withColor(ItemMediaHolder.HEX_COLOR) },
				Component.translatable("hexcasting.tooltip.media", TextUtilities.DUST_AMOUNT.format((maxMedia / MediaConstants.DUST_UNIT.toFloat()).toDouble())).withStyle { style -> style.withColor(ItemMediaHolder.HEX_COLOR) },
				Component.literal(TextUtilities.PERCENTAGE.format((100f * media / maxMedia).toDouble()) + "%").withStyle { style -> style.withColor(TextColor.fromRgb(mediaBarColor(media, maxMedia))) }
			))
		}
	}
}