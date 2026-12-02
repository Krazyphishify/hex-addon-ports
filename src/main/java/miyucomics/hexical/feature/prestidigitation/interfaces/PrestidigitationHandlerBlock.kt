package miyucomics.hexical.feature.prestidigitation.interfaces

import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.server.level.ServerLevel
import net.minecraft.core.BlockPos

abstract class PrestidigitationHandlerBlock : PrestidigitationHandler {
	abstract fun canAffectBlock(env: CastingEnvironment, pos: BlockPos): Boolean
	abstract fun affect(env: CastingEnvironment, pos: BlockPos)

	companion object {
		fun getBlockState(env: CastingEnvironment, pos: BlockPos): BlockState = env.world.getBlockState(pos)
		fun getBlock(env: CastingEnvironment, pos: BlockPos): Block = this.getBlockState(env, pos).block
		fun setBlockState(env: CastingEnvironment, pos: BlockPos, state: BlockState) {
			env.world.setBlockAndUpdate(pos, state)
			env.world.updateNeighborsAt(pos, state.block)
		}

		fun <T : BlockEntity> blockEntity(handledClass: Class<T>, effect: (ServerLevel, BlockPos, T) -> Unit) = object : PrestidigitationHandlerBlock() {
			override fun canAffectBlock(env: CastingEnvironment, pos: BlockPos) = handledClass.isInstance(env.world.getBlockEntity(pos))
			override fun affect(env: CastingEnvironment, pos: BlockPos) = effect(env.world, pos, env.world.getBlockEntity(pos) as T)
		}
	}
}