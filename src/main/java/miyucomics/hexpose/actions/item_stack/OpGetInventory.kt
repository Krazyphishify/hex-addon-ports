package miyucomics.hexpose.actions.item_stack

import at.petrak.hexcasting.api.casting.asActionResult
import at.petrak.hexcasting.api.casting.castables.ConstMediaAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.getEntity
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.iota.NullIota
import at.petrak.hexcasting.api.casting.mishaps.MishapOthersName
import net.minecraft.world.entity.decoration.ItemFrame
import net.minecraft.world.entity.animal.horse.AbstractHorse
import net.minecraft.world.entity.player.Player
import net.minecraft.world.entity.vehicle.ContainerEntity
import ram.talia.moreiotas.api.asActionResult
import ram.talia.moreiotas.api.casting.iota.ItemStackIota

object OpGetInventory : ConstMediaAction {
	override val argc = 1
	override fun execute(args: List<Iota>, env: CastingEnvironment): List<Iota> {
		return when (val entity = args.getEntity(env.world, 0, argc)) {
			is AbstractHorse -> entity.inventory.items.map(ItemStackIota::createFiltered).asActionResult
			is ItemFrame -> entity.item.asActionResult
			is Player -> {
				if (env.castingEntity != entity)
					throw MishapOthersName(entity)
				entity.inventory.items.map(ItemStackIota::createFiltered).asActionResult
			}
			is ContainerEntity -> entity.itemStacks.map(ItemStackIota::createFiltered).asActionResult
			else -> listOf(NullIota())
		}
	}
}