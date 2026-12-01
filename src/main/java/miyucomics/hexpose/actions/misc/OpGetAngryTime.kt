package miyucomics.hexpose.actions.misc

import at.petrak.hexcasting.api.casting.mishaps.MishapEntityNotFound
import at.petrak.hexcasting.api.casting.asActionResult
import at.petrak.hexcasting.api.casting.castables.ConstMediaAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.iota.EntityIota
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.mishaps.MishapInvalidIota
import net.minecraft.world.entity.NeutralMob

object OpGetAngryTime : ConstMediaAction {
	override val argc = 1
	override fun execute(args: List<Iota>, env: CastingEnvironment): List<Iota> {
		val iota = args[0] as? EntityIota ?: throw MishapInvalidIota.of(args[0], 0, "angerable")
		val entity = iota.getEntity(env.world) ?: throw MishapEntityNotFound.of(iota)
		env.assertEntityInRange(entity)
		if (entity is NeutralMob)
			return entity.remainingPersistentAngerTime.asActionResult
		throw MishapInvalidIota.of(args[0], 0, "angerable")
	}
}