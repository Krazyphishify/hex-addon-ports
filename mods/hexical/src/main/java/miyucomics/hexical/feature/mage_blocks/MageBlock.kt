package miyucomics.hexical.feature.mage_blocks

import miyucomics.hexical.feature.mage_blocks.modifiers.BouncyModifier
import miyucomics.hexical.feature.mage_blocks.modifiers.RedstoneModifier
import miyucomics.hexical.feature.mage_blocks.modifiers.VolatileModifier
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.EntityBlock
import net.minecraft.world.level.block.SoundType
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityTicker
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.material.MapColor

// Restored from upstream 6975c3afa^.
class MageBlock : Block(
	Properties.of().noOcclusion().noLootTable().instabreak().mapColor(MapColor.NONE)
		.isSuffocating { _, _, _ -> false }.isViewBlocking { _, _, _ -> false }.isValidSpawn { _, _, _, _ -> false }
		.sound(SoundType.AMETHYST_CLUSTER)
), EntityBlock {
	override fun isSignalSource(state: BlockState) = true

	override fun getSignal(state: BlockState, world: BlockGetter, pos: BlockPos, direction: Direction): Int {
		val blockEntity = world.getBlockEntity(pos) as? MageBlockEntity ?: return 0
		if (blockEntity.hasModifier(RedstoneModifier.TYPE))
			return blockEntity.getModifier(RedstoneModifier.TYPE).power
		return 0
	}

	override fun fallOn(world: Level, state: BlockState, pos: BlockPos, entity: Entity, fallDistance: Float) {
		val blockEntity = world.getBlockEntity(pos) as? MageBlockEntity
		if (blockEntity == null || !blockEntity.hasModifier(BouncyModifier.TYPE))
			super.fallOn(world, state, pos, entity, fallDistance)
	}

	override fun updateEntityAfterFallOn(world: BlockGetter, entity: Entity) {
		val blockEntity = world.getBlockEntity(entity.blockPosition().below()) as? MageBlockEntity
		if (blockEntity != null && blockEntity.hasModifier(BouncyModifier.TYPE)) {
			val velocity = entity.deltaMovement
			if (velocity.y < 0) {
				entity.setDeltaMovement(velocity.x, -velocity.y, velocity.z)
				entity.fallDistance = 0f
			}
		} else
			super.updateEntityAfterFallOn(world, entity)
	}

	// Upstream did the cascade in onBreak, which it also called itself (with no player) when a lifespan ran
	// out. On 1.21 playerWillDestroy needs a player, so the shared part lives in shatter().
	override fun playerWillDestroy(world: Level, pos: BlockPos, state: BlockState, player: Player): BlockState {
		if ((world.getBlockEntity(pos) as? MageBlockEntity)?.hasModifier(VolatileModifier.TYPE) == true)
			shatterNeighbours(world, pos)
		return super.playerWillDestroy(world, pos, state, player)
	}

	override fun newBlockEntity(pos: BlockPos, state: BlockState) = MageBlockEntity(pos, state)

	override fun <T : BlockEntity> getTicker(world: Level, state: BlockState, type: BlockEntityType<T>): BlockEntityTicker<T> =
		BlockEntityTicker { level, position, blockState, blockEntity ->
			(blockEntity as? MageBlockEntity)?.modifiers?.values?.toList()?.forEach { it.tick(level, position, blockState) }
		}

	companion object {
		/** Breaks a mage block (no drops) and, if it is volatile, every mage block touching it, recursively. */
		fun shatter(world: Level, pos: BlockPos) {
			if (world.isClientSide) return
			val blockEntity = world.getBlockEntity(pos) as? MageBlockEntity ?: return
			val volatile = blockEntity.hasModifier(VolatileModifier.TYPE)
			world.destroyBlock(pos, false)
			if (volatile)
				shatterNeighbours(world, pos)
		}

		private fun shatterNeighbours(world: Level, pos: BlockPos) {
			for (direction in Direction.entries) {
				val neighbour = pos.relative(direction)
				if (world.getBlockState(neighbour).block is MageBlock)
					shatter(world, neighbour)
			}
		}
	}
}
