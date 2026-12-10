package miyucomics.hexical.feature.telepathy

import at.petrak.hexcasting.api.casting.castables.ConstMediaAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.iota.Iota
import miyucomics.hexical.init.HexicalAdvancements
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.network.protocol.game.ClientboundSoundPacket
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource

// Restored from upstream bcb199f72^ (removed upstream in favour of EfHexs' sound spells).
class OpHallucinateSound(private val sound: SoundEvent) : ConstMediaAction {
	override val argc = 0
	override fun execute(args: List<Iota>, env: CastingEnvironment): List<Iota> {
		val caster = env.castingEntity as? ServerPlayer ?: return emptyList()
		// Sent only to the caster, so nobody else hears it.
		caster.connection.send(ClientboundSoundPacket(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound), SoundSource.MASTER, caster.x, caster.y, caster.z, 1f, 1f, 0))
		HexicalAdvancements.HALLUCINATE.trigger(caster)
		return emptyList()
	}
}
