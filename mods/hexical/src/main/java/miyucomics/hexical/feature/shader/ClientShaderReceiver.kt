package miyucomics.hexical.feature.shader

import miyucomics.hexical.misc.InitHook
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent
import net.neoforged.neoforge.common.NeoForge
import miyucomics.hexical.neoforge.fabric.ClientPlayNetworking
import net.minecraft.resources.ResourceLocation

object ClientShaderReceiver : InitHook() {
    override fun init() {
        NeoForge.EVENT_BUS.addListener { _: ClientPlayerNetworkEvent.LoggingOut -> ShaderRenderer.setEffect(null) }

        ClientPlayNetworking.registerGlobalReceiver(ServerShaderManager.SHADER_CHANNEL) { client, _, packet, _ ->
            val shader = packet.readUtf()
            if (shader == "null")
                client.execute { ShaderRenderer.setEffect(null) }
            else
                client.execute { ShaderRenderer.setEffect(ResourceLocation.parse(shader)) }
        }
    }
}