package miyucomics.hexical.feature.sentinel_bed

import miyucomics.hexical.HexicalMain
import miyucomics.hexical.init.HexicalBlocks
import miyucomics.hexical.misc.InitHook
import miyucomics.hexical.neoforge.HexicalRegistrar
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.world.entity.ai.village.poi.PoiType
import net.minecraft.resources.ResourceKey
import net.minecraft.core.registries.Registries
import net.minecraft.server.level.ServerLevel
import net.minecraft.core.BlockPos

object SentinelBedPoi : InitHook() {
	private val SENTINEL_BED_POI_KEY = ResourceKey.create(Registries.POINT_OF_INTEREST_TYPE, HexicalMain.id("sentinel_bed"))

	override fun init() {
		// NeoForge 1.21.1 port: was Fabric's PointOfInterestHelper; NeoForge maps the block states when the type is registered
		HexicalRegistrar.register(BuiltInRegistries.POINT_OF_INTEREST_TYPE, HexicalMain.id("sentinel_bed"), PoiType(HexicalBlocks.SENTINEL_BED_BLOCK.stateDefinition.possibleStates.toSet(), 0, 1))
	}

	fun isSentinelBed(world: ServerLevel, centerPos: BlockPos): Boolean {
		return world.poiManager.getType(centerPos).filter { it.`is`(SENTINEL_BED_POI_KEY) }.isPresent
	}
}