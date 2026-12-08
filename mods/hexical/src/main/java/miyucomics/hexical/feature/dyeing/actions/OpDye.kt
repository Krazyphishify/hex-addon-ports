package miyucomics.hexical.feature.dyeing.actions

import net.minecraft.server.level.ServerPlayer
import at.petrak.hexcasting.api.casting.ParticleSpray
import at.petrak.hexcasting.api.casting.RenderedSpell
import at.petrak.hexcasting.api.casting.castables.SpellAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.eval.env.PlayerBasedCastEnv
import at.petrak.hexcasting.api.casting.getBlockPos
import at.petrak.hexcasting.api.casting.getEntity
import at.petrak.hexcasting.api.casting.iota.EntityIota
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.iota.Vec3Iota
import at.petrak.hexcasting.api.casting.mishaps.MishapInvalidIota
import at.petrak.hexcasting.api.misc.MediaConstants
import miyucomics.hexical.feature.dyeing.*
import miyucomics.hexical.init.HexicalAdvancements
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.animal.Sheep
import net.minecraft.world.level.block.state.properties.Property
import net.minecraft.world.item.DyeColor
import net.minecraft.core.BlockPos
import net.minecraft.world.phys.Vec3

object OpDye : SpellAction {
	override val argc = 2
	override fun execute(args: List<Iota>, env: CastingEnvironment): SpellAction.Result {
		val dye = args.getDye(1, argc)
		when (args[0]) {
			is EntityIota -> {
				val entity = args.getEntity(env.world, 0, argc)
				env.assertEntityInRange(entity)
				val handler = DyeingEntityRegistry.resolve(entity, dye) ?: throw DyeableMishap(entity.position())
				return SpellAction.Result(EntitySpell(entity, dye, handler), MediaConstants.DUST_UNIT / 8, listOf(ParticleSpray.cloud(entity.position(), 1.0)))
			}
			is Vec3Iota -> {
				val position = args.getBlockPos(0, argc)
				env.assertPosInRange(position)
				val state = env.world.getBlockState(position)
				val result = DyeingUtils.getResult(state.block, dye) ?: throw DyeableMishap(position.getCenter())
				return SpellAction.Result(BlockSpell(position, state, result), MediaConstants.DUST_UNIT / 8, listOf(ParticleSpray.cloud(Vec3.atCenterOf(position), 1.0)))
			}
			else -> throw MishapInvalidIota.of(args[0], 1, "entity_or_vector")
		}
	}

	private data class EntitySpell(val entity: Entity, val dye: DyeOption, val handler: DyeEntityHandler<*>) : RenderedSpell {
		override fun cast(env: CastingEnvironment) {
			if (env is PlayerBasedCastEnv && entity is Sheep && entity.color == DyeColor.BLUE && dye == DyeOption.RED)
				HexicalAdvancements.TRANSITION_SHEEP.trigger((env.castingEntity as ServerPlayer))
			handler.applyTo(entity, dye)
		}
	}

	private data class BlockSpell(val pos: BlockPos, val oldState: BlockState, val newBlock: Block) : RenderedSpell {
		override fun cast(env: CastingEnvironment) {
			var newState = newBlock.defaultBlockState()
			oldState.properties.filter(newState.properties::contains).forEach {
				@Suppress("UNCHECKED_CAST")
				val prop = it as Property<Comparable<Any>>
				newState = newState.setValue(prop, oldState.getValue(prop))
			}
			val oldNbt = env.world.getBlockEntity(pos)?.saveWithoutMetadata(env.world.registryAccess())
			env.world.removeBlockEntity(pos)
			env.world.setBlockAndUpdate(pos, newState)
			if (oldNbt != null) {
				env.world.getBlockEntity(pos)?.let { newEntity ->
					newEntity.loadWithComponents(oldNbt, env.world.registryAccess())
					newEntity.setChanged()
				}
			}
		}
	}
}