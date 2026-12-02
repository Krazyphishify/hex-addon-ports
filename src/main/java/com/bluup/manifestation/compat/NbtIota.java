package com.bluup.manifestation.compat;

import net.minecraft.nbt.Tag;
import org.jetbrains.annotations.NotNull;

/** NeoForge 1.21.1 port: iotas that still describe themselves as NBT, see {@link NbtIotaType}. */
public interface NbtIota {
    @NotNull Tag serialize();
}
