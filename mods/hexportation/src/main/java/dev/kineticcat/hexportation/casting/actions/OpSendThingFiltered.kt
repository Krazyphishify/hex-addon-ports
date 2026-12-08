package dev.kineticcat.hexportation.casting.actions

import at.petrak.hexcasting.api.casting.RenderedSpell
import at.petrak.hexcasting.api.casting.castables.SpellAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.eval.env.CircleCastEnv
import at.petrak.hexcasting.api.casting.getList
import at.petrak.hexcasting.api.casting.iota.DoubleIota
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.mishaps.MishapInvalidIota
import dev.kineticcat.hexportation.api.Storage
import dev.kineticcat.hexportation.api.getConduit
import dev.kineticcat.hexportation.api.moveEnergy
import dev.kineticcat.hexportation.api.moveFluid
import dev.kineticcat.hexportation.api.moveItems

object OpSendThingFiltered : SpellAction {
    override val argc: Int = 2
    override fun execute(args: List<Iota>, env: CastingEnvironment): SpellAction.Result {
        val conduit = args.getConduit(0, argc)
        val list = args.getList(1, argc)
        if (!list.all { iota -> iota is DoubleIota && DoubleIota.tolerates(iota.double % 1, 0.0) })
            throw MishapInvalidIota.of(args[1], 0, "non_int_list")
        val amounts = list.map { iota -> (iota as DoubleIota).double.toLong() }
        val storage = Storage(conduit, env.world)
        storage.mode ?: throw MishapInvalidIota.of(args[0], 1, "invalid_conduit")
        // upstream's reduce left the first amount uncosted (and crashed on an empty list)
        val cost = amounts.sumOf { storage.cost(it) ?: 0 }
        return SpellAction.Result(
            Spell(storage, amounts),
            if (env is CircleCastEnv) 0 else cost,
            listOf(sourceSpray(conduit), sinkSpray(conduit))
        )
    }

    /** Moves amounts[i] out of slot/tank i, as far as the list goes. */
    private data class Spell(val storage: Storage, val amounts: List<Long>) : RenderedSpell {
        override fun cast(env: CastingEnvironment) {
            val conduit = storage.conduit
            when (storage.mode) {
                Storage.Modes.ITEM -> {
                    val (source, sink) = conduit.getItemStoragesOrNull(env.world)
                    if (source == null || sink == null) return
                    amounts.forEachIndexed { slot, amt -> if (slot < source.slots && amt > 0) moveItems(source, sink, amt, slot) }
                }
                Storage.Modes.FLUID -> {
                    val (source, sink) = conduit.getFluidStoragesOrNull(env.world)
                    if (source == null || sink == null) return
                    amounts.forEachIndexed { tank, amt ->
                        if (tank < source.tanks && amt > 0) {
                            val fluid = source.getFluidInTank(tank)
                            if (!fluid.isEmpty) moveFluid(source, sink, amt, fluid)
                        }
                    }
                }
                Storage.Modes.ENERGY -> {
                    val (source, sink) = conduit.getEnergyStoragesOrNull(env.world)
                    if (source == null || sink == null || amounts.isEmpty()) return
                    moveEnergy(source, sink, amounts[0])
                }
                null -> {}
            }
        }
    }
}
