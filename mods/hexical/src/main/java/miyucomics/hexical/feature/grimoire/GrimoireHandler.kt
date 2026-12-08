package miyucomics.hexical.feature.grimoire

import at.petrak.hexcasting.api.casting.eval.ExecutionClientView
import at.petrak.hexcasting.api.casting.eval.env.StaffCastEnv
import at.petrak.hexcasting.api.casting.eval.vm.CastingVM
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.iota.PatternIota
import at.petrak.hexcasting.common.lib.hex.HexIotaTypes
import miyucomics.hexical.feature.item_cache.itemCache
import net.minecraft.server.level.ServerPlayer
import net.minecraft.server.level.ServerLevel

object GrimoireHandler {
	@JvmStatic
	fun handleGrimoire(vm: CastingVM, iota: Iota, world: ServerLevel): ExecutionClientView? {
		val env = vm.env
		if (env !is StaffCastEnv)
			return null
		if (vm.image.escapeNext || iota.type !== HexIotaTypes.PATTERN.get())
			return null

		val pattern = (iota as PatternIota).pattern
		val expansion = (env.castingEntity!! as ServerPlayer).itemCache().grimoireMacros[pattern.signature.toAnglesString()] ?: return null
		return vm.queueExecuteAndWrapIotas(expansion, world)
	}
}