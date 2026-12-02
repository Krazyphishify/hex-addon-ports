package miyucomics.hexical.init

import miyucomics.hexical.feature.magic_missile.MagicMissileRenderer
import miyucomics.hexical.feature.specklike.MeshRenderer
import miyucomics.hexical.feature.specklike.SpeckRenderer
import miyucomics.hexical.feature.specklike.StrandRenderer
import miyucomics.hexical.feature.spike.SpikeRenderer
import miyucomics.hexical.init.HexicalEntities.MAGIC_MISSILE_ENTITY
import miyucomics.hexical.init.HexicalEntities.MESH_ENTITY
import miyucomics.hexical.init.HexicalEntities.SPECK_ENTITY
import miyucomics.hexical.init.HexicalEntities.SPIKE_ENTITY
import miyucomics.hexical.init.HexicalEntities.STRAND_ENTITY

object HexicalEntitiesClient {
	fun clientInit(modBus: net.neoforged.bus.api.IEventBus) {
		modBus.addListener { event: net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers ->
			event.registerEntityRenderer(MAGIC_MISSILE_ENTITY, ::MagicMissileRenderer)
			event.registerEntityRenderer(SPIKE_ENTITY, ::SpikeRenderer)
			event.registerEntityRenderer(SPECK_ENTITY, ::SpeckRenderer)
			event.registerEntityRenderer(STRAND_ENTITY, ::StrandRenderer)
			event.registerEntityRenderer(MESH_ENTITY, ::MeshRenderer)
			HexicalBlocksClient.registerRenderers(event)
		}
		modBus.addListener(HexicalRenderLayers::registerShaders)
	}
}