package miyucomics.hexpose.actions.misc

import at.petrak.hexcasting.api.casting.mishaps.MishapEntityNotFound
import at.petrak.hexcasting.api.casting.asActionResult
import at.petrak.hexcasting.api.casting.castables.ConstMediaAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.iota.EntityIota
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.mishaps.MishapInvalidIota
import miyucomics.hexpose.iotas.StatusEffectIota
import miyucomics.hexpose.iotas.asActionResult
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.core.Holder
import net.minecraft.core.component.DataComponents
import net.minecraft.world.effect.MobEffect
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.entity.projectile.Arrow
import net.minecraft.world.entity.projectile.ShulkerBullet
import net.minecraft.world.entity.projectile.WitherSkull
import net.minecraft.world.entity.projectile.ThrownPotion
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import ram.talia.moreiotas.api.casting.iota.ItemStackIota

object OpGetPrescription : ConstMediaAction {
	override val argc = 1
	override fun execute(args: List<Iota>, env: CastingEnvironment): List<Iota> {
		return when (val arg = args[0]) {
			is EntityIota -> {
				val target = arg.getEntity(env.world) ?: throw MishapEntityNotFound.of(arg)
				env.assertEntityInRange(target)
				when (val entity = target) {
					is ItemEntity -> handleItemStack(entity.item, args).asActionResult
					// 1.21: an arrow's potion and extra effects are both inside its PotionContents
					is Arrow -> entity.potionContents.allEffects.map { StatusEffectIota(it.effect) }.asActionResult
					is ThrownPotion -> (entity.item.get(DataComponents.POTION_CONTENTS)?.allEffects ?: listOf()).map { StatusEffectIota(it.effect) }.asActionResult
					is ShulkerBullet -> MobEffects.LEVITATION.asActionResult
					is WitherSkull -> MobEffects.WITHER.asActionResult
					else -> listOf()
				}
			}
			is ItemStackIota ->  handleItemStack(arg.itemStack, args).asActionResult
			else -> throw MishapInvalidIota.of(args[0], 0, "potion_holding")
		}
	}

	private fun handleItemStack(stack: ItemStack, args: List<Iota>): List<StatusEffectIota> {
		// 1.21: food is the FOOD data component (checked on the stack rather than the item)
		if (!(stack.`is`(Items.POTION) || stack.`is`(Items.SPLASH_POTION) || stack.`is`(Items.LINGERING_POTION) || stack.has(DataComponents.FOOD) || stack.`is`(Items.TIPPED_ARROW)))
			throw MishapInvalidIota.of(args[0], 0, "potion_holding")

		val effects = mutableSetOf<Holder<MobEffect>>()
		// allEffects = the base potion's effects plus any custom ones (Yarn's getPotion().effects + getCustomPotionEffects())
		stack.get(DataComponents.POTION_CONTENTS)?.allEffects?.forEach { effects.add(it.effect) }
		stack.get(DataComponents.FOOD)?.effects()?.forEach { effects.add(it.effect().effect) }

		return effects.map(::StatusEffectIota)
	}
}