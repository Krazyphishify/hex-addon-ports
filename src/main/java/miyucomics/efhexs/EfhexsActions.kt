package miyucomics.efhexs

import at.petrak.hexcasting.api.casting.ActionRegistryEntry
import at.petrak.hexcasting.api.casting.castables.Action
import at.petrak.hexcasting.api.casting.getDouble
import at.petrak.hexcasting.api.casting.getPositiveDoubleUnderInclusive
import at.petrak.hexcasting.api.casting.getVec3
import at.petrak.hexcasting.api.casting.math.HexDir
import at.petrak.hexcasting.api.casting.math.HexPattern
import at.petrak.hexcasting.api.casting.mishaps.MishapInvalidIota
import at.petrak.hexcasting.common.particles.ConjureParticleOptions
import miyucomics.efhexs.actions.*
import net.minecraft.core.particles.BlockParticleOption
import net.minecraft.core.particles.ColorParticleOption
import net.minecraft.core.particles.DustColorTransitionOptions
import net.minecraft.core.particles.DustParticleOptions
import net.minecraft.core.particles.ItemParticleOption
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.core.particles.SimpleParticleType
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.FastColor
import net.minecraft.util.Mth
import net.minecraft.world.phys.Vec3
import ram.talia.moreiotas.api.getItemStack

object EfhexsActions {
	fun init(sink: (ResourceLocation, ActionRegistryEntry) -> Unit) {
		fun register(name: String, signature: String, startDir: HexDir, action: Action) =
			sink(EfhexsMain.id(name), ActionRegistryEntry(HexPattern.fromAngleString(signature, startDir), action))

		register("set_target", "aawawqeqqqqqwa", HexDir.EAST, OpSetTargets)
		register("get_sounds", "aeede", HexDir.WEST, OpGetSounds)
		register("play_sound", "qaqqd", HexDir.WEST, OpPlaySound)
		register("get_particles", "eqqqqqaq", HexDir.NORTH_EAST, OpGetParticles)

		// Conjure Particle: id, position, velocity (the id comes first, unlike the variants below)
		register("play_particle", "eqqqqqaaw", HexDir.NORTH_EAST, OpPlayParticle(1, { args, _, argc ->
			val type = particleTypeById(args, 0, argc)
			type as? SimpleParticleType ?: throw MishapInvalidIota.of(args[0], argc - 1, "simple_particle_id")
		}, first = 1))

		// Variants: position, velocity, then their own arguments
		register("play_dust_particle", "eqqqqqaaq", HexDir.NORTH_EAST, OpPlayParticle(2, { args, _, argc ->
			val color = args.getVec3(2, argc)
			val scale = args.getPositiveDoubleUnderInclusive(3, 10.0, argc)
			DustParticleOptions(color.toVector3f(), scale.toFloat())
		}))
		register("play_dust_transition_particle", "eqqqqqaaqda", HexDir.NORTH_EAST, OpPlayParticle(3, { args, _, argc ->
			val colorA = args.getVec3(2, argc)
			val colorB = args.getVec3(3, argc)
			val scale = args.getDouble(4, argc)
			DustColorTransitionOptions(colorA.toVector3f(), colorB.toVector3f(), scale.toFloat())
		}))
		register("play_block_particle", "eqqqqqaawqqqae", HexDir.NORTH_EAST, OpPlayParticle(1, { args, _, argc ->
			BlockParticleOption(ParticleTypes.BLOCK, blockById(args, argc))
		}))
		register("play_falling_dust_particle", "eqqqqqaaqw", HexDir.NORTH_EAST, OpPlayParticle(1, { args, _, argc ->
			BlockParticleOption(ParticleTypes.FALLING_DUST, blockById(args, argc))
		}))
		register("play_item_particle", "eqqqqqaaeaq", HexDir.NORTH_EAST, OpPlayParticle(1, { args, _, argc ->
			ItemParticleOption(ParticleTypes.ITEM, args.getItemStack(2, argc).copy())
		}))
		register("play_hex_particle", "eqqqqqaewawqwaw", HexDir.NORTH_EAST, OpPlayParticle(1, { args, _, argc ->
			ConjureParticleOptions(argb(args.getVec3(2, argc)))
		}))
		register("play_potion_effect", "eqqqqqaqqqqq", HexDir.NORTH_EAST, OpPlayParticle(1, { args, _, argc ->
			ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, argb(args.getVec3(2, argc)))
		}))
		register("play_item_pickup", "eqqqqqaqwqa", HexDir.NORTH_EAST, OpPlayItemPickup)
	}

	private fun blockById(args: List<at.petrak.hexcasting.api.casting.iota.Iota>, argc: Int) =
		BuiltInRegistries.BLOCK.getOptional(args.getResourceLocation(2, argc, "block_id"))
			.orElseThrow { MishapInvalidIota.of(args[2], argc - 3, "block_id") }.defaultBlockState()

	private fun argb(color: Vec3) = FastColor.ARGB32.color(255,
		(Mth.clamp(color.x, 0.0, 1.0) * 255).toInt(),
		(Mth.clamp(color.y, 0.0, 1.0) * 255).toInt(),
		(Mth.clamp(color.z, 0.0, 1.0) * 255).toInt())
}
