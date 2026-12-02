package miyucomics.hexical.feature.toasting

import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.toasts.Toast
import net.minecraft.client.gui.components.toasts.ToastComponent
import net.minecraft.world.item.ItemStack
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation

class HexToast(val title: Component, val description: Component, val stack: ItemStack) : Toast {
	private var newlyCreated = true
	private var startTime: Long = 0

	override fun render(graphics: GuiGraphics, manager: ToastComponent, time: Long): Toast.Visibility {
		if (this.newlyCreated) {
			this.newlyCreated = false
			this.startTime = time
		}

		// NeoForge 1.21.1 port: toasts.png was split into sprites; upstream drew the region that is now toast/recipe
		graphics.blitSprite(BACKGROUND, 0, 0, width(), height())
		graphics.drawString(manager.getMinecraft().font, title, 30, 7, -11534256, false)
		graphics.drawString(manager.getMinecraft().font, description, 30, 18, -16777216, false)
		graphics.renderFakeItem(stack, 8, 8)
		return if ((time - this.startTime).toDouble() >= 5000.0 * manager.notificationDisplayTimeMultiplier) Toast.Visibility.HIDE else Toast.Visibility.SHOW
	}

	companion object {
		private val BACKGROUND: ResourceLocation = ResourceLocation.withDefaultNamespace("toast/recipe")
	}
}
