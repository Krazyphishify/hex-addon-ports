package miyucomics.hexical.feature.patchouli

import miyucomics.hexical.HexicalMain
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.renderer.ItemBlockRenderTypes
import com.mojang.math.Axis

object PageUtils {
	fun renderBlock(graphics: GuiGraphics, state: BlockState, entity: BlockEntity?, centerX: Int, centerY: Int, scale: Float, tickDelta: Float) {
		val matrices = graphics.pose()
		matrices.pushPose()
		matrices.translate(centerX.toFloat(), centerY.toFloat(), 100f)
		matrices.scale(scale, -scale, scale)
		matrices.mulPose(Axis.XP.rotationDegrees(30f))
		matrices.mulPose(Axis.YP.rotationDegrees(45f))
		matrices.translate(-0.5, -0.5, -0.5)

		val client = Minecraft.getInstance()
		val manager = client.blockRenderer
		val dispatcher = client.blockEntityRenderDispatcher
		val consumers = client.renderBuffers().bufferSource()
		manager.renderBatched(state, client.player!!.blockPosition().offset(0, 1000, 0), client.level!!, matrices, consumers.getBuffer(ItemBlockRenderTypes.getChunkRenderType(state)), false, HexicalMain.RANDOM)
		if (entity != null)
			dispatcher.render(entity, tickDelta, matrices, consumers)

		consumers.endBatch()
		matrices.popPose()
	}
}