package miyucomics.hexical.feature.autograph

import miyucomics.hexical.neoforge.IotaNbt
import miyucomics.hexical.neoforge.editTag
import miyucomics.hexical.neoforge.customTagOrEmpty
import at.petrak.hexcasting.api.casting.RenderedSpell
import at.petrak.hexcasting.api.casting.castables.SpellAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.eval.env.StaffCastEnv
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.mishaps.MishapBadOffhandItem
import at.petrak.hexcasting.api.utils.getOrCreateList
import at.petrak.hexcasting.api.utils.putCompound
import at.petrak.hexcasting.xplat.IXplatAbstractions
import net.minecraft.world.item.ItemStack
import net.minecraft.nbt.CompoundTag
import net.minecraft.server.level.ServerPlayer

object OpAutograph : SpellAction {
	override val argc = 0
	override fun execute(args: List<Iota>, env: CastingEnvironment): SpellAction.Result {
		if (env !is StaffCastEnv)
			throw NeedsStaffMishap()
		val stack = env.getHeldItemToOperateOn { !it.isEmpty } ?: throw MishapBadOffhandItem.of(null, "anything")
		return SpellAction.Result(Spell(stack.stack), 0, listOf())
	}

	private data class Spell(val stack: ItemStack) : RenderedSpell {
		override fun cast(env: CastingEnvironment) {
			val caster = env.castingEntity as ServerPlayer
			stack.editTag { tag ->
				val list = tag.getOrCreateList("autographs", CompoundTag.TAG_COMPOUND.toInt())
				list.removeIf { compound -> (compound as CompoundTag).getString("name") == caster.scoreboardName }
				list.add(0, CompoundTag().apply {
					putString("name", caster.scoreboardName)
					put("pigment", IotaNbt.serializePigment(IXplatAbstractions.INSTANCE.getPigment(caster)))
				})
			}
		}
	}
}