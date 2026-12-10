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

class VolatileModifier : MageBlockModifier {
	override val type: MageBlockModifierType<*> = TYPE
	override fun getScryingLens(): Pair<ItemStack, Component> = Pair(ItemStack(Items.TNT), Component.translatable("hexical.mage_block.volatile"))
	override fun serialize(): Tag = ByteTag.valueOf(false)

	companion object {
		val TYPE: MageBlockModifierType<VolatileModifier> = object : MageBlockModifierType<VolatileModifier>() {
			override val argc: Int = 0
			override val id = HexicalMain.id("volatile")
			override fun construct(args: List<Iota>) = VolatileModifier()
			override fun deserialize(element: Tag) = VolatileModifier()
		}
	}
}
