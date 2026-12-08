package miyucomics.hexical.feature.wristpocket

import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.eval.env.CircleCastEnv
import at.petrak.hexcasting.api.casting.eval.env.PlayerBasedCastEnv
import miyucomics.hexical.feature.pedestal.PedestalBlockEntity
import miyucomics.hexical.feature.spell_circle.HexicalImageComponents
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.core.BlockPos

object WristpocketUtils {
	fun getWristpocketStack(env: CastingEnvironment): ItemStack? {
		return when (env) {
			is PlayerBasedCastEnv -> (env.castingEntity as Player).wristpocket
			is CircleCastEnv -> {
				val position = env.circleState().currentImage.getComponent(HexicalImageComponents.IMPETUS_HAND)
				if (position != null)
					(env.world.getBlockEntity(position) as PedestalBlockEntity).getItem(0)
				else
					null
			}
			else -> null
		}
	}

	fun setWristpocketStack(env: CastingEnvironment, stack: ItemStack) {
		when (env) {
			is PlayerBasedCastEnv -> (env.castingEntity as Player).wristpocket = stack
			is CircleCastEnv -> {
				val position = env.circleState().currentImage.getComponent(HexicalImageComponents.IMPETUS_HAND)
				if (position != null)
					(env.world.getBlockEntity(position) as PedestalBlockEntity).setItem(0, stack)
			}
		}
	}
}