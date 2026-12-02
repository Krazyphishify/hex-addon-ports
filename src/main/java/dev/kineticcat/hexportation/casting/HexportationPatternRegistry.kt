package dev.kineticcat.hexportation.casting

import at.petrak.hexcasting.api.casting.ActionRegistryEntry
import at.petrak.hexcasting.api.casting.castables.Action
import at.petrak.hexcasting.api.casting.iota.DoubleIota
import at.petrak.hexcasting.api.casting.math.HexDir
import at.petrak.hexcasting.api.casting.math.HexPattern
import dev.kineticcat.hexportation.Hexportation
import dev.kineticcat.hexportation.casting.actions.*
import net.minecraft.resources.ResourceLocation
import ram.talia.moreiotas.api.casting.iota.StringIota

object HexportationPatternRegistry {
	fun init(sink: (ResourceLocation, ActionRegistryEntry) -> Unit) {
		fun make(signature: String, dir: HexDir, name: String, act: Action) =
			sink(Hexportation.id(name), ActionRegistryEntry(HexPattern.fromAngleString(signature, dir), act))

		make("eadewewedaedwqeadewewedaedww", HexDir.NORTH_EAST, "make_conduit", OpMakeConduit)
		make("qadeeedewe", HexDir.SOUTH_EAST, "send_item", OpSendThing)
		make("eeeeedwwadeeede", HexDir.NORTH_EAST, "get_source_inv", OpGetInvData(false))
		make("deeedeqeeeeedw", HexDir.NORTH_WEST, "get_sink_inv", OpGetInvData(true))
		make("deeedewadeeede", HexDir.NORTH_WEST, "send_item_filt", OpSendThingFiltered)
		make("adeeedewq", HexDir.EAST, "get_view_amount", OpGetViewData { DoubleIota(it.amount.toDouble()) })
		make("adeeedeww", HexDir.EAST, "get_view_capacity", OpGetViewData { DoubleIota(it.capacity.toDouble()) })
		make("adeeedewe", HexDir.EAST, "get_view_name", OpGetViewData { StringIota.makeUnchecked(it.InternalName) })
		make("aqaawdaqqqaqw", HexDir.SOUTH_EAST, "slurp", OpSlurp)
		make("daqqqaqeaqaa", HexDir.EAST, "spit", OpSpit)
		make("aqaawdaqqqaqeaqaa", HexDir.SOUTH_EAST, "transplace", OpTransplace)
	}
}
