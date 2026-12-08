package miyucomics.hexical.feature.specklike

import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityDimensions
import net.minecraft.world.entity.Pose
import net.minecraft.world.entity.EntityType
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket
import net.minecraft.world.level.Level

abstract class BaseSpecklike(entityType: EntityType<out BaseSpecklike>, world: Level) : Entity(entityType, world) {
	private var lifespan = -1

	var clientSize = 1f
	var clientRoll = 0f

	override fun tick() {
		if (lifespan != -1)
			lifespan--
		if (lifespan == 0)
			discard()
		super.tick()
	}

	override fun readAdditionalSaveData(nbt: CompoundTag) {
		entityData.set(rollDataTracker, nbt.getFloat("roll"))
		entityData.set(sizeDataTracker, nbt.getFloat("size"))
		this.lifespan = nbt.getInt("lifespan")
	}

	override fun addAdditionalSaveData(nbt: CompoundTag) {
		nbt.putFloat("roll", entityData.get(rollDataTracker))
		nbt.putFloat("size", entityData.get(sizeDataTracker))
		nbt.putInt("lifespan", lifespan)
	}

	fun setLifespan(lifespan: Int) {
		this.lifespan = lifespan
	}

	fun setSize(size: Float) = entityData.set(sizeDataTracker, size)
	fun setRoll(rotation: Float) = entityData.set(rollDataTracker, rotation)

	override fun defineSynchedData(builder: SynchedEntityData.Builder) {
		builder.define(rollDataTracker, 0f)
		builder.define(sizeDataTracker, 1f)
	}

	override fun onSyncedDataUpdated(data: EntityDataAccessor<*>) {
		when (data) {
			sizeDataTracker -> this.clientSize = entityData.get(sizeDataTracker)
			rollDataTracker -> this.clientRoll = entityData.get(rollDataTracker)
		}
	}

	companion object {
		private val sizeDataTracker: EntityDataAccessor<Float> = SynchedEntityData.defineId(BaseSpecklike::class.java, EntityDataSerializers.FLOAT)
		private val rollDataTracker: EntityDataAccessor<Float> = SynchedEntityData.defineId(BaseSpecklike::class.java, EntityDataSerializers.FLOAT)
	}
}