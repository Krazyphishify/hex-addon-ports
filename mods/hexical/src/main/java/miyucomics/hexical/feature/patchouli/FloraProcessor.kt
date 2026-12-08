package miyucomics.hexical.feature.patchouli

import at.petrak.hexcasting.common.items.magic.ItemMediaHolder
import miyucomics.hexical.misc.TextUtilities
import net.minecraft.network.chat.Style
import net.minecraft.world.level.Level
import vazkii.patchouli.api.IComponentProcessor
import vazkii.patchouli.api.IVariable
import vazkii.patchouli.api.IVariableProvider

@Suppress("unused")
class FloraProcessor : IComponentProcessor {
	var rawCost: Long = 0L

	override fun setup(world: Level, vars: IVariableProvider) {
		rawCost = vars.get("cost", world.registryAccess()).asNumber().toLong()
	}

	override fun process(world: Level, key: String): IVariable? {
		if (key == "cost_text")
			return IVariable.from(TextUtilities.getCostText(this.rawCost).setStyle(Style.EMPTY.withColor(ItemMediaHolder.HEX_COLOR)), world.registryAccess())
		return null
	}
}