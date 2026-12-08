package miyucomics.hexpose.actions.processors

import net.minecraft.world.item.Item
import net.minecraft.core.component.DataComponents
import at.petrak.hexcasting.api.casting.castables.ConstMediaAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.mishaps.MishapInvalidIota
import miyucomics.hexpose.iotas.getItemType
import miyucomics.hexpose.utils.coerceItemType
import net.minecraft.world.food.FoodProperties

class OpGetFoodTypeData(private val process: (FoodProperties, Item) -> List<Iota>) : ConstMediaAction {
	override val argc = 1
	override fun execute(args: List<Iota>, env: CastingEnvironment) =
		args.coerceItemType(0, env, argc).let { item -> process(item.components().get(DataComponents.FOOD) ?: throw MishapInvalidIota.of(args[0], 0, "food_item"), item) }
}