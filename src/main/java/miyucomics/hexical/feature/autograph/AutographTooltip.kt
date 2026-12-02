package miyucomics.hexical.feature.autograph

import miyucomics.hexical.neoforge.IotaNbt
import miyucomics.hexical.neoforge.customTag
import at.petrak.hexcasting.api.pigment.FrozenPigment
import miyucomics.hexical.misc.ClientStorage
import miyucomics.hexical.misc.InitHook
import miyucomics.hexical.misc.TextUtilities
import miyucomics.hexical.neoforge.fabric.ItemTooltipCallback
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.Tag
import net.minecraft.network.chat.Component
import net.minecraft.ChatFormatting
import java.util.function.Consumer

object AutographTooltip : InitHook() {
	override fun init() {
		ItemTooltipCallback.EVENT.register { stack, _, lines ->
			val nbt = stack.customTag ?: return@register
			if (!nbt.contains("autographs"))
				return@register

			lines.add(Component.translatable("hexical.autograph.header").withStyle { style -> style.withColor(ChatFormatting.GRAY) })

			nbt.getList("autographs", CompoundTag.TAG_COMPOUND.toInt()).forEach(Consumer { element: Tag? ->
				val compound = element as CompoundTag
				lines.add(TextUtilities.getPigmentedText(compound.getString("name"), IotaNbt.deserializePigment(compound.getCompound("pigment")), offset = ClientStorage.ticks * 3f))
			})
		}
	}
}