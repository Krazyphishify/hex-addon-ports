package miyucomics.hexical.feature.grimoire

import miyucomics.hexical.neoforge.customTagOrEmpty
import miyucomics.hexical.neoforge.editTag
import at.petrak.hexcasting.api.casting.RenderedSpell
import at.petrak.hexcasting.api.casting.castables.SpellAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.getList
import at.petrak.hexcasting.api.casting.getPattern
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.math.HexPattern
import at.petrak.hexcasting.api.casting.mishaps.MishapBadOffhandItem
import miyucomics.hexical.neoforge.containsTag
import miyucomics.hexical.neoforge.getCompound
import at.petrak.hexcasting.api.utils.putCompound
import at.petrak.hexcasting.api.utils.putList
import miyucomics.hexical.init.HexicalItems
import miyucomics.hexical.misc.CastingUtils
import miyucomics.hexical.misc.HexSerialization
import net.minecraft.world.item.ItemStack
import net.minecraft.nbt.CompoundTag

object OpGrimoireWrite : SpellAction {
	override val argc = 2
	override fun execute(args: List<Iota>, env: CastingEnvironment): SpellAction.Result {
		val itemInfo = env.getHeldItemToOperateOn { stack -> stack.`is`(HexicalItems.GRIMOIRE_ITEM) }
		if (itemInfo == null)
			throw MishapBadOffhandItem.of(null, "grimoire")

		val stack = itemInfo.stack
		if (stack.containsTag("expansions") && stack.getCompound("expansions")!!.size() > 512)
			throw MishapBadOffhandItem.of(null, "nonfull_grimoire")

		OpGrimoireIndex.populateGrimoireMetadata(stack)
		CastingUtils.assertNoTruename(args[1], env)

		return SpellAction.Result(Spell(stack, args.getPattern(0, argc), args.getList(1, argc).toList()), 0, listOf())
	}

	private data class Spell(val stack: ItemStack, val key: HexPattern, val expansion: List<Iota>) : RenderedSpell {
		override fun cast(env: CastingEnvironment) {
			stack.editTag { tag ->
				if (!tag.contains("expansions"))
					tag.putCompound("expansions", CompoundTag())
				tag.getCompound("expansions").putList(key.signature.toAnglesString(), HexSerialization.serializeHex(expansion))

				if (!tag.contains("metadata"))
					tag.putCompound("metadata", CompoundTag())
				val data = CompoundTag()
				data.putInt("direction", key.orientation.ordinal)
				tag.getCompound("metadata").putCompound(key.signature.toAnglesString(), data)
			}
		}
	}
}