package miyucomics.efhexs.actions

import at.petrak.hexcasting.api.casting.asActionResult
import at.petrak.hexcasting.api.casting.castables.ConstMediaAction
import at.petrak.hexcasting.api.casting.castables.SpellAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.getEntity
import at.petrak.hexcasting.api.casting.getPositiveDoubleUnderInclusive
import at.petrak.hexcasting.api.casting.getVec3
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.mishaps.MishapBadCaster
import at.petrak.hexcasting.api.casting.mishaps.MishapInvalidIota
import at.petrak.hexcasting.api.misc.MediaConstants
import miyucomics.efhexs.iotas.SoundIota
import miyucomics.efhexs.misc.PlayerEntityMinterface
import miyucomics.efhexs.network.ItemPickupPayload
import miyucomics.efhexs.network.SoundEffectPayload
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.world.entity.player.Player
import ram.talia.moreiotas.api.casting.iota.StringIota
import ram.talia.moreiotas.api.getItemStack

object OpGetParticles : ConstMediaAction {
	override val argc = 0
	override fun execute(args: List<Iota>, env: CastingEnvironment): List<Iota> {
		if (env.castingEntity !is Player)
			throw MishapBadCaster()
		return (env.castingEntity as PlayerEntityMinterface).getParticles().map { StringIota.makeUnchecked(it.toString()) }.asActionResult
	}
}

object OpPlaySound : SpellAction {
	override val argc = 4
	override fun execute(args: List<Iota>, env: CastingEnvironment): SpellAction.Result {
		val id = args.getResourceLocation(0, argc, "sound_id")
		// A sound iota from Audio Reflection is a sound a client really played, even when it isn't in the
		// sound registry (ExtraSounds makes its sounds on the fly, e.g. extrasounds:item.select...).
		// Only check the registry for typed-in names.
		if (args[0] !is SoundIota && !BuiltInRegistries.SOUND_EVENT.containsKey(id))
			throw MishapInvalidIota.of(args[0], 3, "sound_id")
		val pos = args.getVec3(1, argc)
		env.assertVecInRange(pos)
		val volume = args.getPositiveDoubleUnderInclusive(2, 2.0, argc)
		val pitch = args.getPositiveDoubleUnderInclusive(3, 2.0, argc)
		return SpellAction.Result(EffectSpell(pos, SoundEffectPayload(id, pos, volume.toFloat(), pitch.toFloat())), MediaConstants.DUST_UNIT / 16, listOf())
	}
}

object OpPlayItemPickup : SpellAction {
	override val argc = 3
	override fun execute(args: List<Iota>, env: CastingEnvironment): SpellAction.Result {
		val stack = args.getItemStack(0, argc)
		val position = args.getVec3(1, argc)
		env.assertVecInRange(position)
		val receiver = args.getEntity(env.world, 2, argc)
		env.assertEntityInRange(receiver)
		return SpellAction.Result(EffectSpell(position, ItemPickupPayload(stack.copy(), position, receiver.id)), MediaConstants.DUST_UNIT / 32, listOf())
	}
}
