package miyucomics.efhexs.actions

import at.petrak.hexcasting.api.casting.RenderedSpell
import at.petrak.hexcasting.api.casting.castables.SpellAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.eval.vm.CastingImage
import at.petrak.hexcasting.api.casting.getList
import at.petrak.hexcasting.api.casting.iota.EntityIota
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.iota.NullIota
import at.petrak.hexcasting.api.casting.mishaps.MishapInvalidIota
import miyucomics.efhexs.misc.Targets
import java.util.UUID

object OpSetTargets : SpellAction {
	override val argc = 1
	override fun execute(args: List<Iota>, env: CastingEnvironment): SpellAction.Result {
		if (args[0] is NullIota)
			return SpellAction.Result(Spell(null), 0, listOf())
		val uuids = args.getList(0, argc).map {
			if (it !is EntityIota)
				throw MishapInvalidIota.of(args[0], 0, "entity_list")
			it.entityId
		}
		return SpellAction.Result(Spell(uuids), 0, listOf())
	}

	private data class Spell(val targets: List<UUID>?) : RenderedSpell {
		override fun cast(env: CastingEnvironment) {}
		override fun cast(env: CastingEnvironment, image: CastingImage): CastingImage =
			if (targets == null) image.withoutComponent(Targets.TYPE) else image.withComponent(Targets.TYPE, targets)
	}
}
