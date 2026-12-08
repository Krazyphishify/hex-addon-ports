package miyucomics.hexical.feature.specklike.speck

import miyucomics.hexical.feature.specklike.BaseSpecklike
import miyucomics.hexical.init.HexicalEntities
import net.minecraft.world.entity.EntityType
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.chat.Component
import net.minecraft.world.level.Level

class SpeckEntity(entityType: EntityType<out SpeckEntity>, world: Level) : BaseSpecklike(entityType, world) {
	constructor(world: Level) : this(HexicalEntities.SPECK_ENTITY, world)

	override fun readAdditionalSaveData(nbt: CompoundTag) {
		super.readAdditionalSaveData(nbt)
		// port: a speck saved or summoned without text keeps its default instead of failing to load
		if (nbt.contains("text"))
			Component.Serializer.fromJson(nbt.getString("text"), level().registryAccess())?.let { entityData.set(textDataTracker, it) }
	}

	override fun addAdditionalSaveData(nbt: CompoundTag) {
		super.addAdditionalSaveData(nbt)
		nbt.putString("text", Component.Serializer.toJson(entityData.get(textDataTracker), level().registryAccess()))
	}

	fun setText(text: Component) {
		entityData.set(textDataTracker, text)
	}

	override fun defineSynchedData(builder: SynchedEntityData.Builder) {
		super.defineSynchedData(builder)
		builder.define(textDataTracker, Component.empty())
	}

	companion object {
		val textDataTracker: EntityDataAccessor<Component> = SynchedEntityData.defineId(SpeckEntity::class.java, EntityDataSerializers.COMPONENT)
	}
}