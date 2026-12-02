package org.agent.hexstruction.registry

import at.petrak.hexcasting.api.casting.ActionRegistryEntry
import at.petrak.hexcasting.api.casting.math.HexDir
import at.petrak.hexcasting.api.casting.math.HexPattern
import net.minecraft.resources.ResourceLocation
import org.agent.hexstruction.Hexstruction
import org.agent.hexstruction.patterns.*

object HexstructionActions {
    fun init(sink: (ResourceLocation, ActionRegistryEntry) -> Unit) {
        sink(Hexstruction.id("save_structure"), ActionRegistryEntry(HexPattern.fromAngleString("dqeqdwdqeqd", HexDir.WEST), OpSaveStructure))
        sink(Hexstruction.id("load_structure"), ActionRegistryEntry(HexPattern.fromAngleString("aeqeawaeqea", HexDir.EAST), OpLoadStructure))
        sink(Hexstruction.id("display_structure"), ActionRegistryEntry(HexPattern.fromAngleString("aeqeawaeqeaqed", HexDir.EAST), OpDisplayStructure))
        sink(Hexstruction.id("mirror_left_right"), ActionRegistryEntry(HexPattern.fromAngleString("aeqeawaeqeaaewq", HexDir.EAST), OpMirrorLeftRight))
        sink(Hexstruction.id("mirror_front_back"), ActionRegistryEntry(HexPattern.fromAngleString("aeqeawaeqeaqqwe", HexDir.EAST), OpMirrorFrontBack))
        sink(Hexstruction.id("mirror_vertical"), ActionRegistryEntry(HexPattern.fromAngleString("eawaeqeawaeaw", HexDir.EAST), OpMirrorVertical))
        sink(Hexstruction.id("rotate_clockwise"), ActionRegistryEntry(HexPattern.fromAngleString("aeqeawaeqeaaede", HexDir.EAST), OpRotateClockwise))
        sink(Hexstruction.id("rotate_counterclockwise"), ActionRegistryEntry(HexPattern.fromAngleString("aeqeawaeqeaqqaq", HexDir.EAST), OpRotateCounterClockwise))
        sink(Hexstruction.id("rotate_clockwise_x"), ActionRegistryEntry(HexPattern.fromAngleString("aeqeawaeqeaeedd", HexDir.EAST), OpRotateClockwiseX))
        sink(Hexstruction.id("rotate_counterclockwise_x"), ActionRegistryEntry(HexPattern.fromAngleString("aeqeawaeqeadqaa", HexDir.EAST), OpRotateCounterClockwiseX))
        sink(Hexstruction.id("rotate_clockwise_z"), ActionRegistryEntry(HexPattern.fromAngleString("aeqeawaeqeaeed", HexDir.EAST), OpRotateClockwiseZ))
        sink(Hexstruction.id("rotate_counterclockwise_z"), ActionRegistryEntry(HexPattern.fromAngleString("aeqeawaeqeadqa", HexDir.EAST), OpRotateCounterClockwiseZ))
        sink(Hexstruction.id("bounding_box"), ActionRegistryEntry(HexPattern.fromAngleString("aeqeawaeqeaqqeqaqeq", HexDir.EAST), OpGetBoundingBox))
        sink(Hexstruction.id("transformations"), ActionRegistryEntry(HexPattern.fromAngleString("aeqeawaeqeaaee", HexDir.EAST), OpGetTransformations))
    }
}
