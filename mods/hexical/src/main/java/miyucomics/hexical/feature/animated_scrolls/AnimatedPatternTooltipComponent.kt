package miyucomics.hexical.feature.animated_scrolls

import at.petrak.hexcasting.client.gui.PatternTooltipComponent
import at.petrak.hexcasting.client.render.PatternColors
import at.petrak.hexcasting.client.render.PatternRenderer
import at.petrak.hexcasting.client.render.WorldlyPatternRenderHelpers
import com.mojang.blaze3d.systems.RenderSystem
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent

/*
 * NeoForge 1.21.1 port: same layout as Hex 0.12's PatternTooltipComponent, but in the scroll's ink color and with
 * the wobbly settings so the preview moves like the placed scroll.
 */
class AnimatedPatternTooltipComponent(private val tooltip: AnimatedPatternTooltip) : ClientTooltipComponent {
	private val colors = PatternColors(tooltip.color, (tooltip.color and 0x00ffffff) or (64 shl 24))
	private val background = if (tooltip.state == 1) PatternTooltipComponent.ANCIENT_BG else PatternTooltipComponent.PRISTINE_BG

	override fun renderImage(font: Font, mouseX: Int, mouseY: Int, graphics: GuiGraphics) {
		val ps = graphics.pose()
		ps.pushPose()
		ps.translate(mouseX.toFloat(), mouseY.toFloat(), 500f)
		RenderSystem.enableBlend()
		graphics.blit(background, 0, 0, RENDER_SIZE, RENDER_SIZE, 0f, 0f, TEXTURE_SIZE, TEXTURE_SIZE, TEXTURE_SIZE, TEXTURE_SIZE)
		ps.translate(0f, 0f, 100f)
		ps.scale(RENDER_SIZE.toFloat(), RENDER_SIZE.toFloat(), 1f)
		PatternRenderer.renderPattern(tooltip.pattern, ps, WorldlyPatternRenderHelpers.WORLDLY_SETTINGS_WOBBLY, colors, 0.0, 512)
		ps.popPose()
	}

	override fun getWidth(font: Font) = RENDER_SIZE
	override fun getHeight() = RENDER_SIZE

	companion object {
		private const val RENDER_SIZE = 128
		private const val TEXTURE_SIZE = 48
	}
}
