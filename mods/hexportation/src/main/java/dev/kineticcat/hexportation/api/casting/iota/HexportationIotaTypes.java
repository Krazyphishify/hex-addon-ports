package dev.kineticcat.hexportation.api.casting.iota;

import at.petrak.hexcasting.api.casting.iota.IotaType;
import dev.kineticcat.hexportation.Hexportation;
import net.minecraft.resources.ResourceLocation;

import java.util.function.BiConsumer;

public class HexportationIotaTypes {
    public static void init(BiConsumer<ResourceLocation, IotaType<?>> r) {
        r.accept(Hexportation.id("conduit"), ConduitIota.TYPE);
        r.accept(Hexportation.id("storageview"), StorageViewIota.TYPE);
    }
}
