package miyucomics.hexical.feature.driver_dot

import miyucomics.hexical.neoforge.IotaNbt
import miyucomics.hexical.neoforge.customTag
import at.petrak.hexcasting.api.casting.PatternShapeMatch
import at.petrak.hexcasting.api.utils.TreeList
import at.petrak.hexcasting.api.casting.eval.CastResult
import at.petrak.hexcasting.api.casting.eval.ResolvedPatternType
import at.petrak.hexcasting.api.casting.eval.env.PlayerBasedCastEnv
import at.petrak.hexcasting.api.casting.eval.vm.CastingVM
import at.petrak.hexcasting.api.casting.eval.vm.FrameEvaluate
import at.petrak.hexcasting.api.casting.eval.vm.SpellContinuation
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.iota.IotaType
import at.petrak.hexcasting.api.casting.iota.PatternIota
import at.petrak.hexcasting.api.casting.math.HexPattern
import at.petrak.hexcasting.api.utils.*
import at.petrak.hexcasting.common.casting.PatternRegistryManifest
import at.petrak.hexcasting.common.lib.hex.HexEvalSounds
import miyucomics.hexical.feature.item_cache.itemCache
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.nbt.Tag
import net.minecraft.server.level.ServerPlayer
import net.minecraft.network.chat.Component
import net.minecraft.ChatFormatting
import net.minecraft.world.item.Rarity
import net.minecraft.world.level.Level

open class DriverDotItem(val hasKey: Boolean) : Item(Properties().stacksTo(1).rarity(Rarity.UNCOMMON)) {
	override fun appendHoverText(stack: ItemStack, tooltipCtx: Item.TooltipContext, tooltip: MutableList<Component>, context: TooltipFlag) {
		val nbt = stack.customTag ?: return
		if (!nbt.contains("program"))
			return
		if (hasKey)
			tooltip.add("hexical.driver_dot.pattern".asTranslatedComponent(PatternIota(IotaNbt.deserializePattern(nbt.getCompound("display"))!!).display()).styledWith(ChatFormatting.GRAY))
		tooltip.add("hexical.driver_dot.program".asTranslatedComponent(nbt.getList("program", Tag.TAG_COMPOUND.toInt()).fold(Component.empty()) { acc, curr -> acc.append(IotaNbt.display(curr)) }).styledWith(ChatFormatting.GRAY))
	}

	companion object {
		val substitutionRules: List<(CastingVM, PatternIota, SpellContinuation) -> CastResult?> = listOf(
			{ vm, iota, continuation ->
				val env = vm.env
				val pattern = iota.pattern
				val iotaList = (env.castingEntity as ServerPlayer).itemCache().copperDriverDotMacros[pattern.signature.toAnglesString()] ?: return@listOf null
				CastResult(iota, continuation, vm.image.copy(stack = vm.image.stack.appendedAll(iotaList)), listOf(), ResolvedPatternType.EVALUATED, HexEvalSounds.NOTHING.get())
			},
			{ vm, iota, continuation ->
				val env = vm.env
				val pattern = iota.pattern
				val program = (env.castingEntity as ServerPlayer).itemCache().ironDriverDotMacros[pattern.signature.toAnglesString()] ?: return@listOf null
				constructCastResult(vm, continuation, iota, program)
			},
			{ vm, iota, continuation ->
				val env = vm.env
				val pattern = iota.pattern
				val targetSignature = pattern.signature.toAnglesString()
				val prefix = (env.castingEntity as ServerPlayer).itemCache().goldDriverDotMacros.keys.firstOrNull(targetSignature::startsWith) ?: return@listOf null
				constructCastResult(vm, continuation, iota, (env.castingEntity as ServerPlayer).itemCache().goldDriverDotMacros[prefix]!!, vm.image.stack.plus(iota))
			},
			{ vm, iota, continuation ->
				val program = (vm.env.castingEntity as ServerPlayer).itemCache().netheriteDriverDotProgram ?: return@listOf null
				constructCastResult(vm, continuation, iota, program, vm.image.stack.plus(iota))
			}
		)

		private fun constructCastResult(vm: CastingVM, continuation: SpellContinuation, iota: Iota, program: List<Iota>, newStack: List<Iota>? = null) = CastResult(
			iota,
			continuation.pushFrame(FrameEvaluate(TreeList.from(program), false)),
			if (newStack != null) vm.image.copy(stack = TreeList.from(newStack)) else vm.image,
			listOf(),
			ResolvedPatternType.EVALUATED,
			HexEvalSounds.NOTHING.get()
		)

		@JvmStatic
		fun applyNonexecutableSubstituion(vm: CastingVM, iota: Iota, continuation: SpellContinuation): CastResult? {
			if (vm.env !is PlayerBasedCastEnv)
				return null
			val program = (vm.env.castingEntity as ServerPlayer).itemCache().netheriteDriverDotProgram ?: return null
			return constructCastResult(vm, continuation, iota, program, vm.image.stack.plus(iota))
		}

		@JvmStatic
		fun applyPatternSubstitution(vm: CastingVM, iota: PatternIota, continuation: SpellContinuation): CastResult? {
			if (vm.env !is PlayerBasedCastEnv)
				return null

			val patternTest = PatternRegistryManifest.matchPattern(iota.pattern, vm.env)
			if (patternTest !is PatternShapeMatch.Nothing)
				return null

			substitutionRules.forEach { handler ->
				val result = handler(vm, iota, continuation)
				if (result != null)
					return result
			}

			return null
		}
	}
}