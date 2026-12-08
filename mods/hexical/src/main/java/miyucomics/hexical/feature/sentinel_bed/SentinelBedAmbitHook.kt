package miyucomics.hexical.feature.sentinel_bed

import at.petrak.hexcasting.api.casting.eval.vm.CastingImage
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import miyucomics.hexical.misc.InitHook
import net.minecraft.nbt.CompoundTag

object SentinelBedAmbitHook : InitHook() {
	override fun init() {
		CastingEnvironment.addCreateEventListener { env: CastingEnvironment, _: CastingImage ->
			env.addExtension(SentinelBedComponent(env))
		}
	}
}