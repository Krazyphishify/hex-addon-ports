package miyucomics.hexpose.actions.blockstates

import net.minecraft.world.phys.Vec3
import at.petrak.hexcasting.api.casting.asActionResult
import at.petrak.hexcasting.api.casting.castables.ConstMediaAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.getBlockPos
import at.petrak.hexcasting.api.casting.iota.GarbageIota
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.iota.NullIota
import net.minecraft.world.level.block.state.properties.BooleanProperty
import net.minecraft.world.level.block.state.properties.DirectionProperty
import net.minecraft.world.level.block.state.properties.EnumProperty
import net.minecraft.world.level.block.state.properties.IntegerProperty
import ram.talia.moreiotas.api.asActionResult
import ram.talia.moreiotas.api.getString

object OpQueryBlockProperty : ConstMediaAction {
	override val argc = 2
	override fun execute(args: List<Iota>, env: CastingEnvironment): List<Iota> {
		val pos = args.getBlockPos(0, argc)
		env.assertPosInRange(pos)
		val propertyName = args.getString(1, argc)

		val state = env.world.getBlockState(pos)
		val property = state.properties.firstOrNull { it.name == propertyName } ?: return listOf(NullIota())

		return when (property) {
			is BooleanProperty -> state.getValue(property).asActionResult
			is DirectionProperty -> Vec3.atLowerCornerOf(state.getValue(property).normal).asActionResult
			is EnumProperty -> state.getValue(property).toString().asActionResult
			is IntegerProperty -> state.getValue(property).asActionResult
			else -> listOf(GarbageIota())
		}
	}
}