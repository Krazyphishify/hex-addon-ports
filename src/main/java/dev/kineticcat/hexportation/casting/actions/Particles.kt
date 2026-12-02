package dev.kineticcat.hexportation.casting.actions

import at.petrak.hexcasting.api.casting.ParticleSpray
import dev.kineticcat.hexportation.api.Conduit
import dev.kineticcat.hexportation.api.add
import dev.kineticcat.hexportation.api.asVec3

// the particle sprays upstream repeated in each spell
fun sourceSpray(conduit: Conduit) = ParticleSpray(
	conduit.source.center.add(conduit.sourceDir.normal.asVec3().scale(.5)),
	conduit.sourceDir.normal.asVec3().scale(0.8),
	0.1, 0.3, 20
)

fun sinkSpray(conduit: Conduit) = ParticleSpray(
	conduit.sink.center.add(conduit.sinkDir.normal),
	conduit.sinkDir.normal.asVec3().scale(-0.8),
	0.1, 0.3, 20
)
