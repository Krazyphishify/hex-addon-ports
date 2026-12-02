package miyucomics.hexical.feature.autograph

import miyucomics.hexical.neoforge.customTag
import miyucomics.hexical.neoforge.hasCustomTag
import at.petrak.hexcasting.api.casting.asActionResult
import at.petrak.hexcasting.api.casting.castables.ConstMediaAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.getPlayer
import at.petrak.hexcasting.api.casting.iota.Iota
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.Tag
import ram.talia.moreiotas.api.getItemStack

object OpHasAutograph : ConstMediaAction {
	override val argc = 2
	override fun execute(args: List<Iota>, env: CastingEnvironment): List<Iota> {
		val stack = args.getItemStack(0, argc)
		if (!stack.hasCustomTag())
			return false.asActionResult
		if (!stack.customTag!!.contains("autographs"))
			return false.asActionResult
		val player = args.getPlayer(env.world, 1, argc)
		val list = stack.customTag!!.getList("autographs", Tag.TAG_COMPOUND.toInt())
		return (list.count { (it as CompoundTag).getString("name") == player.scoreboardName } > 0).asActionResult
	}
}