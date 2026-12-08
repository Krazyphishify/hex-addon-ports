package miyucomics.hexical.feature.dyeing

import at.petrak.hexcasting.api.pigment.FrozenPigment
import at.petrak.hexcasting.common.lib.HexItems
import miyucomics.hexical.feature.specklike.FigureSpecklike
import miyucomics.hexical.misc.InitHook
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.entity.monster.Shulker
import net.minecraft.world.entity.animal.Cat
import net.minecraft.world.entity.animal.Sheep
import net.minecraft.world.entity.animal.Wolf
import net.minecraft.world.item.ItemStack
import java.util.*

object DyeingEntityRegistry : InitHook() {
	private val handlers = mutableListOf<DyeEntityHandler<*>>()
	private fun <T> notUncolored(): (T, DyeOption) -> Boolean = { _, dye -> dye != DyeOption.UNCOLORED }

	override fun init() {
		register(dyeHandler<ItemEntity>(
			color = { DyeingUtils.getDye(it.item.item) },
			canDye = { entity, dye -> DyeingUtils.getResult(entity.item, dye) != null },
			dye = { entity, dye -> entity.item = DyeingUtils.getResult(entity.item, dye)!! }
		))

		register(dyeHandler<Cat>(
			color = { DyeOption.fromDyeColor(it.collarColor) },
			canDye = notUncolored(),
			dye = { entity, dye -> entity.collarColor = dye.dye!! }
		))

		register(dyeHandler<Wolf>(
			color = { DyeOption.fromDyeColor(it.collarColor) },
			canDye = notUncolored(),
			dye = { entity, dye -> entity.collarColor = dye.dye!! }
		))

		register(dyeHandler<Sheep>(
			color = { DyeOption.fromDyeColor(it.color) },
			canDye = notUncolored(),
			dye = { entity, dye -> entity.color = dye.dye!! }
		))

		register(dyeHandler<Shulker>(
			color = { DyeOption.fromDyeColor(it.variant.orElse(null)) },
			dye = { entity, dye -> entity.variant = Optional.ofNullable(dye.dye) }
		))

		// TODO: figure out how to coerce a dye pigment back into a pigment efficiently
		register(dyeHandler<FigureSpecklike>(
			canDye = notUncolored(),
			dye = { e, dye -> e.setPigment(FrozenPigment(ItemStack(HexItems.DYE_PIGMENTS[dye.dye]!!.get()), UUID.randomUUID())) }
		))
	}

	fun register(handler: DyeEntityHandler<*>) { handlers += handler }
	fun resolve(entity: Entity, dye: DyeOption) = handlers.firstOrNull { it.appliesTo(entity, dye) }
	fun getColor(entity: Entity) = handlers.firstNotNullOfOrNull { it.colorOf(entity) }
}