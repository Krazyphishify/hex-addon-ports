package miyucomics.hexical.feature.confection

import net.minecraft.server.level.ServerPlayer
import miyucomics.hexical.neoforge.editTag
import at.petrak.hexcasting.api.casting.ParticleSpray
import at.petrak.hexcasting.api.casting.RenderedSpell
import at.petrak.hexcasting.api.casting.castables.SpellAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.getList
import at.petrak.hexcasting.api.casting.getVec3
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.misc.MediaConstants
import at.petrak.hexcasting.api.utils.putList
import miyucomics.hexical.init.HexicalAdvancements
import miyucomics.hexical.init.HexicalItems
import miyucomics.hexical.misc.CastingUtils
import miyucomics.hexical.misc.HexSerialization
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.item.ItemStack
import net.minecraft.world.phys.Vec3

object OpConjureHextito : SpellAction {
	override val argc = 2
	override fun execute(args: List<Iota>, env: CastingEnvironment): SpellAction.Result {
		val position = args.getVec3(0, argc)
		env.assertVecInRange(position)
		CastingUtils.assertNoTruename(args[1], env)
		return SpellAction.Result(Spell(position, args.getList(1, argc).toList()), MediaConstants.DUST_UNIT / 2, listOf(ParticleSpray.burst(position, 1.0)))
	}

	private data class Spell(val position: Vec3, val hex: List<Iota>) : RenderedSpell {
		override fun cast(env: CastingEnvironment) {
			val stack = ItemStack(HexicalItems.HEXTITO_ITEM, 1)
			stack.editTag { it.putList("hex", HexSerialization.serializeHex(hex)) }
			val entity = ItemEntity(env.world, position.x, position.y, position.z, stack)
			entity.setPickUpDelay(1) // nearly imperceptible but allows for hextito quines, otherwise Minecraft vanishes the item
			env.world.addFreshEntity(entity)

			if (env is HextitoCastEnv)
				HexicalAdvancements.HEXTITO_QUINE.trigger((env.castingEntity as ServerPlayer))
		}
	}
}