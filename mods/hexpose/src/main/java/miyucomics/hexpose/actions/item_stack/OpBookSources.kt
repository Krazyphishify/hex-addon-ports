package miyucomics.hexpose.actions.item_stack

import net.minecraft.core.component.DataComponents
import at.petrak.hexcasting.api.casting.castables.ConstMediaAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.iota.DoubleIota
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.iota.NullIota
import miyucomics.hexpose.iotas.DisplayIota
import net.minecraft.world.item.WrittenBookItem
import net.minecraft.network.chat.Component
import ram.talia.moreiotas.api.getItemStack

object OpBookSources : ConstMediaAction {
	override val argc = 1
	override fun execute(args: List<Iota>, env: CastingEnvironment): List<Iota> {
		val book = args.getItemStack(0, argc)
		if (book.item !is WrittenBookItem)
			return listOf(NullIota())
		// 1.21: book data lives in the WRITTEN_BOOK_CONTENT data component instead of NBT
		val content = book.get(DataComponents.WRITTEN_BOOK_CONTENT)
		return listOf(
			DisplayIota.createSanitized(Component.literal(content?.author() ?: "")),
			DoubleIota((content?.generation() ?: 0).toDouble())
		)
	}
}