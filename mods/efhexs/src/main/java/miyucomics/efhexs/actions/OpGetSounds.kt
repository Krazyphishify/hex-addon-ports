package miyucomics.efhexs.actions

import at.petrak.hexcasting.api.casting.asActionResult
import at.petrak.hexcasting.api.casting.castables.ConstMediaAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.mishaps.MishapBadCaster
import miyucomics.efhexs.iotas.SoundIota
import miyucomics.efhexs.misc.PlayerEntityMinterface
import net.minecraft.world.entity.player.Player

object OpGetSounds : ConstMediaAction {
	override val argc = 0
	override fun execute(args: List<Iota>, env: CastingEnvironment): List<Iota> {
		if (env.castingEntity !is Player)
			throw MishapBadCaster()
		return (env.castingEntity as PlayerEntityMinterface).getSounds().map(::SoundIota).asActionResult
	}
}
