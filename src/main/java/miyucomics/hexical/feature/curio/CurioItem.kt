package miyucomics.hexical.feature.curio

import at.petrak.hexcasting.api.casting.iota.Iota
import miyucomics.hexical.feature.curio.curios.*
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.server.level.ServerPlayer
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.InteractionHand

abstract class CurioItem : Item(Properties().stacksTo(1)) {
	open fun postCharmCast(user: ServerPlayer, item: ItemStack, hand: InteractionHand, world: ServerLevel, stack: List<Iota>) {}

	companion object {
		private val specialCurios = mapOf(
			"compass" to CompassCurio,
			"handbell" to HandbellCurio,
			"flute" to FluteCurio,
			"staff" to StaffCurio
		)

		fun getCurioFromName(name: String): CurioItem {
			if (specialCurios.containsKey(name))
				return specialCurios[name]!!
			return BaseCurio()
		}
	}
}