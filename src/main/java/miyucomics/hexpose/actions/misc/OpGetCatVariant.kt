package miyucomics.hexpose.actions.misc

import at.petrak.hexcasting.api.casting.castables.ConstMediaAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.getEntity
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.mishaps.MishapBadEntity
import net.minecraft.world.entity.animal.Cat
import net.minecraft.core.registries.BuiltInRegistries
import ram.talia.moreiotas.api.asActionResult

object OpGetCatVariant : ConstMediaAction {
	override val argc = 1
	override fun execute(args: List<Iota>, env: CastingEnvironment): List<Iota> {
		val entity = args.getEntity(env.world, 0, argc)
		env.assertEntityInRange(entity)
		if (entity !is Cat)
			throw MishapBadEntity.of(entity, "cat")
		return entity.variant.unwrapKey().get().location().path.asActionResult
	}
}