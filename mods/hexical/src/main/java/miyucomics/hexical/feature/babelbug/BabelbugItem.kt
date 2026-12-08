package miyucomics.hexical.feature.babelbug

import miyucomics.hexical.neoforge.customTagOrEmpty
import miyucomics.hexical.neoforge.editTag
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.iota.ListIota
import at.petrak.hexcasting.api.item.IotaHolderItem
import at.petrak.hexcasting.api.utils.putList
import miyucomics.hexical.init.HexicalSounds
import miyucomics.hexical.misc.HexSerialization
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.sounds.SoundSource
import net.minecraft.world.InteractionHand
import net.minecraft.world.item.Rarity
import net.minecraft.world.InteractionResultHolder
import net.minecraft.world.level.Level

object BabelbugItem : Item(Properties().stacksTo(1).rarity(Rarity.UNCOMMON)), IotaHolderItem {
	override fun use(world: Level, user: Player, hand: InteractionHand): InteractionResultHolder<ItemStack> {
		val stack = user.getItemInHand(hand)
		stack.editTag { nbt -> nbt.putBoolean("active", !nbt.getBoolean("active")) }
		if (world.isClientSide)
			world.playLocalSound(user.x, user.y, user.z, HexicalSounds.BABELBUG_CHIRPS, SoundSource.MASTER, 1f, 1f, true)
		return InteractionResultHolder.success(stack)
	}

	override fun writeable(stack: ItemStack) = true
	override fun readIota(stack: ItemStack): Iota? = null
	override fun canWrite(stack: ItemStack, iota: Iota?) = iota == null || iota is ListIota
	override fun writeDatum(stack: ItemStack, iota: Iota?) {
		if (iota == null)
			stack.editTag { it.remove("program") }
		else
			stack.editTag { it.putList("program", HexSerialization.serializeHex((iota as ListIota).list.toList())) }
	}
}