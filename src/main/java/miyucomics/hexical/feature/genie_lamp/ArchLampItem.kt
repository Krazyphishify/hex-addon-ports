package miyucomics.hexical.feature.genie_lamp

import miyucomics.hexical.neoforge.IotaNbt
import miyucomics.hexical.neoforge.editTag
import miyucomics.hexical.neoforge.customTag
import miyucomics.hexical.neoforge.customTagOrEmpty
import miyucomics.hexical.neoforge.hasCustomTag
import at.petrak.hexcasting.api.casting.eval.vm.CastingImage
import at.petrak.hexcasting.api.casting.eval.vm.CastingVM
import at.petrak.hexcasting.api.casting.iota.IotaType
import at.petrak.hexcasting.api.casting.iota.NullIota
import at.petrak.hexcasting.api.misc.MediaConstants
import at.petrak.hexcasting.api.utils.mediaBarColor
import at.petrak.hexcasting.api.utils.mediaBarWidth
import at.petrak.hexcasting.api.utils.putCompound
import at.petrak.hexcasting.api.utils.serializeToNBT
import at.petrak.hexcasting.common.items.magic.ItemMediaHolder
import miyucomics.hexical.init.HexicalSounds
import miyucomics.hexical.misc.CastingUtils
import miyucomics.hexical.misc.TextUtilities
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.nbt.Tag
import net.minecraft.server.level.ServerPlayer
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundSource
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.TextColor
import net.minecraft.world.InteractionHand
import net.minecraft.world.item.Rarity
import net.minecraft.world.InteractionResultHolder
import net.minecraft.world.level.GameType
import net.minecraft.world.level.Level

object ArchLampItem : Item(Properties().stacksTo(1).rarity(Rarity.EPIC)) {
	override fun use(world: Level, user: Player, hand: InteractionHand): InteractionResultHolder<ItemStack> {
		val stack = user.getItemInHand(hand)
		if (stack.customTag?.contains("hex", Tag.TAG_LIST.toInt()) != true)
			return InteractionResultHolder.fail(stack)

		val stackNbt = stack.customTagOrEmpty
		if (!stackNbt.contains("active"))
			stack.editTag { it.putBoolean("active", false) }

		if (world.isClientSide) {
			world.playLocalSound(user.x, user.y, user.z, if (stackNbt.getBoolean("active")) HexicalSounds.LAMP_DEACTIVATE else HexicalSounds.LAMP_ACTIVATE, SoundSource.MASTER, 1f, 1f, true)
			return InteractionResultHolder.success(stack)
		}

		if (stackNbt.getBoolean("active")) {
			val vm = CastingVM(CastingImage(), LampCastEnv(user as ServerPlayer, hand, true, stack))
			vm.queueExecuteAndWrapIotas(CastingUtils.getHex(stackNbt, world as ServerLevel), world)
			stack.editTag { it.putBoolean("active", false) }
			return InteractionResultHolder.success(stack)
		}

		stack.editTag {
			it.putBoolean("active", true)
			it.putCompound("position", user.eyePosition.serializeToNBT())
			it.putCompound("rotation", user.lookAngle.serializeToNBT())
			it.putCompound("velocity", user.deltaMovement.serializeToNBT())
			it.putCompound("storage", IotaNbt.serialize(NullIota()))
			it.putLong("start_time", world.gameTime)
		}

		return InteractionResultHolder.success(stack)
	}

	override fun inventoryTick(stack: ItemStack, world: Level, user: Entity, slot: Int, selected: Boolean) {
		if (world.isClientSide) return
		if (user !is ServerPlayer) return
		if (!stack.hasCustomTag()) return
		if (!stack.customTagOrEmpty.getBoolean("active")) return
		if (CastingUtils.getMedia(stack.customTag!!) == 0L) return
		if (user.gameMode.gameModeForPlayer == GameType.SPECTATOR) return
		val vm = CastingVM(CastingImage(), LampCastEnv(user, InteractionHand.MAIN_HAND, false, stack))
		vm.queueExecuteAndWrapIotas(CastingUtils.getHex(stack.customTag!!, world as ServerLevel), world)
	}

	override fun isBarVisible(stack: ItemStack) = stack.hasCustomTag() && CastingUtils.getMaxMedia(stack.customTag!!) > 0

	override fun getBarColor(stack: ItemStack): Int {
		if (stack.hasCustomTag())
			return mediaBarColor(CastingUtils.getMedia(stack.customTag!!), CastingUtils.getMaxMedia(stack.customTag!!))
		return 0
	}

	override fun getBarWidth(stack: ItemStack): Int {
		if (stack.hasCustomTag())
			return mediaBarWidth(CastingUtils.getMedia(stack.customTag!!), CastingUtils.getMaxMedia(stack.customTag!!))
		return 0
	}

	override fun appendHoverText(stack: ItemStack, tooltipCtx: Item.TooltipContext, tooltip: MutableList<Component>, context: TooltipFlag) {
		if (!stack.hasCustomTag())
			return
		val media = CastingUtils.getMedia(stack.customTag!!)
		val maxMedia = CastingUtils.getMaxMedia(stack.customTag!!)
		tooltip.add(Component.translatable("hexcasting.tooltip.media_amount.advanced",
			Component.literal(TextUtilities.DUST_AMOUNT.format((media / MediaConstants.DUST_UNIT.toFloat()).toDouble())).withStyle { style -> style.withColor(ItemMediaHolder.HEX_COLOR) },
			Component.translatable("hexcasting.tooltip.media", TextUtilities.DUST_AMOUNT.format((maxMedia / MediaConstants.DUST_UNIT.toFloat()).toDouble())).withStyle { style -> style.withColor(ItemMediaHolder.HEX_COLOR) },
			Component.literal(TextUtilities.PERCENTAGE.format((100f * media / maxMedia).toDouble()) + "%").withStyle { style -> style.withColor(TextColor.fromRgb(mediaBarColor(media, maxMedia))) }
		))
	}
}