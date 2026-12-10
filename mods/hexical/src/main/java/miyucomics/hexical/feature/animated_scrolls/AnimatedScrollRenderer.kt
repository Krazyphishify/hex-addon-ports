package miyucomics.hexical.feature.animated_scrolls

import at.petrak.hexcasting.api.HexAPI.modLoc
import at.petrak.hexcasting.client.render.PatternColors
import at.petrak.hexcasting.client.render.WorldlyPatternRenderHelpers
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexConsumer
import com.mojang.math.Axis
import net.minecraft.client.renderer.LevelRenderer
import net.minecraft.client.renderer.LightTexture
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.entity.EntityRenderer
import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.FastColor
import org.joml.Matrix4f

/*
 * NeoForge 1.21.1 port: the frame is Hex 0.12's WallScrollRenderer; the pattern goes through Hex's worldly pattern
 * renderer with wobbly (animated) settings, in place of upstream's 1.20 makeZappy/quadifyLines calls.
 */
class AnimatedScrollRenderer(ctx: EntityRendererProvider.Context) : EntityRenderer<AnimatedScrollEntity>(ctx) {
	override fun render(scroll: AnimatedScrollEntity, yaw: Float, partialTicks: Float, ps: PoseStack, bufSource: MultiBufferSource, packedLight: Int) {
		val size = scroll.size
		val vanished = scroll.state == 2
		val worldLight = LevelRenderer.getLightColor(scroll.level(), scroll.pos)

		ps.pushPose()
		ps.mulPose(Axis.YP.rotationDegrees(180f - yaw))
		ps.mulPose(Axis.ZP.rotationDegrees(180f))

		ps.pushPose()
		ps.translate(-size / 2f, -size / 2f, 1f / 32f)
		if (!vanished)
			drawFrame(ps, bufSource, getTextureLocation(scroll), size.toFloat(), worldLight)

		val pattern = scroll.pattern
		if (pattern != null) {
			val color = scroll.color
			val outer = FastColor.ARGB32.lerp(0.75f, color, 0xff_ffffff.toInt())
			val light = if (scroll.glowing) LightTexture.FULL_BRIGHT else worldLight
			// A vanished scroll has no paper, so the ink sits just off the wall instead of on the paper's face.
			val z = if (vanished) -0.01f else null
			WorldlyPatternRenderHelpers.renderPattern(pattern, WorldlyPatternRenderHelpers.WORLDLY_SETTINGS_WOBBLY, PatternColors(color, outer), scroll.id.toDouble(), ps, bufSource, null, z, light, size)
		}
		ps.popPose()

		ps.popPose()
		super.render(scroll, yaw, partialTicks, ps, bufSource, packedLight)
	}

	override fun getTextureLocation(scroll: AnimatedScrollEntity): ResourceLocation {
		val ancient = scroll.state == 1
		return when (scroll.size) {
			2 -> if (ancient) ANCIENT_MEDIUM else PRISTINE_MEDIUM
			3 -> if (ancient) ANCIENT_LARGE else PRISTINE_LARGE
			else -> if (ancient) ANCIENT_SMALL else PRISTINE_SMALL
		}
	}

	companion object {
		private val PRISTINE_SMALL = modLoc("textures/block/scroll_paper.png")
		private val PRISTINE_MEDIUM = modLoc("textures/entity/scroll_medium.png")
		private val PRISTINE_LARGE = modLoc("textures/entity/scroll_large.png")
		private val ANCIENT_SMALL = modLoc("textures/block/ancient_scroll_paper.png")
		private val ANCIENT_MEDIUM = modLoc("textures/entity/scroll_ancient_medium.png")
		private val ANCIENT_LARGE = modLoc("textures/entity/scroll_ancient_large.png")

		private fun vertex(mat: Matrix4f, last: PoseStack.Pose, light: Int, verts: VertexConsumer, x: Float, y: Float, z: Float, u: Float, v: Float, nx: Float, ny: Float, nz: Float) {
			verts.addVertex(mat, x, y, z).setColor(-1).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(last, nx, ny, nz)
		}

		private fun drawFrame(ps: PoseStack, bufSource: MultiBufferSource, texture: ResourceLocation, size: Float, light: Int) {
			val dz = -1f / 16f
			val margin = 1f / 48f
			val last = ps.last()
			val mat = last.pose()
			val verts = bufSource.getBuffer(RenderType.entityCutout(texture))
			// Front
			vertex(mat, last, light, verts, 0f, 0f, dz, 0f, 0f, 0f, 0f, -1f)
			vertex(mat, last, light, verts, 0f, size, dz, 0f, 1f, 0f, 0f, -1f)
			vertex(mat, last, light, verts, size, size, dz, 1f, 1f, 0f, 0f, -1f)
			vertex(mat, last, light, verts, size, 0f, dz, 1f, 0f, 0f, 0f, -1f)
			// Back
			vertex(mat, last, light, verts, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 1f)
			vertex(mat, last, light, verts, size, 0f, 0f, 1f, 0f, 0f, 0f, 1f)
			vertex(mat, last, light, verts, size, size, 0f, 1f, 1f, 0f, 0f, 1f)
			vertex(mat, last, light, verts, 0f, size, 0f, 0f, 1f, 0f, 0f, 1f)
			// Top
			vertex(mat, last, light, verts, 0f, 0f, 0f, 0f, 0f, 0f, -1f, 0f)
			vertex(mat, last, light, verts, 0f, 0f, dz, 0f, margin, 0f, -1f, 0f)
			vertex(mat, last, light, verts, size, 0f, dz, 1f, margin, 0f, -1f, 0f)
			vertex(mat, last, light, verts, size, 0f, 0f, 1f, 0f, 0f, -1f, 0f)
			// Left
			vertex(mat, last, light, verts, 0f, 0f, 0f, 0f, 0f, -1f, 0f, 0f)
			vertex(mat, last, light, verts, 0f, size, 0f, 0f, 1f, -1f, 0f, 0f)
			vertex(mat, last, light, verts, 0f, size, dz, margin, 1f, -1f, 0f, 0f)
			vertex(mat, last, light, verts, 0f, 0f, dz, margin, 0f, -1f, 0f, 0f)
			// Right
			vertex(mat, last, light, verts, size, 0f, dz, 1f - margin, 0f, 1f, 0f, 0f)
			vertex(mat, last, light, verts, size, size, dz, 1f - margin, 1f, 1f, 0f, 0f)
			vertex(mat, last, light, verts, size, size, 0f, 1f, 1f, 1f, 0f, 0f)
			vertex(mat, last, light, verts, size, 0f, 0f, 1f, 0f, 1f, 0f, 0f)
			// Bottom
			vertex(mat, last, light, verts, 0f, size, dz, 0f, 1f - margin, 0f, 1f, 0f)
			vertex(mat, last, light, verts, 0f, size, 0f, 0f, 1f, 0f, 1f, 0f)
			vertex(mat, last, light, verts, size, size, 0f, 1f, 1f, 0f, 1f, 0f)
			vertex(mat, last, light, verts, size, size, dz, 1f, 1f - margin, 0f, 1f, 0f)
		}
	}
}
