package miyucomics.hexpose.actions.misc

import at.petrak.hexcasting.api.casting.castables.ConstMediaAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.iota.NullIota
import miyucomics.hexpose.iotas.getBiome
import miyucomics.hexpose.utils.wordify
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.world.entity.npc.VillagerType
import ram.talia.moreiotas.api.asActionResult

object OpVillagerTypeFromBiome : ConstMediaAction {
	override val argc = 1
	override fun execute(args: List<Iota>, env: CastingEnvironment): List<Iota> {
		val type = VillagerType.BY_BIOME[args.getBiome(0)] ?: return listOf(NullIota())
		return BuiltInRegistries.VILLAGER_TYPE.getKey(type).wordify().asActionResult
	}
}