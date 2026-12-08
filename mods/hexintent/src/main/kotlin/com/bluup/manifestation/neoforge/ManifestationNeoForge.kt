package com.bluup.manifestation.neoforge

import at.petrak.hexcasting.common.lib.HexRegistries
import com.bluup.manifestation.Manifestation
import com.bluup.manifestation.client.ManifestationClient
import com.bluup.manifestation.compat.CreativeTabs
import com.bluup.manifestation.compat.Net
import com.bluup.manifestation.server.ManifestationServer
import com.bluup.manifestation.server.block.ManifestationBlocks
import com.bluup.manifestation.server.iota.ManifestationUiIotaTypes
import com.bluup.manifestation.server.item.ManifestationItems
import com.bluup.manifestation.server.recipe.ManifestationRecipes
import com.bluup.manifestation.server.splinter.ManifestationContinuationFrames
import net.minecraft.core.registries.Registries
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.IEventBus
import net.neoforged.fml.common.Mod
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent
import net.neoforged.neoforge.client.event.EntityRenderersEvent
import net.neoforged.neoforge.registries.RegisterEvent

/**
 * NeoForge entrypoint (replaces the Fabric ModInitializer). Upstream registered everything directly in
 * onInitialize; NeoForge only accepts registrations inside each registry's RegisterEvent.
 */
@Mod(Manifestation.MOD_ID)
class ManifestationNeoForge(modBus: IEventBus) {
    init {
        modBus.addListener { event: RegisterEvent ->
            when (event.registryKey) {
                Registries.BLOCK -> ManifestationBlocks.registerBlocks()
                Registries.ITEM -> {
                    ManifestationItems.register()
                    ManifestationBlocks.registerItems()
                }
                Registries.BLOCK_ENTITY_TYPE -> ManifestationBlocks.registerBlockEntities()
                Registries.RECIPE_SERIALIZER -> ManifestationRecipes.register()
                HexRegistries.IOTA_TYPE -> ManifestationUiIotaTypes.register()
                HexRegistries.CONTINUATION_TYPE -> ManifestationContinuationFrames.register()
                HexRegistries.ACTION -> ManifestationServer.registerActions()
            }
        }
        modBus.addListener(CreativeTabs::onBuild)
        modBus.addListener(Net::register)
        ManifestationServer.onInitialize()
    }
}

@Mod(Manifestation.MOD_ID, dist = [Dist.CLIENT])
class ManifestationNeoForgeClient(modBus: IEventBus) {
    init {
        modBus.addListener { event: FMLClientSetupEvent ->
            event.enqueueWork { ManifestationClient.onInitializeClient() }
        }
        modBus.addListener { _: EntityRenderersEvent.RegisterRenderers ->
            ManifestationClient.registerBlockEntityRenderers()
        }
    }
}
