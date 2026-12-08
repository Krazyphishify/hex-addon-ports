package dev.kineticcat.hexportation.casting.actions

import at.petrak.hexcasting.api.casting.castables.ConstMediaAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.getBlockPos
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.misc.MediaConstants
import dev.kineticcat.hexportation.api.casting.iota.ConduitIota
import net.minecraft.core.Direction

object OpMakeConduit : ConstMediaAction {
    override val argc: Int = 4
    override val mediaCost: Long = MediaConstants.QUENCHED_BLOCK_UNIT * 3
    override fun execute(args: List<Iota>, env: CastingEnvironment): List<Iota> {
        val source = args.getBlockPos(0, argc)
        val sourcedirvec = args.getBlockPos(1, argc)
        val sourcedir = Direction.fromDelta(sourcedirvec.x, sourcedirvec.y, sourcedirvec.z)
        val sink = args.getBlockPos(2, argc)
        val sinkdirvec = args.getBlockPos(3, argc)
        val sinkdir = Direction.fromDelta(sinkdirvec.x, sinkdirvec.y, sinkdirvec.z)
        env.assertPosInRange(source)
        env.assertPosInRange(sink)
        // upstream passed a possibly-null direction through (a vector that isn't a unit axis), which
        // broke saving the conduit; such vectors are now an invalid-iota mishap
        if (sourcedir == null) throw at.petrak.hexcasting.api.casting.mishaps.MishapInvalidIota.of(args[1], 2, "unit_vector")
        if (sinkdir == null) throw at.petrak.hexcasting.api.casting.mishaps.MishapInvalidIota.of(args[3], 0, "unit_vector")
        return ConduitIota(source, sourcedir, sink, sinkdir).asActionResult()
    }
}
