package miyucomics.hexical.feature.periwinkle

import miyucomics.hexical.HexicalMain
import miyucomics.hexical.init.HexicalBlocks
import miyucomics.hexical.misc.InitHook
import miyucomics.hexical.neoforge.HexicalRegistrar
import net.minecraft.core.Holder
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.world.effect.MobEffect
import net.minecraft.world.effect.MobEffectCategory
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.item.Items
import net.minecraft.world.item.alchemy.Potion
import net.minecraft.world.item.alchemy.Potions
import net.neoforged.neoforge.common.NeoForge
import net.neoforged.neoforge.event.brewing.RegisterBrewingRecipesEvent
import net.neoforged.neoforge.registries.DeferredHolder

/*
 * NeoForge 1.21.1 port: restored from upstream before 5eec07080. Effects are referenced by holder on 1.21, so the
 * potions use a DeferredHolder that resolves once the effect is registered. Fabric's BrewingRecipeRegistry became
 * NeoForge's RegisterBrewingRecipesEvent.
 */
object WooleyedEffectRegister : InitHook() {
	@JvmField val WOOLEYED: Holder<MobEffect> = DeferredHolder.create(Registries.MOB_EFFECT, HexicalMain.id("wooleyed"))

	override fun init() {
		HexicalRegistrar.register(BuiltInRegistries.MOB_EFFECT, HexicalMain.id("wooleyed"), WooleyedEffect)
		// MobEffectInstance reads the effect's holder, so the potions are built once the effect is registered.
		val base = HexicalRegistrar.registerLater(BuiltInRegistries.POTION, HexicalMain.id("wooleyed")) { Potion("wooleyed", MobEffectInstance(WOOLEYED, 12000, 0)) }
		val long = HexicalRegistrar.registerLater(BuiltInRegistries.POTION, HexicalMain.id("long_wooleyed")) { Potion("wooleyed", MobEffectInstance(WOOLEYED, 48000, 0)) }
		val strong = HexicalRegistrar.registerLater(BuiltInRegistries.POTION, HexicalMain.id("strong_wooleyed")) { Potion("wooleyed", MobEffectInstance(WOOLEYED, 6000, 1)) }

		NeoForge.EVENT_BUS.addListener { event: RegisterBrewingRecipesEvent ->
			event.builder.addMix(Potions.AWKWARD, HexicalBlocks.PERIWINKLE_FLOWER_ITEM, base)
			event.builder.addMix(base, Items.REDSTONE, long)
			event.builder.addMix(base, Items.GLOWSTONE_DUST, strong)
		}
	}
}

object WooleyedEffect : MobEffect(MobEffectCategory.BENEFICIAL, 0xff_a678f1.toInt())
