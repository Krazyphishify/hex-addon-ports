package miyucomics.hexpose.actions.item_stack

import net.minecraft.core.component.DataComponents
import at.petrak.hexcasting.api.casting.castables.ConstMediaAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.iota.ListIota
import at.petrak.hexcasting.api.casting.iota.NullIota
import miyucomics.hexpose.iotas.DisplayIota
import net.minecraft.world.item.WritableBookItem
import net.minecraft.world.item.WrittenBookItem
import net.minecraft.network.chat.Component
import ram.talia.moreiotas.api.getItemStack

object OpReadBook : ConstMediaAction {
	override val argc = 1
	override fun execute(args: List<Iota>, env: CastingEnvironment): List<Iota> {
		val book = args.getItemStack(0, argc)
		val pages = when (book.item) {
			// 1.21: pages live in data components; raw() is the unfiltered text, as the NBT used to store
			is WritableBookItem -> book.get(DataComponents.WRITABLE_BOOK_CONTENT)?.pages()?.map { DisplayIota.createSanitized(Component.literal(it.raw())) } ?: return listOf(NullIota())
			is WrittenBookItem -> book.get(DataComponents.WRITTEN_BOOK_CONTENT)?.pages()?.map { DisplayIota.createSanitized(it.raw()) } ?: return listOf(NullIota())
			else -> return listOf(NullIota())
		}
		return listOf(ListIota(pages))
	}
}