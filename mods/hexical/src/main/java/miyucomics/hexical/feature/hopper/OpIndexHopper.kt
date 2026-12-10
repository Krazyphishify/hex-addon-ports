package miyucomics.hexical.feature.hopper

import at.petrak.hexcasting.api.casting.asActionResult
import at.petrak.hexcasting.api.casting.castables.ConstMediaAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.iota.NullIota
import at.petrak.hexcasting.api.casting.mishaps.MishapInvalidIota
import miyucomics.hexical.feature.hopper.targets.InventoryEndpoint
import ram.talia.moreiotas.api.casting.iota.ItemStackIota

object OpIndexHopper : ConstMediaAction {
	override val argc = 1
	override fun execute(args: List<Iota>, env: CastingEnvironment): List<Iota> {
		val source = HopperEndpointRegistry.resolve(args[0], env, null) as? InventoryEndpoint ?: throw MishapInvalidIota.of(args[0], 0, "inventory")
		val inventory = source.inventory
		// Upstream called the Fabric MoreIotas' createOptimized, which the NeoForge MoreIotas does not have. Empty slots
		// become Null here; that is my reading of what "optimized" did upstream, not something I could check.
		return (0 until inventory.containerSize).map { inventory.getItem(it).let { stack -> if (stack.isEmpty) NullIota() else ItemStackIota.createFiltered(stack) } }.asActionResult
	}
}
