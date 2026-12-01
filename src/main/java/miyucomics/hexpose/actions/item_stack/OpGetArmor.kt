package miyucomics.hexpose.actions.item_stack

import net.minecraft.world.entity.LivingEntity
import at.petrak.hexcasting.api.casting.asActionResult
import at.petrak.hexcasting.api.casting.castables.ConstMediaAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.getEntity
import at.petrak.hexcasting.api.casting.iota.Iota
import ram.talia.moreiotas.api.casting.iota.ItemStackIota

object OpGetArmor : ConstMediaAction {
	override val argc = 1
	override fun execute(args: List<Iota>, env: CastingEnvironment): List<Iota> {
		val entity = args.getEntity(env.world, 0, argc)
		env.assertEntityInRange(entity)
		// 1.21: getArmorSlots() is only on LivingEntity now; plain entities had an empty list before
		return ((entity as? LivingEntity)?.armorSlots ?: listOf()).map(ItemStackIota::createFiltered).asActionResult
	}
}