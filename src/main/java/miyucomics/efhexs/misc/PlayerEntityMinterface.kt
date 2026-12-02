package miyucomics.efhexs.misc

import net.minecraft.resources.ResourceLocation
import miyucomics.efhexs.c2s.SoundC2S

interface PlayerEntityMinterface {
	fun getParticles(): ArrayList<ResourceLocation>
	fun getSounds(): ArrayList<SoundC2S>
}