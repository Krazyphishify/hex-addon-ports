package miyucomics.scryglass.client

import miyucomics.scryglass.ScryglassMain
import miyucomics.scryglass.network.DimensionsPayload
import net.minecraft.client.Minecraft
import net.minecraft.util.Mth
import net.minecraft.world.phys.Vec3
import net.neoforged.api.distmarker.Dist
import net.neoforged.fml.ModContainer
import net.neoforged.fml.common.Mod
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent
import net.neoforged.neoforge.client.event.ClientTickEvent
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent
import net.neoforged.neoforge.common.NeoForge
import net.neoforged.neoforge.network.PacketDistributor

@Mod(value = ScryglassMain.MOD_ID, dist = [Dist.CLIENT])
class ScryglassClient(container: ModContainer) {
	private var previousWidth = 0
	private var previousHeight = 0
	private var previousFov = 0

	init {
		// Fabric HudRenderCallback -> a GUI layer drawn above everything else
		container.eventBus!!.addListener { event: RegisterGuiLayersEvent ->
			event.registerAboveAll(ScryglassMain.id("visions")) { graphics, deltaTracker ->
				ClientManager.render(graphics, deltaTracker.getGameTimeDeltaPartialTick(false))
			}
		}

		NeoForge.EVENT_BUS.addListener { _: ClientPlayerNetworkEvent.LoggingIn -> sendDimensions(Minecraft.getInstance()) }

		NeoForge.EVENT_BUS.addListener { _: ClientTickEvent.Post ->
			val client = Minecraft.getInstance()
			if (client.level == null || client.connection == null)
				return@addListener
			val width = client.window.guiScaledWidth
			val height = client.window.guiScaledHeight
			val fov = client.options.fov().get()
			if (width == previousWidth && height == previousHeight && fov == previousFov)
				return@addListener
			sendDimensions(client)
			previousWidth = width
			previousHeight = height
			previousFov = fov
		}
	}

	private fun sendDimensions(client: Minecraft) {
		PacketDistributor.sendToServer(DimensionsPayload(Vec3(
			client.window.guiScaledWidth.toDouble(),
			client.window.guiScaledHeight.toDouble(),
			Mth.DEG_TO_RAD * client.options.fov().get().toDouble()
		)))
	}
}
