package miyucomics.scryglass.client

import miyucomics.scryglass.network.FullSyncPayload
import miyucomics.scryglass.network.UpdatePayload
import miyucomics.scryglass.visions.AbstractVision
import net.minecraft.client.gui.GuiGraphics

object ClientManager {
	var frame: MutableMap<Int, AbstractVision> = mutableMapOf()

	fun onFullSync(payload: FullSyncPayload) {
		frame = payload.frame.toMutableMap()
	}

	fun onUpdate(payload: UpdatePayload) {
		payload.removed.forEach(frame::remove)
		payload.added.forEach { (index, vision) -> frame[index] = vision }
	}

	fun render(drawContext: GuiGraphics, tickDelta: Float) {
		frame.forEach { (_, vision) -> vision.render(drawContext, tickDelta) }
	}
}
