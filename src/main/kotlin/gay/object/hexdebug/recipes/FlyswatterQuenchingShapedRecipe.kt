package gay.`object`.hexdebug.recipes

import com.mojang.serialization.MapCodec
import gay.`object`.hexdebug.registry.HexDebugItems
import gay.`object`.hexdebug.registry.HexDebugRecipeSerializers
import net.minecraft.core.HolderLookup
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.CraftingBookCategory
import net.minecraft.world.item.crafting.CraftingInput
import net.minecraft.world.item.crafting.RecipeSerializer
import net.minecraft.world.item.crafting.ShapedRecipe
import net.minecraft.world.item.crafting.ShapedRecipePattern

/** A shaped recipe that keeps the debugger/evaluator's data (upstream: its NBT; 1.21: its components). */
class FlyswatterQuenchingShapedRecipe(
    group: String,
    category: CraftingBookCategory,
    pattern: ShapedRecipePattern,
    result: ItemStack,
    showNotification: Boolean,
) : ShapedRecipe(group, category, pattern, result, showNotification) {
    override fun assemble(container: CraftingInput, registries: HolderLookup.Provider): ItemStack {
        var original: ItemStack? = null
        for (stack in container.items()) {
            if (stack.`is`(HexDebugItems.DEBUGGER.value) || stack.`is`(HexDebugItems.EVALUATOR.value)) {
                original = stack
                break
            }
        }

        return super.assemble(container, registries).also { result ->
            original?.let { result.applyComponents(it.componentsPatch) }
        }
    }

    override fun getSerializer() = HexDebugRecipeSerializers.FLYSWATTER_QUENCHING.value

    companion object {
        private fun fromShapedRecipe(recipe: ShapedRecipe) = recipe.run {
            FlyswatterQuenchingShapedRecipe(group, category(), pattern, getResultItem(net.minecraft.core.RegistryAccess.EMPTY), showNotification())
        }
    }

    class Serializer : RecipeSerializer<ShapedRecipe> {
        private val codec: MapCodec<ShapedRecipe> =
            ShapedRecipe.Serializer.CODEC.xmap(::fromShapedRecipe) { it }
        private val streamCodec: StreamCodec<RegistryFriendlyByteBuf, ShapedRecipe> =
            ShapedRecipe.Serializer.STREAM_CODEC.map(::fromShapedRecipe) { it }

        override fun codec() = codec
        override fun streamCodec() = streamCodec
    }
}
