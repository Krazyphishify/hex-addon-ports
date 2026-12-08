package miyucomics.hexical.feature.shader

import miyucomics.hexical.HexicalMain
import miyucomics.hexical.misc.InitHook
import net.neoforged.neoforge.common.NeoForge
import net.neoforged.neoforge.event.entity.player.PlayerEvent
import miyucomics.hexical.neoforge.fabric.PacketByteBufs
import miyucomics.hexical.neoforge.fabric.ServerPlayNetworking
import net.minecraft.server.level.ServerPlayer
import net.minecraft.resources.ResourceLocation

object ServerShaderManager : InitHook() {
    val SHADER_CHANNEL: ResourceLocation = HexicalMain.id("shader")

    fun setShader(player: ServerPlayer, shader: ResourceLocation?) {
        ServerPlayNetworking.send(player, SHADER_CHANNEL, PacketByteBufs.create().also { it.writeUtf(shader.toString()) })
    }

    override fun init() {
        // NeoForge 1.21.1 port: Fabric's AFTER_RESPAWN "alive" flag (true when leaving the End) is isEndConquered
        NeoForge.EVENT_BUS.addListener { event: PlayerEvent.PlayerRespawnEvent ->
            val player = event.entity as? ServerPlayer ?: return@addListener
            if (!event.isEndConquered)
                setShader(player, null)
        }
    }
}