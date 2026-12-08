package miyucomics.hexical.feature.transmuting

import at.petrak.hexcasting.api.utils.isMediaItem
import at.petrak.hexcasting.common.lib.HexItems
import at.petrak.hexcasting.xplat.IXplatAbstractions
import miyucomics.hexical.HexicalMain
import miyucomics.hexical.feature.media_jar.MediaJarBlock
import miyucomics.hexical.feature.media_jar.MediaJarItem
import miyucomics.hexical.feature.transmuting.TransmutingRecipe.Type
import miyucomics.hexical.init.HexicalBlocks
import miyucomics.hexical.misc.InitHook
import net.minecraft.world.item.crafting.SingleRecipeInput
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.RecipeType
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.Registry
import net.minecraft.world.level.Level
import kotlin.math.min

@Suppress("OverrideOnly")
object TransmutingHelper : InitHook() {
	val TRANSMUTING_RECIPE: RecipeType<TransmutingRecipe> = miyucomics.hexical.neoforge.HexicalRegistrar.register(BuiltInRegistries.RECIPE_TYPE, HexicalMain.id("transmuting"), Type.INSTANCE)

	override fun init() {
		miyucomics.hexical.neoforge.HexicalRegistrar.register(BuiltInRegistries.RECIPE_SERIALIZER, HexicalMain.id("transmuting"), TransmutingSerializer.INSTANCE)
	}

	fun transmuteItem(world: Level, stack: ItemStack, media: Long, insertMedia: (Long) -> Long, withdrawMedia: (Long) -> Boolean): TransmutationResult {
		if (stack.`is`(HexItems.BATTERY.get())) {
			val mediaHolder = IXplatAbstractions.INSTANCE.findMediaHolder(stack)!!
			val given = min(mediaHolder.maxMedia - mediaHolder.media, media)
			mediaHolder.insertMedia(given, false)
			withdrawMedia(given)
			return TransmutationResult.RefilledHolder
		}

		val jarData = if (stack.`is`(HexicalBlocks.MEDIA_JAR_ITEM)) MediaJarItem.getJarData(stack) else null
		if (jarData != null) {
			val given = min(MediaJarBlock.MAX_CAPACITY - MediaJarItem.getMedia(jarData), media)
			MediaJarItem.insertMedia(jarData, given)
			MediaJarItem.setJarData(stack, jarData)
			withdrawMedia(given)
			return TransmutationResult.RefilledHolder
		}

		if (isMediaItem(stack) && media < MediaJarBlock.MAX_CAPACITY) {
			val mediaHolder = IXplatAbstractions.INSTANCE.findMediaHolder(stack)!!
			val consumed = insertMedia(mediaHolder.media)
			mediaHolder.withdrawMedia(consumed, false)
			return TransmutationResult.AbsorbedMedia
		}

		val recipe = getRecipe(stack, world)
		if (recipe != null && media >= recipe.cost) {
			stack.shrink(1)
			withdrawMedia(recipe.cost)
			return TransmutationResult.TransmutedItems(recipe.output.map { it.copy() })
		}

		return TransmutationResult.Pass
	}

	private fun getRecipe(input: ItemStack, world: Level): TransmutingRecipe? {
		world.recipeManager.getAllRecipesFor(TRANSMUTING_RECIPE).forEach { holder ->
			if (holder.value.matches(SingleRecipeInput(input), world))
				return holder.value
		}
		return null
	}
}

sealed class TransmutationResult {
	object AbsorbedMedia : TransmutationResult()
	object Pass : TransmutationResult()
	object RefilledHolder : TransmutationResult()
	data class TransmutedItems(val output: List<ItemStack>) : TransmutationResult()
}
