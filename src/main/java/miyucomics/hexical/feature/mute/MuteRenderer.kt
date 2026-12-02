package miyucomics.hexical.feature.mute

import miyucomics.hexical.HexicalMain
import miyucomics.hexical.init.HexicalAttachments
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.LightTexture
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.entity.EntityRenderDispatcher
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.world.entity.Entity
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.Mth

object MuteRenderer {
	@JvmStatic
	fun render(entity: Entity, matrices: PoseStack, vertices: MultiBufferSource, dispatcher: EntityRenderDispatcher) {
		if (!HexicalAttachments.isMuted(entity))
			return
		val time = entity.level().gameTime + Minecraft.getInstance().timer.getGameTimeDeltaPartialTick(false)

		matrices.pushPose()
		matrices.translate(0f, entity.bbHeight + Mth.sin(time * 0.05f) * 0.05f + 0.5f, 0f)
		matrices.mulPose(dispatcher.cameraOrientation())
		matrices.scale(0.5f, 0.5f, 0.5f)

		val buffer = vertices.getBuffer(RenderType.entityCutout(ICON))
		val entry = matrices.last()
		val pos = entry.pose()

		buffer.addVertex(pos, -0.5f, -0.5f, 0f).setColor(255, 255, 255, 255).setUv(1f, 1f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(entry, 0f, 1f, 0f)
		buffer.addVertex(pos, -0.5f, 0.5f, 0f).setColor(255, 255, 255, 255).setUv(1f, 0f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(entry, 0f, 1f, 0f)
		buffer.addVertex(pos, 0.5f, 0.5f, 0f).setColor(255, 255, 255, 255).setUv(0f, 0f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(entry, 0f, 1f, 0f)
		buffer.addVertex(pos, 0.5f, -0.5f, 0f).setColor(255, 255, 255, 255).setUv(0f, 1f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(entry, 0f, 1f, 0f)

		matrices.popPose()
	}

	private val ICON: ResourceLocation = HexicalMain.id("textures/misc/muted.png")
}