package miyucomics.hexical.feature.spike

import com.mojang.blaze3d.vertex.VertexConsumer
import net.minecraft.client.renderer.LightTexture
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.client.renderer.entity.EntityRenderer
import net.minecraft.client.renderer.entity.EntityRendererProvider
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.resources.ResourceLocation
import org.joml.Matrix3f
import org.joml.Matrix4f
import kotlin.math.floor
import kotlin.math.max

class SpikeRenderer(ctx: EntityRendererProvider.Context) : EntityRenderer<SpikeEntity>(ctx) {
	private val textures = listOf(
		ResourceLocation.parse("textures/block/small_amethyst_bud.png"),
		ResourceLocation.parse("textures/block/medium_amethyst_bud.png"),
		ResourceLocation.parse("textures/block/large_amethyst_bud.png"),
		ResourceLocation.parse("textures/block/amethyst_cluster.png")
	)

	override fun getTextureLocation(spike: SpikeEntity?): ResourceLocation {
		return textures[max(floor(spike!!.getAnimationProgress() * (textures.size - 1)).toInt(), 0)]
	}

	override fun render(spike: SpikeEntity?, yaw: Float, deltaTick: Float, matrices: PoseStack, vertexConsumers: MultiBufferSource, light: Int) {
		matrices.pushPose()
		val buffer = vertexConsumers.getBuffer(RenderType.entityCutoutNoCull(getTextureLocation(spike)))

		val direction = spike!!.getSpikeDirection()
		matrices.mulPose(direction.rotation)
		// I don't know why this works, but it works and I am never touching it again.
		val y = direction.stepY.toDouble()
		matrices.translate(-0.5, -0.5 + y / 2, -1.0 + y * y / 2)

		val entry = matrices.last()

		vertex(entry, buffer, 1f, 1f, 0f, 0f, 0f)
		vertex(entry, buffer, 1f, 0f, 0f, 0f, 1f)
		vertex(entry, buffer, 0f, 0f, 1f, 1f, 1f)
		vertex(entry, buffer, 0f, 1f, 1f, 1f, 0f)
		vertex(entry, buffer, 0f, 1f, 0f, 0f, 0f)
		vertex(entry, buffer, 0f, 0f, 0f, 0f, 1f)
		vertex(entry, buffer, 1f, 0f, 1f, 1f, 1f)
		vertex(entry, buffer, 1f, 1f, 1f, 1f, 0f)

		matrices.popPose()
	}

	private fun vertex(entry: PoseStack.Pose, verts: VertexConsumer, x: Float, y: Float, z: Float, u: Float, v: Float) = verts.addVertex(entry, x, y, z)
		.setColor(255, 255, 255, 255)
		.setUv(u, v)
		.setOverlay(OverlayTexture.NO_OVERLAY)
		.setLight(LightTexture.FULL_BRIGHT)
		.setNormal(entry, 0f, 1f, 0f)
}