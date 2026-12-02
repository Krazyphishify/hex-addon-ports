package miyucomics.hexical.feature.block_mimicry

import net.minecraft.world.item.crafting.SingleRecipeInput
import at.petrak.hexcasting.api.casting.RenderedSpell
import at.petrak.hexcasting.api.casting.castables.SpellAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.getItemEntity
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.mishaps.MishapBadItem
import at.petrak.hexcasting.api.misc.MediaConstants
import miyucomics.hexpose.iotas.getItemType
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.SimpleContainer
import net.minecraft.world.item.crafting.RecipeType
import net.minecraft.world.item.crafting.StonecutterRecipe
import net.minecraft.core.RegistryAccess

object OpStonecut : SpellAction {
	override val argc = 2
	override fun execute(args: List<Iota>, env: CastingEnvironment): SpellAction.Result {
		val item = args.getItemEntity(env.world, 0, argc)
		env.assertEntityInRange(item)

		val type = args.getItemType(1, argc)
		val recipe = env.world.recipeManager
			.getRecipesFor(RecipeType.STONECUTTING, SingleRecipeInput(item.item), env.world)
			.firstOrNull { it.value.getResultItem(RegistryAccess.EMPTY).`is`(type) }?.value
			?: throw MishapBadItem.of(item, "target.stonecutting")

		return SpellAction.Result(Spell(recipe, item), MediaConstants.DUST_UNIT / 8, listOf())
	}

	private data class Spell(val recipe: StonecutterRecipe, val item: ItemEntity) : RenderedSpell {
		override fun cast(env: CastingEnvironment) {
			val stack = item.item
			val result = recipe.assemble(SingleRecipeInput(stack), RegistryAccess.EMPTY)
			result.count *= stack.count
			stack.count = 0
			val resultItem = ItemEntity(env.world, item.x, item.y, item.z, result)
			env.world.addFreshEntity(resultItem)
		}
	}
}