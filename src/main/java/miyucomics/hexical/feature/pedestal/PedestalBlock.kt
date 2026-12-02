package miyucomics.hexical.feature.pedestal

import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.EntityBlock
import net.minecraft.world.level.block.SimpleWaterloggedBlock
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.shapes.CollisionContext
import at.petrak.hexcasting.api.block.circle.BlockCircleComponent
import at.petrak.hexcasting.api.casting.circles.ICircleComponent.ControlFlow
import at.petrak.hexcasting.api.casting.eval.env.CircleCastEnv
import at.petrak.hexcasting.api.casting.eval.vm.CastingImage
import miyucomics.hexical.init.HexicalBlocks
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityTicker
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.level.pathfinder.PathComputationType
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.material.FluidState
import net.minecraft.world.level.material.Fluids
import net.minecraft.world.Container
import net.minecraft.world.item.context.BlockPlaceContext
import net.minecraft.world.item.ItemStack
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.level.block.state.StateDefinition
import net.minecraft.world.level.block.state.properties.DirectionProperty
import net.minecraft.world.level.block.state.properties.BlockStateProperties
import net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED
import net.minecraft.world.InteractionResult
import net.minecraft.world.InteractionHand
import net.minecraft.world.Containers
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.world.phys.shapes.VoxelShape
import net.minecraft.world.phys.shapes.Shapes
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelAccessor
import com.mojang.serialization.MapCodec
import net.minecraft.world.ItemInteractionResult
import java.util.*

open class PedestalBlock : BlockCircleComponent(Properties.ofFullCopy(Blocks.DEEPSLATE_TILES).strength(4f, 4f)), EntityBlock, SimpleWaterloggedBlock {
	init {
		registerDefaultState(stateDefinition.any()
			.setValue(ENERGIZED, false)
			.setValue(FACING, Direction.NORTH)
			.setValue(WATERLOGGED, false))
	}

	override fun codec(): MapCodec<out PedestalBlock> = simpleCodec { PedestalBlock() }

	override fun setPlacedBy(world: Level, pos: BlockPos, state: BlockState, placer: LivingEntity?, stack: ItemStack) {
		(world.getBlockEntity(pos) as PedestalBlockEntity).onBlockPlace()
		super.setPlacedBy(world, pos, state, placer, stack)
	}

	override fun onRemove(state: BlockState, world: Level, pos: BlockPos, newState: BlockState, moved: Boolean) {
		if (state.`is`(newState.block))
			return
		val pedestal = world.getBlockEntity(pos)
		if (pedestal is PedestalBlockEntity) {
			Containers.dropContents(world, pos, pedestal)
			world.updateNeighbourForOutputSignal(pos, this)
			pedestal.onBlockBreak()
		}
		super.onRemove(state, world, pos, newState, moved)
	}

	override fun isPathfindable(state: BlockState, navigationType: PathComputationType) = false

	// NeoForge 1.21.1 port: the old onUse is split into useItemOn/useWithoutItem
	override fun useItemOn(stack: ItemStack, state: BlockState, world: Level, pos: BlockPos, player: Player, hand: InteractionHand, hit: BlockHitResult): ItemInteractionResult {
		val pedestal = world.getBlockEntity(pos)
		if (pedestal is PedestalBlockEntity)
			return when (pedestal.onUse(player, hand)) {
				InteractionResult.SUCCESS, InteractionResult.SUCCESS_NO_ITEM_USED -> ItemInteractionResult.SUCCESS
				InteractionResult.CONSUME -> ItemInteractionResult.CONSUME
				InteractionResult.FAIL -> ItemInteractionResult.FAIL
				else -> ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION
			}
		return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION
	}

	override fun useWithoutItem(state: BlockState, world: Level, pos: BlockPos, player: Player, hit: BlockHitResult): InteractionResult {
		val pedestal = world.getBlockEntity(pos)
		if (pedestal is PedestalBlockEntity)
			return pedestal.onUse(player, InteractionHand.MAIN_HAND)
		return InteractionResult.PASS
	}

	override fun createBlockStateDefinition(builder: StateDefinition.Builder<Block, BlockState>) {
		super.createBlockStateDefinition(builder)
		builder.add(FACING, WATERLOGGED)
	}

	override fun canEnterFromDirection(enterDir: Direction, pos: BlockPos, state: BlockState, world: ServerLevel) = enterDir != this.normalDir(pos, state, world).opposite

	override fun acceptControlFlow(image: CastingImage, env: CircleCastEnv, enterDir: Direction, pos: BlockPos, state: BlockState, world: ServerLevel): ControlFlow {
		val exits = this.possibleExitDirections(pos, state, world)
		exits.remove(enterDir.opposite)
		return ControlFlow.Continue((world.getBlockEntity(pos) as PedestalBlockEntity).modifyImage(image), exits.map { dir -> exitPositionFromDirection(pos, dir) })
	}

	override fun possibleExitDirections(pos: BlockPos, state: BlockState, world: Level): EnumSet<Direction> {
		val exits = EnumSet.allOf(Direction::class.java)
		val normal = this.normalDir(pos, state, world)
		exits.remove(normal)
		exits.remove(normal.opposite)
		return exits
	}

	override fun particleHeight(pos: BlockPos, state: BlockState, world: Level) = PedestalBlockEntity.HEIGHT.toFloat()
	override fun normalDir(pos: BlockPos, state: BlockState, world: Level, recursionLeft: Int): Direction = state.getValue(FACING)

	override fun getStateForPlacement(ctx: BlockPlaceContext): BlockState = super.getStateForPlacement(ctx)!!.setValue(FACING, ctx.clickedFace).setValue(WATERLOGGED, ctx.level.getFluidState(ctx.clickedPos).`is`(Fluids.WATER))
	override fun getShape(state: BlockState, world: BlockGetter, pos: BlockPos, context: CollisionContext) = SHAPES[state.getValue(FACING)]
	override fun getFluidState(state: BlockState): FluidState = if (state.getValue(WATERLOGGED)) Fluids.WATER.getSource(false) else super.getFluidState(state)

	override fun updateShape(blockState: BlockState, direction: Direction, blockState2: BlockState, worldAccess: LevelAccessor, blockPos: BlockPos, blockPos2: BlockPos): BlockState {
		if (blockState.getValue(WATERLOGGED))
			worldAccess.scheduleTick(blockPos, Fluids.WATER, Fluids.WATER.getTickDelay(worldAccess))
		return super.updateShape(blockState, direction, blockState2, worldAccess, blockPos, blockPos2)
	}

	override fun getAnalogOutputSignal(state: BlockState, world: Level, pos: BlockPos): Int {
		val blockEntity = world.getBlockEntity(pos)
		if (blockEntity !is PedestalBlockEntity)
			return 0
		return AbstractContainerMenu.getRedstoneSignalFromContainer(blockEntity as Container)
	}

	override fun newBlockEntity(pos: BlockPos, state: BlockState) = PedestalBlockEntity(HexicalBlocks.PEDESTAL_BLOCK_ENTITY, pos, state)
	override fun <T : BlockEntity> getTicker(world: Level, state: BlockState, type: BlockEntityType<T>): BlockEntityTicker<T> = BlockEntityTicker { world1, _, _, blockEntity -> (blockEntity as PedestalBlockEntity).tick(world1) }

	companion object {
		val FACING: DirectionProperty = BlockStateProperties.FACING
		val SHAPES = EnumMap<Direction, VoxelShape>(Direction::class.java).apply {
			put(Direction.NORTH, Shapes.box(0.0, 0.0, 0.25, 1.0, 1.0, 1.0))
			put(Direction.SOUTH, Shapes.box(0.0, 0.0, 0.0, 1.0, 1.0, 0.75))
			put(Direction.EAST, Shapes.box(0.0, 0.0, 0.0, 0.75, 1.0, 1.0))
			put(Direction.WEST, Shapes.box(0.25, 0.0, 0.0, 1.0, 1.0, 1.0))
			put(Direction.UP, Shapes.box(0.0, 0.0, 0.0, 1.0, 0.75, 1.0))
			put(Direction.DOWN, Shapes.box(0.0, 0.25, 0.0, 1.0, 1.0, 1.0))
		}
	}
}