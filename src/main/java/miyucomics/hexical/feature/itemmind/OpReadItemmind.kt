package miyucomics.hexical.feature.itemmind

import net.minecraft.server.level.ServerPlayer
import miyucomics.hexical.neoforge.IotaNbt
import miyucomics.hexical.neoforge.customTag
import at.petrak.hexcasting.api.casting.castables.ConstMediaAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.eval.env.PackagedItemCastEnv
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.iota.IotaType
import at.petrak.hexcasting.api.casting.iota.NullIota
import miyucomics.hexical.feature.charming.CharmCastEnv

object OpReadItemmind : ConstMediaAction {
	override val argc = 0
	override fun execute(args: List<Iota>, env: CastingEnvironment): List<Iota> {
		val stack = when (env) {
			is CharmCastEnv -> env.stack
			is PackagedItemCastEnv -> (env.castingEntity as ServerPlayer).getItemInHand(env.castingHand)
			else -> throw NeedsItemBoundCastEnvMishap()
		}.customTag ?: throw NeedsItemBoundCastEnvMishap()

		if (stack.contains("itemmind"))
			return listOf(IotaNbt.deserialize(stack.getCompound("itemmind"), env.world))

		return listOf(NullIota())
	}
}