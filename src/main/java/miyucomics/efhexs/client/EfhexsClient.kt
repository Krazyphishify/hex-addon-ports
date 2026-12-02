package miyucomics.efhexs.client

import miyucomics.efhexs.EfhexsMain
import miyucomics.efhexs.c2s.SoundC2S
import net.minecraft.client.Minecraft
import net.minecraft.network.chat.Component
import net.minecraft.world.phys.Vec3
import net.neoforged.api.distmarker.Dist
import net.neoforged.fml.ModContainer
import net.neoforged.fml.common.Mod
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent
import net.neoforged.neoforge.client.event.ClientTickEvent
import net.neoforged.neoforge.common.NeoForge

@Mod(value = EfhexsMain.MOD_ID, dist = [Dist.CLIENT])
class EfhexsClient(container: ModContainer) {
	init {
		container.eventBus!!.addListener { event: FMLClientSetupEvent ->
			event.enqueueWork {
				Minecraft.getInstance().soundManager.addListener { sound, soundEvents, _ ->
					val name = (soundEvents.subtitle ?: Component.literal(sound.location.toString())).copy()
					val category = Component.translatable("soundCategory.${sound.source.getName()}")
					// The original sent the volume as the pitch too; this sends the real pitch
					ClientState.pushSound(SoundC2S(sound.location, sound.source, Vec3(sound.x, sound.y, sound.z), sound.volume.toDouble(), sound.pitch.toDouble(),
						Component.translatable("subtitle.efhex.sound_iota", name, sound.volume, sound.pitch, category)))
				}
			}
		}

		// Fabric's END_WORLD_TICK: once per client tick while in a world
		NeoForge.EVENT_BUS.addListener { _: ClientTickEvent.Post ->
			val mc = Minecraft.getInstance()
			if (mc.level != null && mc.connection != null)
				ClientState.tick()
		}
	}
}
