package miyucomics.hexpose.actions.tags

import at.petrak.hexcasting.api.casting.asActionResult
import at.petrak.hexcasting.api.casting.castables.ConstMediaAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.iota.EntityIota
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.mishaps.MishapInvalidIota
import miyucomics.hexpose.iotas.TagIota
import miyucomics.hexpose.utils.coerceEntityType
import net.minecraft.core.registries.BuiltInRegistries
import ram.talia.moreiotas.api.casting.iota.EntityTypeIota

object OpEntityTags : ConstMediaAction {
	override val argc: Int = 1
	override fun execute(args: List<Iota>, env: CastingEnvironment): List<Iota> =
		BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(args.coerceEntityType(0, env, argc)).tags().map(::TagIota).toList().asActionResult
}