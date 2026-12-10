package miyucomics.hexical.feature.media_log

import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResultHolder
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.UseAnim
import net.minecraft.world.level.Level

/*
 * NeoForge 1.21.1 port: the client fade-in no longer starts from use() (upstream's client half was lost when it split
 * its sources in cb1b75579, so the overlay never appeared); MediaLogRenderer now starts it whenever the player is
 * using a Media Log.
 */
object MediaLogItem : Item(Properties().stacksTo(1)) {
	override fun use(world: Level, player: Player, hand: InteractionHand): InteractionResultHolder<ItemStack> {
		val stack = player.getItemInHand(hand)
		if (!world.isClientSide)
			(player as ServerPlayer).syncMediaLog()
		player.startUsingItem(hand)
		return InteractionResultHolder.success(stack)
	}

	override fun getUseDuration(stack: ItemStack, entity: LivingEntity) = 72000
	override fun getUseAnimation(stack: ItemStack) = UseAnim.BOW
	override fun getDescriptionId() = "item.hexical.media_log." + ((System.currentTimeMillis() / 2000) % 2).toString()
}
