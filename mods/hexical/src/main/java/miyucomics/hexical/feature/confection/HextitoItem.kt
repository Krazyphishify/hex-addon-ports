package miyucomics.hexical.feature.confection

import miyucomics.hexical.neoforge.getList
import miyucomics.hexical.neoforge.containsTag
import miyucomics.hexical.neoforge.IotaNbt
import miyucomics.hexical.neoforge.customTagOrEmpty
import at.petrak.hexcasting.api.casting.eval.vm.CastingVM
import at.petrak.hexcasting.api.casting.iota.IotaType
import at.petrak.hexcasting.api.utils.*
import at.petrak.hexcasting.xplat.IXplatAbstractions
import miyucomics.hexical.misc.HexSerialization
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.food.FoodProperties
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.nbt.Tag
import net.minecraft.server.level.ServerPlayer
import net.minecraft.server.level.ServerLevel
import net.minecraft.network.chat.Component
import net.minecraft.ChatFormatting
import net.minecraft.world.InteractionHand
import net.minecraft.world.level.Level

object HextitoItem : Item(Properties().stacksTo(16).food(FoodProperties.Builder().alwaysEdible().fast().build())) {
	override fun getUseDuration(stack: ItemStack, entity: net.minecraft.world.entity.LivingEntity) = 10
	override fun finishUsingItem(stack: ItemStack, world: Level, user: LivingEntity): ItemStack {
		if (world.isClientSide)
			return super.finishUsingItem(stack, world, user)
		if (user !is ServerPlayer)
			return super.finishUsingItem(stack, world, user)
		val vm = CastingVM(IXplatAbstractions.INSTANCE.getStaffcastVM(user, user.usedItemHand).image.copy(), HextitoCastEnv(user, InteractionHand.MAIN_HAND))
		if (vm.image.parenCount == 0 && stack.customTagOrEmpty.contains("hex")) {
			vm.queueExecuteAndWrapIotas(HexSerialization.backwardsCompatibleReadHex(stack.customTagOrEmpty, "hex", world as ServerLevel), world)
			IXplatAbstractions.INSTANCE.setStaffcastImage(user, vm.image)
		}
		return super.finishUsingItem(stack, world, user)
	}

	override fun appendHoverText(stack: ItemStack, tooltipCtx: Item.TooltipContext, list: MutableList<Component>, context: TooltipFlag) {
		if (!stack.containsTag("hex"))
			return
		list.add("hexical.hextito.hex".asTranslatedComponent(
			stack.getList("hex", Tag.TAG_COMPOUND.toInt())!!
				.fold(Component.empty()) { acc, curr ->
					acc.append(IotaNbt.display(curr.asCompound))
				}
		).styledWith(ChatFormatting.GRAY))
	}
}