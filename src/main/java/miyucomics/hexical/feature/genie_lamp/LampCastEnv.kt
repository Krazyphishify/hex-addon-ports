package miyucomics.hexical.feature.genie_lamp

import miyucomics.hexical.neoforge.IotaNbt
import miyucomics.hexical.neoforge.customTag
import miyucomics.hexical.neoforge.editTag
import at.petrak.hexcasting.api.casting.eval.env.PlayerBasedCastEnv
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.iota.IotaType
import at.petrak.hexcasting.api.pigment.FrozenPigment
import at.petrak.hexcasting.api.utils.putCompound
import at.petrak.hexcasting.xplat.IXplatAbstractions
import miyucomics.hexical.misc.CastingUtils
import net.minecraft.world.item.ItemStack
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.InteractionHand

class LampCastEnv(caster: ServerPlayer, castingHand: InteractionHand, val finale: Boolean, val stack: ItemStack) : PlayerBasedCastEnv(caster, castingHand) {
	override fun extractMediaEnvironment(cost: Long, simulate: Boolean): Long {
		if (caster.isCreative) return 0
		var costLeft = cost
		val currentMedia = CastingUtils.getMedia(stack.customTag!!)
		val mediaToDeduct = minOf(currentMedia, costLeft)
		costLeft -= mediaToDeduct
		if (!simulate) {
			if (currentMedia <= cost)
				stack.editTag { it.putLong("media", 0) }
			else
				stack.editTag { it.putLong("media", currentMedia - cost) }
		}
		return costLeft
	}

	override fun getCastingHand(): InteractionHand = this.castingHand
	override fun getPigment(): FrozenPigment = IXplatAbstractions.INSTANCE.getPigment(this.caster)

	fun setInternalIota(iota: Iota) {
		stack.editTag { it.putCompound("storage", IotaNbt.serialize(iota)) }
	}
}