package miyucomics.hexical.feature.dyeing

import net.minecraft.client.gui.GuiGraphics
import net.minecraft.world.item.ItemStack
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.ResourceLocation

class DyeingItemPage : AbstractDyeingPage<ItemStack>() {
	override fun parseProvided(name: String): ItemStack = BuiltInRegistries.ITEM.get(ResourceLocation.parse(name)).defaultInstance
	override fun renderCustom(graphics: GuiGraphics, thing: ItemStack, x: Int, y: Int, mouseX: Int, mouseY: Int, tickDelta: Float) {
		graphics.renderItem(thing, x - 8, y - 8)
	}
}