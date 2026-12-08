package miyucomics.hexpose.actions.misc

import at.petrak.hexcasting.api.casting.asActionResult
import at.petrak.hexcasting.api.casting.castables.ConstMediaAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.iota.Iota
import miyucomics.hexpose.iotas.getStatusEffect
import net.minecraft.world.effect.MobEffectCategory

object OpGetStatusEffectCategory : ConstMediaAction {
	override val argc = 1
	override fun execute(args: List<Iota>, env: CastingEnvironment) = when (args.getStatusEffect(0, argc).value().category) {
		MobEffectCategory.BENEFICIAL -> (1).asActionResult
		MobEffectCategory.NEUTRAL -> (0).asActionResult
		MobEffectCategory.HARMFUL -> (-1).asActionResult
		else -> throw IllegalStateException()
	}
}