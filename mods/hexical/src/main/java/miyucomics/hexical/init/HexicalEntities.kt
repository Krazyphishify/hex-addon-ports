package miyucomics.hexical.init

import miyucomics.hexical.feature.animated_scrolls.AnimatedScrollEntity
import miyucomics.hexical.HexicalMain
import miyucomics.hexical.feature.magic_missile.MagicMissileEntity
import miyucomics.hexical.feature.specklike.mesh.MeshEntity
import miyucomics.hexical.feature.specklike.speck.SpeckEntity
import miyucomics.hexical.feature.specklike.strand.StrandEntity
import miyucomics.hexical.feature.spike.SpikeEntity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.MobCategory
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.Registry

object HexicalEntities {
	val MAGIC_MISSILE_ENTITY: EntityType<MagicMissileEntity> = EntityType.Builder.of(::MagicMissileEntity, MobCategory.MISC).sized(0.5f, 0.5f).clientTrackingRange(4).updateInterval(20).build(HexicalMain.MOD_ID + ":magic_missile")
	val SPIKE_ENTITY: EntityType<SpikeEntity> = EntityType.Builder.of(::SpikeEntity, MobCategory.MISC).sized(1f, 1f).eyeHeight(0.5f).clientTrackingRange(10).updateInterval(1).build(HexicalMain.MOD_ID + ":spike")
	val SPECK_ENTITY: EntityType<SpeckEntity> = EntityType.Builder.of(::SpeckEntity, MobCategory.MISC).sized(0.5f, 0.5f).eyeHeight(0.25f).clientTrackingRange(32).updateInterval(1).build(HexicalMain.MOD_ID + ":speck")
	val STRAND_ENTITY: EntityType<StrandEntity> = EntityType.Builder.of(::StrandEntity, MobCategory.MISC).sized(0.5f, 0.5f).eyeHeight(0.25f).clientTrackingRange(32).updateInterval(1).build(HexicalMain.MOD_ID + ":strand")
	val MESH_ENTITY: EntityType<MeshEntity> = EntityType.Builder.of(::MeshEntity, MobCategory.MISC).sized(0.5f, 0.5f).eyeHeight(0.25f).clientTrackingRange(32).updateInterval(1).build(HexicalMain.MOD_ID + ":mesh")
	val ANIMATED_SCROLL_ENTITY: EntityType<AnimatedScrollEntity> = EntityType.Builder.of(::AnimatedScrollEntity, MobCategory.MISC).sized(0.5f, 0.5f).clientTrackingRange(10).updateInterval(Int.MAX_VALUE).build(HexicalMain.MOD_ID + ":animated_scroll")

	fun init() {
		miyucomics.hexical.neoforge.HexicalRegistrar.register(BuiltInRegistries.ENTITY_TYPE, HexicalMain.id("magic_missile"), MAGIC_MISSILE_ENTITY)
		miyucomics.hexical.neoforge.HexicalRegistrar.register(BuiltInRegistries.ENTITY_TYPE, HexicalMain.id("spike"), SPIKE_ENTITY)
		miyucomics.hexical.neoforge.HexicalRegistrar.register(BuiltInRegistries.ENTITY_TYPE, HexicalMain.id("speck"), SPECK_ENTITY)
		miyucomics.hexical.neoforge.HexicalRegistrar.register(BuiltInRegistries.ENTITY_TYPE, HexicalMain.id("strand"), STRAND_ENTITY)
		miyucomics.hexical.neoforge.HexicalRegistrar.register(BuiltInRegistries.ENTITY_TYPE, HexicalMain.id("mesh"), MESH_ENTITY)
		miyucomics.hexical.neoforge.HexicalRegistrar.register(BuiltInRegistries.ENTITY_TYPE, HexicalMain.id("animated_scroll"), ANIMATED_SCROLL_ENTITY)
	}
}