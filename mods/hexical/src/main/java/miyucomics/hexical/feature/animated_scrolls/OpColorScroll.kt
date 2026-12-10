package miyucomics.hexical.feature.animated_scrolls

import at.petrak.hexcasting.api.casting.castables.SpellAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.getEntity
import at.petrak.hexcasting.api.casting.getVec3
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.mishaps.MishapBadEntity
import at.petrak.hexcasting.api.casting.RenderedSpell
import net.minecraft.util.FastColor
import net.minecraft.world.phys.Vec3

object OpColorScroll : SpellAction {
	override val argc = 2
	override fun execute(args: List<Iota>, env: CastingEnvironment): SpellAction.Result {
		val scroll = args.getEntity(env.world, 0, argc)
		env.assertEntityInRange(scroll)
		if (scroll !is AnimatedScrollEntity)
			throw MishapBadEntity.of(scroll, "animated_scroll")
		val color = args.getVec3(1, argc)
		return SpellAction.Result(Spell(scroll, color), 0, listOf())
	}

	private data class Spell(val scroll: AnimatedScrollEntity, val color: Vec3) : RenderedSpell {
		override fun cast(env: CastingEnvironment) = scroll.setColor(
			FastColor.ARGB32.color(255, channel(color.x), channel(color.y), channel(color.z))
		)

		private fun channel(value: Double) = (value.coerceIn(0.0, 1.0) * 255).toInt()
	}
}
