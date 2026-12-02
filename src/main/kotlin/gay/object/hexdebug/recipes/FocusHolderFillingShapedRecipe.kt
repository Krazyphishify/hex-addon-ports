package gay.`object`.hexdebug.recipes

import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import gay.`object`.hexdebug.items.FocusHolderBlockItem.Companion.hasIotaStack
import gay.`object`.hexdebug.items.FocusHolderBlockItem.Companion.setIotaStack
import gay.`object`.hexdebug.registry.HexDebugBlocks
import gay.`object`.hexdebug.registry.HexDebugRecipeSerializers
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.CraftingBookCategory
import net.minecraft.world.item.crafting.CraftingInput
import net.minecraft.world.item.crafting.RecipeSerializer
import net.minecraft.world.item.crafting.ShapedRecipe
import net.minecraft.world.item.crafting.ShapedRecipePattern
import net.minecraft.world.level.Level

class FocusHolderFillingShapedRecipe(
    group: String,
    category: CraftingBookCategory,
    pattern: ShapedRecipePattern,
    result: ItemStack,
    val resultInner: ItemStack,
    showNotification: Boolean,
) : ShapedRecipe(group, category, pattern, result, showNotification) {
    override fun matches(container: CraftingInput, level: Level): Boolean {
        if (!super.matches(container, level)) return false
        for (ingredient in container.items()) {
            // don't allow filling a holder that's already filled
            if (ingredient.`is`(HexDebugBlocks.FOCUS_HOLDER.item) && ingredient.hasIotaStack) {
                return false
            }
        }
        return true
    }

    override fun getSerializer() = HexDebugRecipeSerializers.FOCUS_HOLDER_FILLING_SHAPED.value

    companion object {
        private fun fromShapedRecipe(recipe: ShapedRecipe, resultInner: ItemStack) = recipe.run {
            FocusHolderFillingShapedRecipe(
                group, category(), pattern,
                ItemStack(HexDebugBlocks.FOCUS_HOLDER.item).setIotaStack(resultInner),
                resultInner, showNotification(),
            )
        }
    }

    class Serializer : RecipeSerializer<ShapedRecipe> {
        // the vanilla shaped recipe fields plus "result_inner", as upstream's JSON
        private val codec: MapCodec<ShapedRecipe> = RecordCodecBuilder.mapCodec<ShapedRecipe> { inst ->
            inst.group(
                ShapedRecipe.Serializer.CODEC.forGetter { it },
                ItemStack.STRICT_CODEC.fieldOf("result_inner").forGetter { (it as FocusHolderFillingShapedRecipe).resultInner },
            ).apply(inst, ::fromShapedRecipe)
        }
        private val streamCodec: StreamCodec<RegistryFriendlyByteBuf, ShapedRecipe> = StreamCodec.composite(
            ShapedRecipe.Serializer.STREAM_CODEC, { it },
            ItemStack.STREAM_CODEC, { (it as FocusHolderFillingShapedRecipe).resultInner },
            ::fromShapedRecipe,
        )

        override fun codec() = codec
        override fun streamCodec() = streamCodec
    }
}
