package miyucomics.hexical.feature.transmuting

import com.mojang.datafixers.util.Either
import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.component.DataComponentPatch
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.Ingredient
import net.minecraft.world.item.crafting.RecipeSerializer

/**
 * NeoForge 1.21.1 port: the Gson-based reader and FriendlyByteBuf read/write became a MapCodec and StreamCodec.
 * The JSON format is unchanged: "input" (an ingredient), "cost" (optional, default 0) and "output", which is one item
 * or a list of items. Each item is an id string or {"item", "count", ...}. Upstream's optional "nbt" field became
 * "components" (an item component patch), since 1.21 stacks have no NBT; none of Hexical's own recipes use it.
 */
class TransmutingSerializer : RecipeSerializer<TransmutingRecipe> {
	override fun codec(): MapCodec<TransmutingRecipe> = CODEC
	override fun streamCodec(): StreamCodec<RegistryFriendlyByteBuf, TransmutingRecipe> = STREAM_CODEC

	companion object {
		val INSTANCE: TransmutingSerializer = TransmutingSerializer()

		private val COMPLEX_ITEM: Codec<ItemStack> = RecordCodecBuilder.create { inst ->
			inst.group(
				BuiltInRegistries.ITEM.byNameCodec().fieldOf("item").forGetter(ItemStack::getItem),
				Codec.INT.optionalFieldOf("count", 1).forGetter(ItemStack::getCount),
				DataComponentPatch.CODEC.optionalFieldOf("components", DataComponentPatch.EMPTY).forGetter(ItemStack::getComponentsPatch)
			).apply(inst) { item: Item, count: Int, patch: DataComponentPatch -> ItemStack(BuiltInRegistries.ITEM.wrapAsHolder(item), count, patch) }
		}

		private val SINGLE_ITEM: Codec<ItemStack> = Codec.either(BuiltInRegistries.ITEM.byNameCodec(), COMPLEX_ITEM).xmap(
			{ either -> either.map({ ItemStack(it) }, { it }) },
			{ stack -> if (stack.count == 1 && stack.componentsPatch.isEmpty) Either.left(stack.item) else Either.right(stack) }
		)

		private val OUTPUTS: Codec<List<ItemStack>> = Codec.either(SINGLE_ITEM.listOf(), SINGLE_ITEM).xmap(
			{ either -> either.map({ it }, { listOf(it) }) },
			{ list -> if (list.size == 1) Either.right(list[0]) else Either.left(list) }
		)

		val CODEC: MapCodec<TransmutingRecipe> = RecordCodecBuilder.mapCodec { inst ->
			inst.group(
				Ingredient.CODEC_NONEMPTY.fieldOf("input").forGetter(TransmutingRecipe::input),
				Codec.LONG.optionalFieldOf("cost", 0L).forGetter(TransmutingRecipe::cost),
				OUTPUTS.fieldOf("output").forGetter(TransmutingRecipe::output)
			).apply(inst, ::TransmutingRecipe)
		}

		val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, TransmutingRecipe> = StreamCodec.composite(
			Ingredient.CONTENTS_STREAM_CODEC, TransmutingRecipe::input,
			ByteBufCodecs.VAR_LONG, TransmutingRecipe::cost,
			ItemStack.STREAM_CODEC.apply(ByteBufCodecs.list()), TransmutingRecipe::output,
			::TransmutingRecipe
		)
	}
}
