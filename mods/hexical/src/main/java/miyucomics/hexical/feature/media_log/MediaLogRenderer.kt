package miyucomics.hexical.feature.media_log

import at.petrak.hexcasting.client.render.PatternColors
import at.petrak.hexcasting.client.render.PatternRenderer
import at.petrak.hexcasting.client.render.WorldlyPatternRenderHelpers
import at.petrak.hexcasting.client.render.drawSpot
import com.mojang.blaze3d.vertex.PoseStack
import miyucomics.hexical.misc.ClientStorage
import miyucomics.hexical.misc.InitHook
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.util.FastColor
import net.minecraft.util.Mth
import net.minecraft.world.phys.Vec2
import net.neoforged.neoforge.client.event.ClientTickEvent
import net.neoforged.neoforge.client.event.RenderGuiEvent
import net.neoforged.neoforge.common.NeoForge
import kotlin.math.max
import kotlin.math.min

/*
 * NeoForge 1.21.1 port: Fabric's END_CLIENT_TICK / HudRenderCallback became ClientTickEvent.Post / RenderGuiEvent.Post.
 * Patterns are drawn with Hex 0.12's PatternRenderer (same readable-scroll settings, white) instead of the 1.20
 * makeZappy/drawLineSeq calls.
 */
object MediaLogRenderer : InitHook() {
	const val FADE_IN_DURATION: Int = 40
	var fadingInLog = false
	var fadingInLogStart = 0
	var fadingInLogTweener = 0

	override fun init() {
		NeoForge.EVENT_BUS.addListener { _: ClientTickEvent.Post ->
			val player = Minecraft.getInstance().player
			val using = player != null && player.isUsingItem && player.useItem.item is MediaLogItem
			if (using && !fadingInLog)
				fadingInLogStart = ClientStorage.ticks
			fadingInLog = using
			fadingInLogTweener = if (fadingInLog) min(ClientStorage.ticks - fadingInLogStart, FADE_IN_DURATION) else max(fadingInLogTweener - 5, 0)
		}

		NeoForge.EVENT_BUS.addListener { event: RenderGuiEvent.Post ->
			if (fadingInLogTweener == 0) return@addListener
			val context = event.guiGraphics
			val progress = min((fadingInLogTweener + event.partialTick.getGameTimeDeltaPartialTick(false)) / FADE_IN_DURATION.toFloat(), 1f)

			val backgroundColor = FastColor.ARGB32.color((progress * 100).toInt(), 0, 0, 0)
			context.fillGradient(0, 0, context.guiWidth(), context.guiHeight(), backgroundColor, backgroundColor)

			context.pose().pushPose()
			context.pose().translate(context.guiWidth() / 2f, context.guiHeight() / 2f, 0f)

			for (phase in phases) {
				val localProgress = (progress - phase.start) / phase.duration
				if (localProgress > 0f)
					phase.render(context, Mth.clamp(localProgress, 0f, 1f))
			}

			context.pose().popPose()
		}
	}

	private fun white(alpha: Float) = FastColor.ARGB32.color((alpha * 255).toInt().coerceIn(0, 255), 255, 255, 255)

	fun drawMishapText(context: GuiGraphics, alpha: Float) {
		context.drawCenteredString(Minecraft.getInstance().font, ClientStorage.mediaLog.mishap, 0, -context.guiHeight() / 2 + 10, white(alpha))
	}

	fun drawMediaLogPattern(matrices: PoseStack, index: Int, alpha: Float) {
		matrices.pushPose()
		val x = index % 8
		val y = index / 8
		matrices.translate(x * 50f, y * 50f, 0f)

		val patterns = ClientStorage.mediaLog.patterns.buffer
		if (patterns.size > index) {
			matrices.translate(-12.5f, -12.5f, 0f)
			matrices.scale(25f, 25f, 25f)
			PatternRenderer.renderPattern(patterns[index], matrices, WorldlyPatternRenderHelpers.READABLE_SCROLL_SETTINGS, PatternColors.singleStroke(white(alpha)), 0.0, 512)
		} else {
			// Port fix: upstream drew this placeholder dot with radius 0.2 in unscaled GUI pixels, so it was invisible.
			drawSpot(matrices.last().pose(), Vec2.ZERO, 2f, 1f, 1f, 1f, alpha)
		}

		matrices.popPose()
	}

	fun drawStackItem(context: GuiGraphics, index: Int, alpha: Float) {
		val iotas = ClientStorage.mediaLog.stack.buffer
		if (index >= iotas.size || alpha == 0f)
			return
		context.drawCenteredString(Minecraft.getInstance().font, iotas[index], 17, 16 * (4 - index), white(alpha))
	}

	private val phases = listOf(
		Phase(0.0f, 0.2f) { ctx, t -> drawMishapText(ctx, t) },
		Phase(0.2f, 0.5f) { ctx, t ->
			val visible = (t * 32).toInt()
			val alpha = (t * 32) % 1
			for (i in 0 until visible)
				drawMediaLogPattern(ctx.pose(), i, 1f)
			if (visible < 31)
				drawMediaLogPattern(ctx.pose(), visible, alpha)
		},
		Phase(0.7f, 0.3f) { ctx, t ->
			val visible = (t * 8).toInt()
			val alpha = (t * 8) % 1
			for (i in 0 until visible)
				drawStackItem(ctx, i, 1f)
			if (visible < 7)
				drawStackItem(ctx, visible, alpha)
		}
	)

	private data class Phase(val start: Float, val duration: Float, val render: (GuiGraphics, Float) -> Unit)
}
