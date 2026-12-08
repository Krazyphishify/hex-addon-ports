package miyucomics.hexpose.iotas

import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.iota.IotaType
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import miyucomics.hexpose.utils.wordify
import net.minecraft.ChatFormatting
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.chat.Component
import net.minecraft.network.codec.StreamCodec
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.minecraft.tags.TagKey
import java.util.function.Supplier

class TagIota(val tag: TagKey<*>) : Iota(Supplier { TYPE }) {
	override fun isTruthy(env: CastingEnvironment?) = true
	override fun toleratesOther(that: Iota) = that is TagIota && this.tag == that.tag
	override fun display(): Component = tag.location().toString().wordify().withStyle(ChatFormatting.GOLD)
	override fun hashCode() = tag.hashCode()

	companion object {
		private fun make(registry: ResourceLocation, id: ResourceLocation) = TagIota(TagKey.create(ResourceKey.createRegistryKey<Any>(registry), id))

		@JvmField
		val TYPE: IotaType<TagIota> = object : IotaType<TagIota>() {
			private val CODEC: MapCodec<TagIota> = RecordCodecBuilder.mapCodec { inst ->
				inst.group(
					ResourceLocation.CODEC.fieldOf("registry").forGetter { it.tag.registry().location() },
					ResourceLocation.CODEC.fieldOf("tag").forGetter { it.tag.location() }
				).apply(inst, ::make)
			}
			private val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, TagIota> = StreamCodec.composite(
				ResourceLocation.STREAM_CODEC, { it.tag.registry().location() },
				ResourceLocation.STREAM_CODEC, { it.tag.location() },
				::make
			).mapStream { it }
			override fun codec() = CODEC
			override fun streamCodec() = STREAM_CODEC
			override fun color() = 0xff_db3f30.toInt()
		}
	}
}

inline val TagKey<*>.asActionResult get() = listOf(TagIota(this))
