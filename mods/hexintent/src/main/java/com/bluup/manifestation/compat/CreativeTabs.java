package com.bluup.manifestation.compat;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** NeoForge 1.21.1 replacement for Fabric's ItemGroupEvents.modifyEntriesEvent. */
public final class CreativeTabs {
    private record Entry(ResourceKey<CreativeModeTab> tab, Consumer<CreativeModeTab.Output> action) {
    }

    private static final List<Entry> ENTRIES = new ArrayList<>();

    private CreativeTabs() {
    }

    public static void add(ResourceKey<CreativeModeTab> tab, Consumer<CreativeModeTab.Output> action) {
        ENTRIES.add(new Entry(tab, action));
    }

    public static void onBuild(BuildCreativeModeTabContentsEvent event) {
        for (var entry : ENTRIES) {
            if (entry.tab() == event.getTabKey()) {
                entry.action().accept(event);
            }
        }
    }
}
