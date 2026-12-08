package dev.kineticcat.hexportation.casting.actions

import at.petrak.hexcasting.api.casting.castables.ConstMediaAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.iota.ListIota
import dev.kineticcat.hexportation.api.Storage
import dev.kineticcat.hexportation.api.casting.iota.StorageViewIota
import dev.kineticcat.hexportation.api.getConduit

class OpGetInvData(val sink: Boolean = false) : ConstMediaAction {
    override val argc = 1
    override fun execute(args: List<Iota>, env: CastingEnvironment): List<Iota> {
        val conduit = args.getConduit(0, argc)
        val storage = Storage(conduit, env.world)
        if (storage.mode == null) return listOf()
        val views: List<Iota> = storage.views(sink).map(::StorageViewIota)
        // upstream returned item and fluid views in reverse slot order
        return listOf(ListIota(if (storage.mode == Storage.Modes.ENERGY) views else views.asReversed()))
    }
}
