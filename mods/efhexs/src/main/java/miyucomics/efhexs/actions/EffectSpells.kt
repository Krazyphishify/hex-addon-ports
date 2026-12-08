package miyucomics.efhexs.actions

import at.petrak.hexcasting.api.casting.RenderedSpell
import at.petrak.hexcasting.api.casting.castables.SpellAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.eval.vm.CastingImage
import at.petrak.hexcasting.api.casting.getVec3
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.mishaps.MishapInvalidIota
import at.petrak.hexcasting.api.casting.mishaps.MishapNotEnoughArgs
import at.petrak.hexcasting.api.misc.MediaConstants
import miyucomics.efhexs.iotas.SoundIota
import miyucomics.efhexs.misc.Targets
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.phys.Vec3
import net.neoforged.neoforge.network.PacketDistributor
import ram.talia.moreiotas.api.casting.iota.StringIota

/** Reads a resource location from a MoreIotas string iota (upstream used Hexpose 1.x identifier iotas). */
fun List<Iota>.getResourceLocation(idx: Int, argc: Int, name: String): ResourceLocation {
	val x = this.getOrElse(idx) { throw MishapNotEnoughArgs(idx + 1, this.size) }
	val reverseIdx = argc - (idx + 1)
	if (x is SoundIota) return x.sound.type
	if (x !is StringIota) throw MishapInvalidIota.ofType(x, reverseIdx, name)
	return ResourceLocation.tryParse(x.string) ?: throw MishapInvalidIota.of(x, reverseIdx, name)
}

/**
 * Sends an effect payload when the spell resolves, to the players tracking that chunk (narrowed by Haunt).
 * Upstream queued these and only sent them when Haunt was cast (its post-cast flush was commented out),
 * so effects never showed up without Haunt; here they are sent right away.
 */
class EffectSpell(private val position: Vec3, private val payload: CustomPacketPayload) : RenderedSpell {
	override fun cast(env: CastingEnvironment) {
		send(env, null)
	}

	override fun cast(env: CastingEnvironment, image: CastingImage): CastingImage? {
		send(env, image)
		return null
	}

	private fun send(env: CastingEnvironment, image: CastingImage?) {
		for (player in Targets.receivers(env.world, image, position))
			PacketDistributor.sendToPlayer(player, payload)
	}
}

/**
 * Conjure Particle and its variants: position and velocity, then [extra] more arguments that build the
 * particle. Upstream had the variants (dust, debris, ...) written out but commented out; they're enabled here.
 */
class OpPlayParticle(extra: Int, private val build: (List<Iota>, CastingEnvironment, Int) -> ParticleOptions, private val first: Int = 0) : SpellAction {
	override val argc = 2 + extra
	override fun execute(args: List<Iota>, env: CastingEnvironment): SpellAction.Result {
		val position = args.getVec3(first, argc)
		env.assertVecInRange(position)
		val velocity = args.getVec3(first + 1, argc)
		val options = build(args, env, argc)
		val payload = miyucomics.efhexs.network.ParticleEffectPayload(options, position, velocity)
		return SpellAction.Result(EffectSpell(position, payload), MediaConstants.DUST_UNIT / 32, listOf())
	}
}

fun particleTypeById(args: List<Iota>, idx: Int, argc: Int) =
	args.getResourceLocation(idx, argc, "particle_id").let { id ->
		BuiltInRegistries.PARTICLE_TYPE.getOptional(id).orElseThrow { MishapInvalidIota.of(args[idx], argc - (idx + 1), "particle_id") }
	}
