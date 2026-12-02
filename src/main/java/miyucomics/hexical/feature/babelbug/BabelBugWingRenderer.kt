package miyucomics.hexical.feature.babelbug

import miyucomics.hexical.neoforge.customTag
import miyucomics.hexical.init.HexicalItems
import miyucomics.hexical.misc.InitHook
import net.minecraft.client.renderer.item.ItemProperties
import net.minecraft.resources.ResourceLocation

object BabelBugWingRenderer : InitHook() {
	override fun init() {
		ItemProperties.register(HexicalItems.BABELBUG_ITEM, ResourceLocation.parse("active")) { stack, _, _, _ ->
			if (stack.customTag?.getBoolean("active") == true)
				1.0f
			else
				0.0f
		}
	}
}