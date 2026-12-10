package miyucomics.hexical.feature.mage_blocks.modifiers

import at.petrak.hexcasting.api.casting.iota.Iota
import com.mojang.datafixers.util.Pair
import miyucomics.hexical.HexicalMain
import miyucomics.hexical.feature.mage_blocks.MageBlockModifier
import miyucomics.hexical.feature.mage_blocks.MageBlockModifierType
import net.minecraft.nbt.ByteTag
import net.minecraft.nbt.Tag
import net.minecraft.network.chat.Component
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items

class BouncyModifier : MageBlockModifier {
	override val type: MageBlockModifierType<*> = TYPE
	override fun getScryingLens(): Pair<ItemStack, Component> = Pair(ItemStack(Items.SLIME_BALL), Component.translatable("hexical.mage_block.bouncy"))
	override fun serialize(): Tag = ByteTag.valueOf(false)

	companion object {
		val TYPE: MageBlockModifierType<BouncyModifier> = object : MageBlockModifierType<BouncyModifier>() {
			override val argc: Int = 0
			override val id = HexicalMain.id("bouncy")
			override fun construct(args: List<Iota>) = BouncyModifier()
			override fun deserialize(element: Tag) = BouncyModifier()
		}
	}
}
