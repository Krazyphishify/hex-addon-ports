package miyucomics.hexical.misc

import at.petrak.hexcasting.api.HexAPI
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.eval.vm.CastingImage.ParenthesizedIota
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.mishaps.MishapOthersName
import at.petrak.hexcasting.xplat.IXplatAbstractions
import at.petrak.hexcasting.api.utils.TreeList
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.Tag
import net.minecraft.server.level.ServerPlayer
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.InteractionHand

object CastingUtils {
	fun assertNoTruename(iota: Iota, env: CastingEnvironment) {
		val mishap = MishapOthersName.getTrueNameMishapFromDatum(env.world, iota, env.castingEntity as? ServerPlayer)
		if (mishap != null)
			throw mishap
	}

	fun isEnlightened(player: ServerPlayer): Boolean {
		val advancement = player.server.advancements.get(HexAPI.modLoc("enlightenment")) ?: return false
		return player.advancements.getOrStartProgress(advancement).isDone
	}

	@JvmStatic
	fun giveIota(player: ServerPlayer, iota: Iota) {
		val image = IXplatAbstractions.INSTANCE.getStaffcastVM(player, InteractionHand.MAIN_HAND).image
		val newImage = if (image.parenCount == 0) {
			val stack = image.stack.toMutableList()
			stack.add(iota)
			image.copy(stack = TreeList.from(stack))
		} else {
			val parenthesized = image.parenthesized.toMutableList()
			parenthesized.add(ParenthesizedIota(iota, false))
			image.copy(parenthesized = TreeList.from(parenthesized))
		}
		IXplatAbstractions.INSTANCE.setStaffcastImage(player, newImage)
	}


	fun getHex(nbt: CompoundTag, world: ServerLevel) = HexSerialization.deserializeHex(nbt.getList("hex", Tag.TAG_COMPOUND.toInt()), world)
	fun getMedia(nbt: CompoundTag) = nbt.getLong("media")
	fun getMaxMedia(nbt: CompoundTag) = nbt.getLong("max_media")
}