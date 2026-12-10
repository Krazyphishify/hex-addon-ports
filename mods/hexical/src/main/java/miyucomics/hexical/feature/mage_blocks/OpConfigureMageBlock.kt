package miyucomics.hexical.feature.mage_blocks

import at.petrak.hexcasting.api.casting.ParticleSpray
import at.petrak.hexcasting.api.casting.RenderedSpell
import at.petrak.hexcasting.api.casting.castables.SpellAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.getBlockPos
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.mishaps.MishapBadBlock
import miyucomics.hexical.init.HexicalAdvancements
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.phys.Vec3

class OpConfigureMageBlock(private val modifier: MageBlockModifierType<*>) : SpellAction {
	override val argc = modifier.argc + 1
	override fun execute(args: List<Iota>, env: CastingEnvironment): SpellAction.Result {
		val position = args.getBlockPos(0, argc)
		env.assertPosInRange(position)
		if (env.world.getBlockState(position).block !is MageBlock)
			throw MishapBadBlock.of(position, "mage_block")
		val modifier = modifier.construct(args)
		return SpellAction.Result(Spell(position, modifier), 0, listOf(ParticleSpray.cloud(Vec3.atCenterOf(position), 1.0)))
	}

	private data class Spell(val pos: BlockPos, val modifier: MageBlockModifier) : RenderedSpell {
		override fun cast(env: CastingEnvironment) {
			(env.castingEntity as? ServerPlayer)?.let(HexicalAdvancements.DIY::trigger)
			(env.world.getBlockEntity(pos) as? MageBlockEntity)?.addModifier(modifier)
		}
	}
}
