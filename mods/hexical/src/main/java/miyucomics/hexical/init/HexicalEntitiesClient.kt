package miyucomics.hexical.init

import miyucomics.hexical.feature.animated_scrolls.AnimatedPatternTooltip
import miyucomics.hexical.feature.animated_scrolls.AnimatedPatternTooltipComponent
import miyucomics.hexical.feature.animated_scrolls.AnimatedScrollRenderer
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
			event.registerEntityRenderer(HexicalEntities.ANIMATED_SCROLL_ENTITY, ::AnimatedScrollRenderer)
			HexicalBlocksClient.registerRenderers(event)
		}
		modBus.addListener(HexicalRenderLayers::registerShaders)
		modBus.addListener { event: net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent ->
			event.register(AnimatedPatternTooltip::class.java, ::AnimatedPatternTooltipComponent)
		}
	}
}