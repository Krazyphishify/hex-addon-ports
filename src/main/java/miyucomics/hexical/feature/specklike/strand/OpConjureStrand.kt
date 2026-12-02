package miyucomics.hexical.feature.specklike.strand

import at.petrak.hexcasting.api.casting.RenderedSpell
import at.petrak.hexcasting.api.casting.castables.SpellAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.eval.vm.CastingImage
import at.petrak.hexcasting.api.casting.getVec3
import at.petrak.hexcasting.api.casting.iota.EntityIota
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.misc.MediaConstants
import miyucomics.hexical.init.HexicalAdvancements
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.phys.Vec3

object OpConjureStrand : SpellAction {
	override val argc = 1
	override fun execute(args: List<Iota>, env: CastingEnvironment): SpellAction.Result {
		val position = args.getVec3(0, argc)
		env.assertVecInRange(position)
		return SpellAction.Result(Spell(position), MediaConstants.DUST_UNIT / 4, listOf())
	}

	private data class Spell(val position: Vec3) : RenderedSpell {
		override fun cast(env: CastingEnvironment) {}
		override fun cast(env: CastingEnvironment, image: CastingImage): CastingImage {
			if (env.castingEntity is ServerPlayer)
				HexicalAdvancements.AR.trigger(env.castingEntity as ServerPlayer)

			val strand = StrandEntity(env.world)
			strand.setPos(position)
			strand.setPigment(env.pigment)

			env.world.addFreshEntity(strand)
			return image.copy(stack = image.stack.appended(EntityIota(strand)))
		}
	}
}