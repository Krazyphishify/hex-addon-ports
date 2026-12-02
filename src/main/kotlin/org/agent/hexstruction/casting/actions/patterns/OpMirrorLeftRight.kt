package org.agent.hexstruction.patterns

import at.petrak.hexcasting.api.casting.castables.ConstMediaAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.iota.Iota
import net.minecraft.world.level.block.Mirror
import net.minecraft.world.level.block.Rotation
import org.agent.hexstruction.getStructureIota

object OpMirrorLeftRight : ConstMediaAction {
    override val argc = 1

    override fun execute(args: List<Iota>, env: CastingEnvironment): List<Iota> {
        val structureIota = args.getStructureIota(0, argc).withSettings {
        when (mirror) {
            Mirror.NONE -> mirror = Mirror.LEFT_RIGHT
            Mirror.LEFT_RIGHT -> mirror = Mirror.NONE
            Mirror.FRONT_BACK -> {
                mirror = Mirror.NONE
                rotation = Rotation.entries[((rotation.ordinal + 2) % 4)]
            }
        }
        }
        return listOf(structureIota)
    }
}