package miyucomics.hexical.feature.periwinkle

import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.Holder
import net.minecraft.resources.ResourceLocation
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.item.ArmorItem
import net.minecraft.world.item.ArmorMaterial
import net.minecraft.world.item.crafting.Ingredient
import java.util.EnumMap

/**
 * NeoForge 1.21.1 port: ArmorMaterial is now a record. The values match upstream's class (no defense, toughness or
 * knockback resistance, enchantability 100, amethyst chime). The texture layer keeps upstream's location,
 * minecraft:textures/models/armor/lei_layer_1.png. A direct holder is used because ArmorItem reads the material
 * while it is being constructed, before any registry event has run.
 */
object LeiArmorMaterial {
	val INSTANCE: Holder<ArmorMaterial> = Holder.direct(
		ArmorMaterial(
			EnumMap<ArmorItem.Type, Int>(ArmorItem.Type::class.java).apply { ArmorItem.Type.entries.forEach { put(it, 0) } },
			100,
			BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.AMETHYST_BLOCK_CHIME),
			{ Ingredient.EMPTY },
			listOf(ArmorMaterial.Layer(ResourceLocation.withDefaultNamespace("lei"))),
			0f,
			0f
		)
	)
}
