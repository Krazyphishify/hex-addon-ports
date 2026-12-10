package miyucomics.hexical.feature.media_log

import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.eval.env.PlayerBasedCastEnv
import at.petrak.hexcasting.api.casting.eval.vm.CastingImage
import miyucomics.hexical.misc.InitHook

object ServerSpyingHooks : InitHook() {
	override fun init() {
		CastingEnvironment.addCreateEventListener { env: CastingEnvironment, _: CastingImage ->
			if (MediaLogField.isEnvCompatible(env))
				env.addExtension(MediaLogComponent(env as PlayerBasedCastEnv))
		}
	}
}
