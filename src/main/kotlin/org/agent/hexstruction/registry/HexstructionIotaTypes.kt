package org.agent.hexstruction.registry

import at.petrak.hexcasting.api.casting.iota.IotaType
import net.minecraft.resources.ResourceLocation
import org.agent.hexstruction.Hexstruction
import org.agent.hexstruction.StructureIota

object HexstructionIotaTypes {
    fun init(sink: (ResourceLocation, IotaType<*>) -> Unit) {
        sink(Hexstruction.id("structure"), StructureIota.TYPE)
    }
}
