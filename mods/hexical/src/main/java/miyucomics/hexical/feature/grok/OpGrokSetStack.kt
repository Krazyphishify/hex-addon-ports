package miyucomics.hexical.feature.grok

import at.petrak.hexcasting.api.casting.castables.SpellAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.getList
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.iota.NullIota
import at.petrak.hexcasting.api.casting.mishaps.MishapBadCaster
import at.petrak.hexcasting.api.casting.mishaps.MishapOthersName
import net.minecraft.server.level.ServerPlayer

object OpGrokSetStack : SpellAction {
	override val argc = 1
	override fun execute(args: List<Iota>, env: CastingEnvironment): SpellAction.Result {
		if (env.castingEntity !is ServerPlayer)
			throw MishapBadCaster()
		val newStack = args.getList(0, argc).map { if (MishapOthersName.getTrueNameMishapFromDatum((env.castingEntity as ServerPlayer).serverLevel(), it, env.castingEntity as ServerPlayer) == null) it else NullIota() }
		return SpellAction.Result(OpGrokSetParenthesized.Spell { image -> image.copy(stack = at.petrak.hexcasting.api.utils.TreeList.from(newStack.toList())) }, 0, listOf())
	}
}