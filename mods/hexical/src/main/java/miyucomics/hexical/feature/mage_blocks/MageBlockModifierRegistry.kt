package miyucomics.hexical.feature.mage_blocks

import miyucomics.hexical.feature.mage_blocks.modifiers.BouncyModifier
import miyucomics.hexical.feature.mage_blocks.modifiers.LifespanModifier
import miyucomics.hexical.feature.mage_blocks.modifiers.RedstoneModifier
import miyucomics.hexical.feature.mage_blocks.modifiers.VolatileModifier
import net.minecraft.resources.ResourceLocation

/**
 * Upstream used a custom Fabric registry, but only to look a modifier type up by ID when loading a
 * mage block. A plain map does the same job without a NeoForge registry.
 */
object MageBlockModifierRegistry {
	private val types = linkedMapOf<ResourceLocation, MageBlockModifierType<*>>()

	fun register(type: MageBlockModifierType<*>) {
		types[type.id] = type
	}

	fun get(id: ResourceLocation): MageBlockModifierType<*>? = types[id]

	init {
		register(BouncyModifier.TYPE)
		register(LifespanModifier.TYPE)
		register(RedstoneModifier.TYPE)
		register(VolatileModifier.TYPE)
	}
}
