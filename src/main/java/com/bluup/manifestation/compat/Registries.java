package com.bluup.manifestation.compat;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

/**
 * NeoForge 1.21.1 port helper. 1.20 serialised iotas, images and pigments to NBT with no registry context;
 * 1.21 codecs need registry access (e.g. for item stacks). This finds the best one available.
 */
public final class Registries {
    private static final ThreadLocal<HolderLookup.Provider> OVERRIDE = new ThreadLocal<>();

    private Registries() {
    }

    public static HolderLookup.Provider get() {
        var override = OVERRIDE.get();
        if (override != null) {
            return override;
        }
        var server = ServerLifecycleHooks.getCurrentServer();
        if (server != null) {
            return server.registryAccess();
        }
        if (FMLEnvironment.dist.isClient()) {
            var client = ClientRegistries.get();
            if (client != null) {
                return client;
            }
        }
        return RegistryAccess.fromRegistryOfRegistries(net.minecraft.core.registries.BuiltInRegistries.REGISTRY);
    }

    /** Like {@link #get()} but as a RegistryAccess, which network buffers need. */
    public static RegistryAccess access() {
        var server = ServerLifecycleHooks.getCurrentServer();
        if (server != null) {
            return server.registryAccess();
        }
        if (FMLEnvironment.dist.isClient()) {
            var client = ClientRegistries.getAccess();
            if (client != null) {
                return client;
            }
        }
        return RegistryAccess.fromRegistryOfRegistries(net.minecraft.core.registries.BuiltInRegistries.REGISTRY);
    }

    public static <T> T with(HolderLookup.Provider provider, java.util.function.Supplier<T> action) {
        var prev = OVERRIDE.get();
        OVERRIDE.set(provider);
        try {
            return action.get();
        } finally {
            OVERRIDE.set(prev);
        }
    }
}
