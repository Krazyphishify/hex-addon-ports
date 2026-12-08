package miyucomics.hexical.feature.lesser_sentinel

import at.petrak.hexcasting.xplat.IXplatAbstractions
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.BufferUploader
import com.mojang.blaze3d.vertex.DefaultVertexFormat
import com.mojang.blaze3d.vertex.Tesselator
import com.mojang.blaze3d.vertex.VertexFormat
import com.mojang.math.Axis
import miyucomics.hexical.misc.ClientStorage
import miyucomics.hexical.misc.InitHook
import miyucomics.hexical.misc.RenderUtils
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.GameRenderer
import net.minecraft.world.phys.Vec2
import net.neoforged.neoforge.client.event.RenderLevelStageEvent
import net.neoforged.neoforge.common.NeoForge
import kotlin.math.cos
import kotlin.math.sin

object LesserSentinelRenderer : InitHook() {
	override fun init() {
		// NeoForge 1.21.1 port: was Fabric's WorldRenderEvents.LAST. Depth testing is off, so the stage only
		// matters for having the camera transform in place.
		NeoForge.EVENT_BUS.addListener { event: RenderLevelStageEvent ->
			if (event.stage != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS)
				return@addListener
			ClientStorage.lesserSentinels.forEach { pos ->
				val matrices = event.poseStack
				val camera = event.camera
				val camPos = camera.position

				matrices.pushPose()
				matrices.translate(pos.x - camPos.x, pos.y - camPos.y, pos.z - camPos.z)

				matrices.mulPose(Axis.YP.rotationDegrees(-camera.yRot))
				matrices.mulPose(Axis.XP.rotationDegrees(camera.xRot))

				RenderSystem.disableDepthTest()
				RenderSystem.enableBlend()
				RenderSystem.defaultBlendFunc()
				RenderSystem.disableCull()
				RenderSystem.setShader(GameRenderer::getPositionColorShader)

				val bufferBuilder = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR)

				val points = mutableListOf<Vec2>()
				for (i in 0..6) {
					val angle = (i % 6) * (Math.PI / 3)
					points.add(Vec2(cos(angle).toFloat(), sin(angle).toFloat()).scale(0.25f))
				}

				val pigment = IXplatAbstractions.INSTANCE.getPigment(Minecraft.getInstance().player!!).colorProvider
				val pose = matrices.last().pose()
				fun makeVertex(offset: Vec2) {
					bufferBuilder.addVertex(pose, offset.x, offset.y, 0f)
						.setColor(pigment.getColor(ClientStorage.ticks.toFloat(), pos.add(offset.x.toDouble() * 2, offset.y.toDouble() * 2, 0.0)))
				}
				RenderUtils.quadifyLines(::makeVertex, 0.05f, points)

				bufferBuilder.build()?.let(BufferUploader::drawWithShader)

				RenderSystem.enableCull()
				RenderSystem.disableBlend()
				RenderSystem.enableDepthTest()

				matrices.popPose()
			}
		}
	}
}
