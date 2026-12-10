package miyucomics.hexical.feature.mage_blocks.modifiers

import at.petrak.hexcasting.api.casting.getPositiveIntUnderInclusive
import at.petrak.hexcasting.api.casting.iota.Iota
import com.mojang.datafixers.util.Pair
import miyucomics.hexical.HexicalMain
import miyucomics.hexical.feature.mage_blocks.MageBlockModifier
import miyucomics.hexical.feature.mage_blocks.MageBlockModifierType
import net.minecraft.nbt.IntTag
import net.minecraft.nbt.NumericTag
import net.minecraft.nbt.Tag
import net.minecraft.network.chat.Component
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items

class RedstoneModifier : MageBlockModifier {
	override val type: MageBlockModifierType<*> = TYPE
	var power = 0
	override fun getScryingLens(): Pair<ItemStack, Component> = Pair(ItemStack(Items.REDSTONE), Component.translatable("hexical.mage_block.redstone", power))
	override fun serialize(): Tag = IntTag.valueOf(power)

	companion object {
		val TYPE: MageBlockModifierType<RedstoneModifier> = object : MageBlockModifierType<RedstoneModifier>() {
			override val argc: Int = 1
			override val id = HexicalMain.id("redstone")
			override fun construct(args: List<Iota>) = RedstoneModifier().also { it.power = args.getPositiveIntUnderInclusive(1, 15, 2) }
			override fun deserialize(element: Tag) = RedstoneModifier().also { it.power = (element as? NumericTag)?.asInt ?: 0 }
		}
	}
}
