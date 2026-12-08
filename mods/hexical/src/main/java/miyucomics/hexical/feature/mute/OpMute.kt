package miyucomics.hexical.feature.mute

import at.petrak.hexcasting.api.casting.ParticleSpray
import at.petrak.hexcasting.api.casting.RenderedSpell
import at.petrak.hexcasting.api.casting.castables.SpellAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.getEntity
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.misc.MediaConstants
import net.minecraft.world.entity.Entity
import miyucomics.hexical.init.HexicalAttachments

object OpMute : SpellAction {
	override val argc = 1
	override fun execute(args: List<Iota>, env: CastingEnvironment): SpellAction.Result {
		val target = args.getEntity(env.world, 0, argc)
		env.assertEntityInRange(target)
		return SpellAction.Result(Spell(target), if (HexicalAttachments.isMuted(target)) 0L else MediaConstants.CRYSTAL_UNIT, listOf(ParticleSpray.cloud(target.position(), 1.0)))
	}

	private data class Spell(val target: Entity) : RenderedSpell {
		override fun cast(env: CastingEnvironment) {
			HexicalAttachments.toggleMute(target)
		}
	}
}