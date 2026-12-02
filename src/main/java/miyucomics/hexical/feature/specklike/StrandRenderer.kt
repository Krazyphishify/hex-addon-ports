package miyucomics.hexical.feature.specklike

import net.minecraft.client.renderer.LightTexture
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.culling.Frustum
import net.minecraft.client.renderer.texture.OverlayTexture
import at.petrak.hexcasting.api.HexAPI.modLoc
import miyucomics.hexical.feature.specklike.strand.StrandEntity
import miyucomics.hexical.misc.RenderUtils
import net.minecraft.client.renderer.entity.EntityRenderer
import net.minecraft.client.renderer.entity.EntityRendererProvider
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.resources.ResourceLocation
import com.mojang.math.Axis
import net.minecraft.world.phys.Vec2
import net.minecraft.world.phys.Vec3

class StrandRenderer(ctx: EntityRendererProvider.Context) : EntityRenderer<StrandEntity>(ctx) {
	override fun getTextureLocation(entity: StrandEntity): ResourceLocation? = null
	override fun shouldRender(entity: StrandEntity, frustum: Frustum?, x: Double, y: Double, z: Double) = true
	override fun render(entity: StrandEntity, yaw: Float, tickDelta: Float, matrices: PoseStack, vertexConsumers: MultiBufferSource, light: Int) {
		val vertices = entity.clientVertices
		if (vertices.size < 2)
			return

		matrices.pushPose()
		matrices.translate(0.0, 0.25, 0.0)
		matrices.mulPose(Axis.YP.rotationDegrees(-entity.yRot))
		matrices.mulPose(Axis.XP.rotationDegrees(entity.xRot))
		matrices.mulPose(Axis.ZP.rotationDegrees(entity.clientRoll))
		matrices.scale(entity.clientSize, entity.clientSize, entity.clientSize)

		val top = matrices.last()
		val buffer = vertexConsumers.getBuffer(renderLayer)
		fun makeVertex(pos: Vec2) {
			buffer.addVertex(top.pose(), pos.x, pos.y, 0f)
			.setColor(entity.clientPigment.colorProvider.getColor(0f, Vec3(pos.x.toDouble(), pos.y.toDouble(), 0.0).scale(2.0).add(entity.position())))
			.setUv(0f, 0f)
			.setOverlay(OverlayTexture.NO_OVERLAY)
			.setLight(LightTexture.FULL_BRIGHT)
			.setNormal(top, 0f, 1f, 0f)
		}

		RenderUtils.quadifyLines(::makeVertex, entity.clientThickness * 0.05f / entity.clientSize, entity.clientVertices)
		matrices.popPose()
	}

	companion object {
		private val renderLayer = RenderType.entityCutoutNoCull(modLoc("textures/entity/white.png"))
	}
}