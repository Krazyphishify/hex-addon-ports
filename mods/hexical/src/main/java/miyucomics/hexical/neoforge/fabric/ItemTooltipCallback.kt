package miyucomics.hexical.neoforge.fabric

import net.minecraft.network.chat.Component
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.neoforged.neoforge.common.NeoForge
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent

/** NeoForge 1.21.1 port: stand-in for Fabric's client ItemTooltipCallback, backed by NeoForge's ItemTooltipEvent. */
object ItemTooltipCallback {
	val EVENT = Event()

	class Event internal constructor() {
		fun register(callback: (stack: ItemStack, flag: TooltipFlag, lines: MutableList<Component>) -> Unit) {
			NeoForge.EVENT_BUS.addListener { event: ItemTooltipEvent -> callback(event.itemStack, event.flags, event.toolTip) }
		}
	}
}
