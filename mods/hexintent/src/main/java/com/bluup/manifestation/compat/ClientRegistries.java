package com.bluup.manifestation.compat;

import net.minecraft.client.Minecraft;
import net.minecraft.core.HolderLookup;
import org.jetbrains.annotations.Nullable;

/** Client-only half of {@link Registries}; only loaded on the physical client. */
final class ClientRegistries {
    private ClientRegistries() {
    }

    static @Nullable net.minecraft.core.RegistryAccess getAccess() {
        var mc = Minecraft.getInstance();
        if (mc.level != null) {
            return mc.level.registryAccess();
        }
        var conn = mc.getConnection();
        return conn != null ? conn.registryAccess() : null;
    }

    static @Nullable HolderLookup.Provider get() {
        var mc = Minecraft.getInstance();
        if (mc.level != null) {
            return mc.level.registryAccess();
        }
        var conn = mc.getConnection();
        return conn != null ? conn.registryAccess() : null;
    }
}
