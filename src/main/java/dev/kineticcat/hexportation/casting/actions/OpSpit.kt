package dev.kineticcat.hexportation.casting.actions

import at.petrak.hexcasting.api.casting.ParticleSpray
import at.petrak.hexcasting.api.casting.RenderedSpell
import at.petrak.hexcasting.api.casting.castables.SpellAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.eval.env.CircleCastEnv
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.mishaps.MishapInvalidIota
import dev.kineticcat.hexportation.api.OpenEndedStorage
import dev.kineticcat.hexportation.api.getConduit

object OpSpit : SpellAction {
    override val argc = 1
    override fun execute(args: List<Iota>, env: CastingEnvironment): SpellAction.Result {
        val conduit = args.getConduit(0, argc)
        val storage = OpenEndedStorage(conduit, env.world)
        storage.mode ?: throw MishapInvalidIota.of(args[0], 0, "invalid_conduit")
        return SpellAction.Result(
            Spell(storage),
            if (env is CircleCastEnv) 0 else storage.cost() ?: 0,
            listOf(sourceSpray(conduit), ParticleSpray.burst(conduit.sink.center, 0.1, 20))
        )
    }

    data class Spell(val storage: OpenEndedStorage) : RenderedSpell {
        override fun cast(env: CastingEnvironment) {
            storage.move()
        }
    }
}
