package miyucomics.hexical.feature.mage_hand

import at.petrak.hexcasting.api.casting.RenderedSpell
import at.petrak.hexcasting.api.casting.castables.SpellAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.getBlockPos
import at.petrak.hexcasting.api.casting.getEntity
import at.petrak.hexcasting.api.casting.iota.EntityIota
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.iota.Vec3Iota
import at.petrak.hexcasting.api.casting.mishaps.MishapBadCaster
import at.petrak.hexcasting.api.casting.mishaps.MishapInvalidIota
import at.petrak.hexcasting.api.misc.MediaConstants
import miyucomics.hexical.feature.wristpocket.NeedsWristpocketMishap
import miyucomics.hexical.feature.wristpocket.WristpocketUtils
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.ItemInteractionResult
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.context.UseOnContext
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.Vec3

// Port note: this is Hexical 2.0.0's Mage Hand (upstream e0d7ef9), restored at a player's request
// (issue #16). It uses the item in the caster's wristpocket on an entity or block, and only works
// for player casters. Upstream later replaced it with a 4-argument fake-player version.
object OpMageHand : SpellAction {
	override val argc = 1
	override fun execute(args: List<Iota>, env: CastingEnvironment): SpellAction.Result {
		if (env.castingEntity !is ServerPlayer)
			throw MishapBadCaster()

		val wristpocket = WristpocketUtils.getWristpocketStack(env) ?: throw NeedsWristpocketMishap()

		when (val iota = args[0]) {
			is EntityIota -> {
				val entity = args.getEntity(env.world, 0, argc)
				env.assertEntityInRange(entity)
				return SpellAction.Result(EntitySpell(entity, wristpocket), MediaConstants.DUST_UNIT, listOf())
			}
			is Vec3Iota -> {
				val position = args.getBlockPos(0, argc)
				env.assertPosInRange(position)
				return SpellAction.Result(BlockSpell(position, wristpocket), MediaConstants.DUST_UNIT, listOf())
			}
			else -> throw MishapInvalidIota.of(iota, 0, "entity_or_vector")
		}
	}

	private data class BlockSpell(val position: BlockPos, val wristpocket: ItemStack) : RenderedSpell {
		override fun cast(env: CastingEnvironment) {
			val caster = env.castingEntity as ServerPlayer
			val hand = env.castingHand
			val originalItem = caster.getItemInHand(hand)

			caster.setItemInHand(hand, wristpocket)
			val hit = BlockHitResult(Vec3.atCenterOf(position), Direction.UP, position, false)
			val state = env.world.getBlockState(position)
			// 1.20's Block.onUse is split in 1.21 into useItemOn and useWithoutItem.
			val itemResult = state.useItemOn(caster.getItemInHand(hand), env.world, caster, hand, hit)
			val accepted = if (itemResult == ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION)
				state.useWithoutItem(env.world, caster, hit).consumesAction()
			else
				itemResult.consumesAction()
			if (!accepted)
				caster.getItemInHand(hand).useOn(UseOnContext(caster, hand, hit))

			WristpocketUtils.setWristpocketStack(env, caster.getItemInHand(hand))
			caster.setItemInHand(hand, originalItem)
		}
	}

	private data class EntitySpell(val entity: Entity, val wristpocket: ItemStack) : RenderedSpell {
		override fun cast(env: CastingEnvironment) {
			val caster = env.castingEntity as ServerPlayer
			val hand = env.castingHand
			val originalItem = caster.getItemInHand(hand)

			caster.setItemInHand(hand, wristpocket)
			val result = entity.interact(caster, hand)
			if (!result.consumesAction() && entity is LivingEntity)
				caster.getItemInHand(hand).interactLivingEntity(caster, entity, hand)

			WristpocketUtils.setWristpocketStack(env, caster.getItemInHand(hand))
			caster.setItemInHand(hand, originalItem)
		}
	}
}
