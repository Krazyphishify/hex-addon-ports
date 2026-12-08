package dev.kineticcat.hexportation.casting.actions

import at.petrak.hexcasting.api.casting.RenderedSpell
import at.petrak.hexcasting.api.casting.castables.SpellAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.eval.env.CircleCastEnv
import at.petrak.hexcasting.api.casting.getPositiveInt
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.mishaps.MishapInvalidIota
import dev.kineticcat.hexportation.api.Storage
import dev.kineticcat.hexportation.api.getConduit

object OpSendThing : SpellAction {
    override val argc = 2
    override fun execute(args: List<Iota>, env: CastingEnvironment): SpellAction.Result {
        val conduit = args.getConduit(0, argc)
        val amt = args.getPositiveInt(1, argc).toLong()
        val storage = Storage(conduit, env.world)
        storage.mode ?: throw MishapInvalidIota.of(args[0], 1, "invalid_conduit")
        return SpellAction.Result(
            Spell(storage, amt),
            if (env is CircleCastEnv) 0 else storage.cost(amt) ?: 0,
            listOf(sourceSpray(conduit), sinkSpray(conduit))
        )
    }

    private data class Spell(val storage: Storage, val amt: Long) : RenderedSpell {
        override fun cast(env: CastingEnvironment) {
            storage.move(amt)
        }
    }
}
