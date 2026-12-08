package miyucomics.hexical.feature.transmuting

import net.minecraft.core.HolderLookup
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.Ingredient
import net.minecraft.world.item.crafting.Recipe
import net.minecraft.world.item.crafting.RecipeType
import net.minecraft.world.item.crafting.SingleRecipeInput
import net.minecraft.world.level.Level

// NeoForge 1.21.1 port: recipes no longer carry their own id (RecipeHolder does) and take a RecipeInput
class TransmutingRecipe(val input: Ingredient, val cost: Long, val output: List<ItemStack>) : Recipe<SingleRecipeInput> {
	override fun getType() = Type.INSTANCE
	override fun canCraftInDimensions(width: Int, height: Int) = false
	override fun getSerializer() = TransmutingSerializer.INSTANCE
	override fun getResultItem(registries: HolderLookup.Provider) = output[0]
	override fun matches(inventory: SingleRecipeInput, world: Level) = input.test(inventory.getItem(0))
	override fun assemble(inventory: SingleRecipeInput, registries: HolderLookup.Provider): ItemStack = ItemStack.EMPTY.copy()

	class Type : RecipeType<TransmutingRecipe> {
		companion object {
			val INSTANCE = Type()
		}
	}
}
