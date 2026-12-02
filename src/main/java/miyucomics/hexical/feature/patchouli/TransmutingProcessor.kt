package miyucomics.hexical.feature.patchouli

import at.petrak.hexcasting.common.items.magic.ItemMediaHolder
import miyucomics.hexical.feature.transmuting.TransmutingRecipe
import miyucomics.hexical.misc.TextUtilities
import net.minecraft.world.item.ItemStack
import net.minecraft.network.chat.Style
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.level.Level
import vazkii.patchouli.api.IComponentProcessor
import vazkii.patchouli.api.IVariable
import vazkii.patchouli.api.IVariableProvider

@Suppress("unused")
class TransmutingProcessor : IComponentProcessor {
	lateinit var recipe: TransmutingRecipe

	override fun setup(world: Level, vars: IVariableProvider) {
		this.recipe = world.recipeManager.getAllRecipesFor(TransmutingRecipe.Type.INSTANCE).firstOrNull { it.id == ResourceLocation.parse(vars.get("recipe", world.registryAccess()).asString()) }?.value ?: return
	}

	override fun process(world: Level, key: String): IVariable? {
		if (key.length > 6 && key.take(6) == "output") {
			val index = Integer.parseInt(key.substring(6))
			if (index < this.recipe.output.size)
				return IVariable.from(this.recipe.output[index], world.registryAccess())
			return IVariable.from(ItemStack.EMPTY, world.registryAccess())
		}

		return when (key) {
			"input" -> IVariable.from(this.recipe.input, world.registryAccess())
			"cost" -> IVariable.from(TextUtilities.getCostText(this.recipe.cost).setStyle(Style.EMPTY.withColor(ItemMediaHolder.HEX_COLOR)), world.registryAccess())
			else -> null
		}
	}
}