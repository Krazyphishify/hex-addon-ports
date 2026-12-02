package miyucomics.hexical.feature.curio.curios

import at.petrak.hexcasting.api.casting.iota.Iota
import miyucomics.hexical.feature.curio.CurioItem
import miyucomics.hexical.init.HexicalSounds
import net.minecraft.world.item.ItemStack
import net.minecraft.server.level.ServerPlayer
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundSource
import net.minecraft.world.InteractionHand

object StaffCurio : CurioItem() {
	override fun postCharmCast(user: ServerPlayer, item: ItemStack, hand: InteractionHand, world: ServerLevel, stack: List<Iota>) {
		user.level().playSound(null, user.x, user.y, user.z, HexicalSounds.MAGIC_WOOSHES, SoundSource.PLAYERS, 1f, 1f)
	}
}