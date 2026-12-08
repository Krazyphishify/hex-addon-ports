package miyucomics.hexical.feature.prestidigitation.handlers

import miyucomics.hexical.neoforge.IotaNbt
import net.minecraft.world.level.block.AbstractFurnaceBlock
import net.minecraft.world.level.block.BeehiveBlock
import net.minecraft.world.level.block.BellBlock
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.ButtonBlock
import net.minecraft.world.level.block.ConcretePowderBlock
import net.minecraft.world.level.block.DispenserBlock
import net.minecraft.world.level.block.JukeboxBlock
import net.minecraft.world.level.block.RotatedPillarBlock
import net.minecraft.world.level.block.SweetBerryBushBlock
import net.minecraft.world.level.block.TntBlock
import at.petrak.hexcasting.api.casting.circles.BlockEntityAbstractImpetus
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.iota.IotaType
import at.petrak.hexcasting.api.mod.HexTags
import at.petrak.hexcasting.common.blocks.akashic.BlockEntityAkashicBookshelf
import at.petrak.hexcasting.common.lib.HexBlocks
import miyucomics.hexical.feature.prestidigitation.interfaces.PrestidigitationHandler
import miyucomics.hexical.feature.prestidigitation.interfaces.PrestidigitationHandlerBlock
import miyucomics.hexical.misc.CastingUtils
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity
import net.minecraft.world.level.block.entity.BeehiveBlockEntity
import net.minecraft.world.level.block.entity.BellBlockEntity
import net.minecraft.world.level.block.entity.JukeboxBlockEntity
import net.minecraft.world.level.block.state.properties.BellAttachType
import net.minecraft.world.level.block.state.properties.ComparatorMode
import net.minecraft.world.item.AxeItem
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.item.ShovelItem
import net.minecraft.tags.BlockTags
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.player.Player
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundSource
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.level.block.state.properties.BlockStateProperties
import net.minecraft.core.BlockPos
import net.minecraft.world.level.gameevent.GameEvent

object PrestidigitationHandlersBlock {
	fun init(register: (PrestidigitationHandler) -> Unit) {
		register(object : PrestidigitationHandlerBlock() {
			override fun canAffectBlock(env: CastingEnvironment, pos: BlockPos) = getBlockState(env, pos).`is`(Blocks.COMPARATOR)
			override fun affect(env: CastingEnvironment, pos: BlockPos) {
				val state = getBlockState(env, pos)
				setBlockState(env, pos, state.setValue(BlockStateProperties.MODE_COMPARATOR, when (state.getValue(BlockStateProperties.MODE_COMPARATOR)) {
					ComparatorMode.COMPARE -> ComparatorMode.SUBTRACT
					ComparatorMode.SUBTRACT -> ComparatorMode.COMPARE
				}))
			}
		})

		register(object : PrestidigitationHandlerBlock() {
			override fun canAffectBlock(env: CastingEnvironment, pos: BlockPos) = getBlockState(env, pos).`is`(Blocks.PUMPKIN)
			override fun affect(env: CastingEnvironment, pos: BlockPos) {
				setBlockState(env, pos, Blocks.CARVED_PUMPKIN.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, BlockStateProperties.HORIZONTAL_FACING.possibleValues.random()))
			}
		})

		register(object : PrestidigitationHandlerBlock() {
			override fun canAffectBlock(env: CastingEnvironment, pos: BlockPos) = AxeItem.STRIPPABLES.containsKey(getBlock(env, pos))
			override fun affect(env: CastingEnvironment, pos: BlockPos) {
				setBlockState(env, pos, AxeItem.STRIPPABLES[getBlock(env, pos)]!!.defaultBlockState().setValue(RotatedPillarBlock.AXIS, env.world.getBlockState(pos).getValue(RotatedPillarBlock.AXIS)))
			}
		})

		register(object : PrestidigitationHandlerBlock() {
			override fun canAffectBlock(env: CastingEnvironment, pos: BlockPos) = ShovelItem.FLATTENABLES.containsKey(getBlock(env, pos))
			override fun affect(env: CastingEnvironment, pos: BlockPos) {
				setBlockState(env, pos, ShovelItem.FLATTENABLES[getBlock(env, pos)]!!)
			}
		})

		register(object : PrestidigitationHandlerBlock() {
			override fun canAffectBlock(env: CastingEnvironment, pos: BlockPos) = getBlockState(env, pos).`is`(BlockTags.BUTTONS)
			override fun affect(env: CastingEnvironment, pos: BlockPos) {
				val state = getBlockState(env, pos)
				(state.block as ButtonBlock).press(state, env.world, pos, env.castingEntity as? Player)
				(state.block as ButtonBlock).playSound(null, env.world, pos, true)
				env.world.gameEvent(null, GameEvent.BLOCK_ACTIVATE, pos)
			}
		})

		register(object : PrestidigitationHandlerBlock() {
			override fun canAffectBlock(env: CastingEnvironment, pos: BlockPos) = getBlockState(env, pos).`is`(BlockTags.FIRE)
			override fun affect(env: CastingEnvironment, pos: BlockPos) {
				env.world.removeBlock(pos, false)
			}
		})

		register(object : PrestidigitationHandlerBlock() {
			override fun canAffectBlock(env: CastingEnvironment, pos: BlockPos) = getBlockState(env, pos).`is`(BlockTags.SOUL_FIRE_BASE_BLOCKS) && getBlockState(env, pos.above()).isAir
			override fun affect(env: CastingEnvironment, pos: BlockPos) {
				setBlockState(env, pos.above(), Blocks.SOUL_FIRE.defaultBlockState())
			}
		})

		register(object : PrestidigitationHandlerBlock() {
			override fun canAffectBlock(env: CastingEnvironment, pos: BlockPos) = getBlockState(env, pos).`is`(BlockTags.PRESSURE_PLATES)
			override fun affect(env: CastingEnvironment, pos: BlockPos) {
				val state = getBlockState(env, pos)
				setBlockState(env, pos, state.setValue(BlockStateProperties.POWERED, !state.getValue(BlockStateProperties.POWERED)))
			}
		})

		register(object : PrestidigitationHandlerBlock() {
			override fun canAffectBlock(env: CastingEnvironment, pos: BlockPos) = getBlockState(env, pos).`is`(BlockTags.CAULDRONS)
			override fun affect(env: CastingEnvironment, pos: BlockPos) {
				setBlockState(env, pos, Blocks.CAULDRON.defaultBlockState())
			}
		})

		register(object : PrestidigitationHandlerBlock() {
			override fun canAffectBlock(env: CastingEnvironment, pos: BlockPos): Boolean {
				val state = getBlockState(env, pos)
				return state.`is`(BlockTags.CANDLES) || state.`is`(BlockTags.CANDLE_CAKES) || state.`is`(BlockTags.CAMPFIRES)
			}

			override fun affect(env: CastingEnvironment, pos: BlockPos) {
				val state = getBlockState(env, pos)
				setBlockState(env, pos, state.setValue(BlockStateProperties.LIT, !state.getValue(BlockStateProperties.LIT)))
			}
		})

		register(object : PrestidigitationHandlerBlock() {
			override fun canAffectBlock(env: CastingEnvironment, pos: BlockPos): Boolean {
				val state = getBlockState(env, pos)
				return state.`is`(BlockTags.DOORS) || state.`is`(BlockTags.TRAPDOORS) || state.`is`(BlockTags.FENCE_GATES)
			}

			override fun affect(env: CastingEnvironment, pos: BlockPos) {
				val state = getBlockState(env, pos)
				setBlockState(env, pos, state.setValue(BlockStateProperties.OPEN, !state.getValue(BlockStateProperties.OPEN)))
			}
		})

		register(object : PrestidigitationHandlerBlock() {
			override fun canAffectBlock(env: CastingEnvironment, pos: BlockPos): Boolean {
				val state = getBlockState(env, pos)
				return state.`is`(BlockTags.BEEHIVES) && state.getValue(BeehiveBlock.HONEY_LEVEL) == 5
			}

			override fun affect(env: CastingEnvironment, pos: BlockPos) {
				val state = getBlockState(env, pos)
				env.world.playSound(null, pos, SoundEvents.BEEHIVE_SHEAR, SoundSource.BLOCKS, 1f, 1f)
				BeehiveBlock.dropHoneycomb(env.world, pos)
				(state.block as BeehiveBlock).releaseBeesAndResetHoneyLevel(env.world, state, pos, env.castingEntity as? ServerPlayer, BeehiveBlockEntity.BeeReleaseStatus.BEE_RELEASED)
				env.world.gameEvent(null, GameEvent.SHEAR, pos)
			}
		})

		register(object : PrestidigitationHandlerBlock() {
			override fun canAffectBlock(env: CastingEnvironment, pos: BlockPos) = getBlockState(env, pos).`is`(Blocks.NOTE_BLOCK)
			override fun affect(env: CastingEnvironment, pos: BlockPos) {
				env.world.blockEvent(pos, Blocks.NOTE_BLOCK, 0, 0)
				env.world.gameEvent(null, GameEvent.NOTE_BLOCK_PLAY, pos)
			}
		})

		register(object : PrestidigitationHandlerBlock() {
			override fun canAffectBlock(env: CastingEnvironment, pos: BlockPos) = getBlockState(env, pos).`is`(Blocks.BELL)
			override fun affect(env: CastingEnvironment, pos: BlockPos) {
				val state = getBlockState(env, pos)
				val facing = state.getValue(BellBlock.FACING)
				val ringDirection = when (state.getValue(BellBlock.ATTACHMENT)) {
					BellAttachType.SINGLE_WALL -> facing.clockWise
					BellAttachType.DOUBLE_WALL -> facing.clockWise
					else -> facing
				}
				(env.world.getBlockEntity(pos) as BellBlockEntity).onHit(ringDirection)
				env.world.playSound(null, pos, SoundEvents.BELL_BLOCK, SoundSource.BLOCKS, 2.0f, 1.0f)
				env.world.gameEvent(env.castingEntity, GameEvent.BLOCK_CHANGE, pos)
			}
		})

		register(object : PrestidigitationHandlerBlock() {
			override fun canAffectBlock(env: CastingEnvironment, pos: BlockPos) = getBlock(env, pos) is DispenserBlock
			override fun affect(env: CastingEnvironment, pos: BlockPos) {
				val state = getBlockState(env, pos)
				state.tick(env.world as ServerLevel, pos, env.world.random)
			}
		})

		register(object : PrestidigitationHandlerBlock() {
			override fun canAffectBlock(env: CastingEnvironment, pos: BlockPos) = getBlockState(env, pos).`is`(Blocks.TNT)
			override fun affect(env: CastingEnvironment, pos: BlockPos) {
				TntBlock.explode(env.world, pos)
				env.world.removeBlock(pos, false)
			}
		})

		register(object : PrestidigitationHandlerBlock() {
			override fun canAffectBlock(env: CastingEnvironment, pos: BlockPos) = env.castingEntity is ServerPlayer && getBlockState(env, pos).`is`(HexBlocks.AKASHIC_BOOKSHELF.get())
			override fun affect(env: CastingEnvironment, pos: BlockPos) {
				val caster = env.castingEntity as ServerPlayer
				val iota = (env.world.getBlockEntity(pos) as BlockEntityAkashicBookshelf).iota ?: return
				CastingUtils.giveIota(caster, iota)
			}
		})

		register(object : PrestidigitationHandlerBlock() {
			override fun canAffectBlock(env: CastingEnvironment, pos: BlockPos) = env.castingEntity is ServerPlayer && getBlockState(env, pos).`is`(HexTags.Blocks.IMPETI)
			override fun affect(env: CastingEnvironment, pos: BlockPos) {
				(env.world.getBlockEntity(pos) as BlockEntityAbstractImpetus).startExecution(env.castingEntity as ServerPlayer)
			}
		})

		register(object : PrestidigitationHandlerBlock() {
			override fun canAffectBlock(env: CastingEnvironment, pos: BlockPos) = env.castingEntity is ServerPlayer && getBlock(env, pos) is ConcretePowderBlock
			override fun affect(env: CastingEnvironment, pos: BlockPos) {
				val powder = getBlock(env, pos) as ConcretePowderBlock
				env.world.setBlockAndUpdate(pos, powder.concrete.defaultBlockState())
			}
		})

		register(PrestidigitationHandlerBlock.blockEntity(AbstractFurnaceBlockEntity::class.java) { world, pos, furnace ->
			furnace.litTime += AbstractFurnaceBlockEntity.BURN_TIME_STANDARD
			furnace.litDuration = furnace.litTime
			world.setBlockAndUpdate(pos, world.getBlockState(pos).setValue(AbstractFurnaceBlock.LIT, true))
			furnace.setChanged()
		})

		register(object : PrestidigitationHandlerBlock() {
			override fun canAffectBlock(env: CastingEnvironment, pos: BlockPos) = getBlockState(env, pos).`is`(Blocks.DRAGON_EGG)
			override fun affect(env: CastingEnvironment, pos: BlockPos) {
				getBlockState(env, pos).attack(env.world, pos, null)
			}
		})

		register(object : PrestidigitationHandlerBlock() {
			override fun canAffectBlock(env: CastingEnvironment, pos: BlockPos) = getBlockState(env, pos).`is`(Blocks.SWEET_BERRY_BUSH)
			override fun affect(env: CastingEnvironment, pos: BlockPos) {
				val state = getBlockState(env, pos)
				val fullyGrown = state.getValue(SweetBerryBushBlock.AGE) == 3
				Block.popResource(env.world, pos, ItemStack(Items.SWEET_BERRIES, 1 + env.world.random.nextInt(2) + (if (fullyGrown) 1 else 0)))
				env.world.playSound(null, pos, SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, SoundSource.BLOCKS, 1.0f, 0.8f + env.world.random.nextFloat() * 0.4f)

				val newState = state.setValue(SweetBerryBushBlock.AGE, 1)
				env.world.setBlock(pos, newState, Block.UPDATE_CLIENTS)
				env.world.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(env.castingEntity, newState))
			}
		})

		register(object : PrestidigitationHandlerBlock() {
			override fun canAffectBlock(env: CastingEnvironment, pos: BlockPos) = getBlockState(env, pos).`is`(Blocks.JUKEBOX)
			override fun affect(env: CastingEnvironment, pos: BlockPos) {
				val state = getBlockState(env, pos)
				val jukebox = env.world.getBlockEntity(pos)
				if (state.getValue(JukeboxBlock.HAS_RECORD) && jukebox is JukeboxBlockEntity)
					jukebox.popOutTheItem()
			}
		})
	}
}