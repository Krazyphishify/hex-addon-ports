package miyucomics.hexical.feature.specklike

import miyucomics.hexical.feature.specklike.speck.SpeckEntity
import net.minecraft.client.gui.Font
import net.minecraft.client.renderer.culling.Frustum
import net.minecraft.client.renderer.LightTexture
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.entity.EntityRenderer
import net.minecraft.client.renderer.entity.EntityRendererProvider
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.resources.ResourceLocation
import com.mojang.math.Axis

class SpeckRenderer(ctx: EntityRendererProvider.Context) : EntityRenderer<SpeckEntity>(ctx) {
	override fun getTextureLocation(entity: SpeckEntity): ResourceLocation? = null
	override fun shouldRender(entity: SpeckEntity, frustum: Frustum, x: Double, y: Double, z: Double) = true
	override fun render(entity: SpeckEntity, yaw: Float, tickDelta: Float, matrices: PoseStack, vertexConsumers: MultiBufferSource, light: Int) {
		matrices.pushPose()

		matrices.translate(0.0, 0.375, 0.0)
		matrices.mulPose(Axis.YP.rotationDegrees(-entity.yRot))
		matrices.mulPose(Axis.XP.rotationDegrees(entity.xRot))
		matrices.mulPose(Axis.ZP.rotationDegrees(entity.clientRoll))
		matrices.scale(entity.clientSize * 0.02f, -entity.clientSize * 0.02f, entity.clientSize * 0.02f)

		val text = entity.entityData.get(SpeckEntity.textDataTracker)
		font.drawInBatch(text, -font.width(text) / 2f, 0f, 0xff_ffffff.toInt(), true, matrices.last().pose(), vertexConsumers, Font.DisplayMode.NORMAL, 0, LightTexture.FULL_BRIGHT)

		matrices.popPose()
	}
}