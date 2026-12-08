package org.agent.hexstruction;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.storage.DimensionDataStorage;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Saved structures, by UUID, in the overworld's saved data ("hexstruction.dat"). */
public final class StructureManager extends SavedData {
    public Map<UUID, CompoundTag> structureRegistry = new HashMap<>();

    @Override
    public @NotNull CompoundTag save(@NotNull CompoundTag tag, HolderLookup.@NotNull Provider registries) {
        structureRegistry.forEach((uuid, nbt) -> tag.put(uuid.toString(), nbt));
        return tag;
    }

    private static StructureManager CreateFromNBT(CompoundTag tag, HolderLookup.Provider registries) {
        StructureManager structureManager = new StructureManager();
        tag.getAllKeys().forEach(key -> structureManager.structureRegistry.put(UUID.fromString(key), tag.getCompound(key)));
        return structureManager;
    }

    private static final SavedData.Factory<StructureManager> FACTORY = new SavedData.Factory<>(StructureManager::new, StructureManager::CreateFromNBT, null);

    private static StructureManager GetServerManager(MinecraftServer server) {
        DimensionDataStorage storage = server.overworld().getDataStorage();
        return storage.computeIfAbsent(FACTORY, Hexstruction.MODID);
    }

    public static UUID SaveStructure(Level world, CompoundTag structureNBT) {
        StructureManager structureManager = GetServerManager(world.getServer());
        UUID uuid = UUID.randomUUID();
        structureManager.structureRegistry.put(uuid, structureNBT);
        structureManager.setDirty();
        return uuid;
    }

    public static UUID SaveStructure(Level world, StructureTemplate structureTemplate) {
        return SaveStructure(world, structureTemplate.save(new CompoundTag()));
    }

    public static @Nullable CompoundTag GetStructure(Level world, UUID uuid) {
        return GetServerManager(world.getServer()).structureRegistry.get(uuid);
    }

    public static void RemoveStructure(Level world, UUID uuid) {
        StructureManager structureManager = GetServerManager(world.getServer());
        structureManager.structureRegistry.remove(uuid);
        structureManager.setDirty();
    }

    public static Boolean CheckStructureSaved(Level world, UUID uuid) {
        return CheckStructureSaved(world.getServer(), uuid);
    }

    /** Server-only; used where only the server is at hand (iota display and sync). */
    public static boolean CheckStructureSaved(@Nullable MinecraftServer server, UUID uuid) {
        return server != null && GetServerManager(server).structureRegistry.containsKey(uuid);
    }

    public static UUID[] GetAllStructure(Level world) {
        return GetServerManager(world.getServer()).structureRegistry.keySet().toArray(new UUID[0]);
    }
}
