package miyucomics.overevaluate.actions.metaevals

import at.petrak.hexcasting.api.casting.eval.vm.FrameForEach
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.mishaps.MishapNotEnoughArgs

object OpCastor : OpModifyThoth() {
	override fun updateFrame(frame: FrameForEach, stack: MutableList<Iota>) =
		frame.copy(data = frame.data.prepended(stack.removeLastOrNull() ?: throw MishapNotEnoughArgs(1, 0)))
}