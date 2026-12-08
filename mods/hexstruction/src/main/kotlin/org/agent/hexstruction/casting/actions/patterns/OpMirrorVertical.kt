package org.agent.hexstruction.patterns

import at.petrak.hexcasting.api.casting.castables.ConstMediaAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.iota.Iota
import net.minecraft.world.level.block.Mirror
import net.minecraft.world.level.block.Rotation
import org.agent.hexstruction.getStructureIota

object OpMirrorVertical: ConstMediaAction {
    override val argc = 1

    override fun execute(args: List<Iota>, env: CastingEnvironment): List<Iota> {
        val structureIota = args.getStructureIota(0, argc).withSettings {
        verticalMirror = !verticalMirror
        }
        return listOf(structureIota)
    }
}