package miyucomics.hexical.feature.mage_hand

import com.mojang.authlib.GameProfile
import net.neoforged.neoforge.common.CommonHooks
import net.neoforged.neoforge.common.util.FakePlayer
import net.neoforged.neoforge.common.util.FakePlayerFactory
import net.minecraft.world.entity.Pose
import net.minecraft.world.entity.projectile.ProjectileUtil
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.context.UseOnContext
import net.minecraft.server.level.ServerPlayer
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.InteractionResult
import net.minecraft.world.InteractionHand
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.EntityHitResult
import net.minecraft.world.phys.HitResult
import net.minecraft.core.BlockPos
import net.minecraft.world.phys.AABB
import net.minecraft.core.Direction
import net.minecraft.world.phys.Vec3
import net.minecraft.world.level.ClipContext
import kotlin.math.atan2
import kotlin.math.sqrt

object FakeInteractionUtils {
	private fun createFakePlayer(world: ServerLevel, pos: Vec3, lookDir: Vec3, stack: ItemStack, owner: ServerPlayer?, sneak: Boolean): FakePlayer {
		val fakePlayer = if (owner == null)
			FakePlayerFactory.getMinecraft(world)
		else
			FakePlayerFactory.get(world, GameProfile(owner.uuid, "[Hexical Mage InteractionHand]"))

		val pose = if (sneak) Pose.CROUCHING else Pose.STANDING
		fakePlayer.setPos(pos.x, pos.y - fakePlayer.getEyeHeight(pose), pos.z)
		fakePlayer.isShiftKeyDown = sneak

		val horizon = sqrt(lookDir.x * lookDir.x + lookDir.z * lookDir.z)
		val yaw = Math.toDegrees(atan2(-lookDir.x, lookDir.z)).toFloat()
		val pitch = Math.toDegrees(atan2(-lookDir.y, horizon)).toFloat()
		fakePlayer.yRot = yaw
		fakePlayer.yHeadRot = yaw
		fakePlayer.xRot = pitch

		fakePlayer.setItemInHand(InteractionHand.MAIN_HAND, stack)
		return fakePlayer
	}

	fun rightClickAt(world: ServerLevel, stack: ItemStack, owner: ServerPlayer?, position: Vec3, rotation: Vec3, reach: Double = 4.5, sneak: Boolean = false): List<ItemStack> {
		val fakePlayer = createFakePlayer(world, position, rotation.normalize(), stack, owner, sneak)
		val raycastEnd = position.add(rotation.scale(reach))
		val box = AABB(position, raycastEnd).inflate(1.0)

		val blockHit = world.clip(ClipContext(position, raycastEnd, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, fakePlayer))
		val entityHit = ProjectileUtil.getEntityHitResult(fakePlayer, position, raycastEnd, box, { entity -> !entity.isSpectator && entity.isPickable }, blockHit?.location?.distanceToSqr(position) ?: (reach * reach))
		val hitResult = entityHit ?: blockHit ?: BlockHitResult.miss(raycastEnd, Direction.getNearest(rotation.x, rotation.y, rotation.z), BlockPos.containing(raycastEnd))

		var actionResult = InteractionResult.PASS
		when (hitResult) {
			is EntityHitResult -> {
				val target = hitResult.entity
				// NeoForge 1.21.1 port: Fabric's UseEntityCallback becomes NeoForge's EntityInteractSpecific event
				actionResult = CommonHooks.onInteractEntityAt(fakePlayer, target, hitResult, InteractionHand.MAIN_HAND) ?: InteractionResult.PASS
				if (actionResult == InteractionResult.PASS) actionResult = target.interactAt(fakePlayer, hitResult.location.subtract(target.position()), InteractionHand.MAIN_HAND)
				if (actionResult == InteractionResult.PASS) actionResult = fakePlayer.interactOn(target, InteractionHand.MAIN_HAND)
			}
			is BlockHitResult if hitResult.type != HitResult.Type.MISS -> {
				// NeoForge 1.21.1 port: the game mode's useItemOn fires the RightClickBlock event (Fabric's UseBlockCallback),
				// then tries the block (unless sneaking with an item) and then the held item, like the upstream steps did.
				actionResult = fakePlayer.gameMode.useItemOn(fakePlayer, world, fakePlayer.mainHandItem, InteractionHand.MAIN_HAND, hitResult)
			}
		}

		if (actionResult == InteractionResult.PASS) {
			val itemResult = fakePlayer.mainHandItem.use(world, fakePlayer, InteractionHand.MAIN_HAND)
			if (itemResult.result.consumesAction())
				fakePlayer.setItemInHand(InteractionHand.MAIN_HAND, itemResult.getObject())
		}

		return fakePlayer.inventory.items + fakePlayer.inventory.armor + fakePlayer.inventory.offhand
	}
}