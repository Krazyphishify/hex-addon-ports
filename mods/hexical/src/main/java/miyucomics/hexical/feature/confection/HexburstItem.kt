package miyucomics.hexical.feature.confection

import miyucomics.hexical.neoforge.getList
import miyucomics.hexical.neoforge.IotaNbt
import miyucomics.hexical.neoforge.customTagOrEmpty
import at.petrak.hexcasting.api.casting.iota.GarbageIota
import at.petrak.hexcasting.api.casting.iota.IotaType
import at.petrak.hexcasting.api.utils.asTranslatedComponent
import miyucomics.hexical.neoforge.containsTag
import miyucomics.hexical.misc.CastingUtils
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.food.FoodProperties
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.server.level.ServerPlayer
import net.minecraft.server.level.ServerLevel
import net.minecraft.network.chat.Component
import net.minecraft.ChatFormatting
import net.minecraft.world.level.Level

object HexburstItem : Item(Properties().stacksTo(16).food(FoodProperties.Builder().alwaysEdible().fast().build())) {
	override fun getUseDuration(stack: ItemStack, entity: net.minecraft.world.entity.LivingEntity) = 10
	override fun finishUsingItem(stack: ItemStack, world: Level, user: LivingEntity): ItemStack {
		if (world.isClientSide)
			return super.finishUsingItem(stack, world, user)
		if (user !is ServerPlayer)
			return super.finishUsingItem(stack, world, user)
		CastingUtils.giveIota(user, if (stack.customTagOrEmpty.contains("iota"))
			IotaNbt.deserialize(stack.customTagOrEmpty.getCompound("iota")!!, world as ServerLevel)
		else
			GarbageIota())
		return super.finishUsingItem(stack, world, user)
	}

	override fun appendHoverText(stack: ItemStack, tooltipCtx: Item.TooltipContext, list: MutableList<Component>, context: TooltipFlag) {
		if (!stack.containsTag("iota"))
			return
		list.add("hexical.hexburst.iota".asTranslatedComponent(
			IotaNbt.display(stack.customTagOrEmpty.getCompound("iota"))
		).withStyle(ChatFormatting.GRAY))
	}
}