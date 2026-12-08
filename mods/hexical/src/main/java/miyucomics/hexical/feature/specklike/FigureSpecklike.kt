package miyucomics.hexical.feature.specklike

import miyucomics.hexical.neoforge.IotaNbt
import at.petrak.hexcasting.api.pigment.FrozenPigment
import at.petrak.hexcasting.api.utils.putCompound
import net.minecraft.world.entity.EntityType
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.nbt.CompoundTag
import net.minecraft.world.level.Level

// Specks that do not render text or blocks or entities, and instead just render lines, polygons, etc...
// Comes with utilities like thickness, storing and automatic compatibility with pigments and the pigment splashing pattern
// Also comes with an NBT compound data tracker for storing information and a utility method to update client-sided caches
abstract class FigureSpecklike(entityType: EntityType<out FigureSpecklike>, world: Level) : BaseSpecklike(entityType, world) {
	var clientPigment: FrozenPigment = FrozenPigment.DEFAULT.get()
	var clientThickness = 1f

	fun setThickness(thickness: Float) = entityData.set(thicknessDataTracker, thickness)
	fun setPigment(pigment: FrozenPigment) = entityData.set(pigmentDataTracker, IotaNbt.serializePigment(pigment) as CompoundTag)

	override fun readAdditionalSaveData(nbt: CompoundTag) {
		super.readAdditionalSaveData(nbt)
		entityData.set(shapeDataTracker, nbt.getCompound("shape"))
		entityData.set(pigmentDataTracker, nbt.getCompound("pigment"))
		entityData.set(thicknessDataTracker, nbt.getFloat("thickness"))
	}

	override fun addAdditionalSaveData(nbt: CompoundTag) {
		super.addAdditionalSaveData(nbt)
		nbt.putCompound("shape", entityData.get(shapeDataTracker))
		nbt.putCompound("pigment", entityData.get(pigmentDataTracker))
		nbt.putFloat("thickness", entityData.get(thicknessDataTracker))
	}

	override fun defineSynchedData(builder: SynchedEntityData.Builder) {
		super.defineSynchedData(builder)
		builder.define(shapeDataTracker, CompoundTag())
		builder.define(pigmentDataTracker, CompoundTag())
		builder.define(thicknessDataTracker, 1f)
	}

	override fun onSyncedDataUpdated(data: EntityDataAccessor<*>) {
		when (data) {
			shapeDataTracker -> processShape(entityData.get(shapeDataTracker))
			pigmentDataTracker -> this.clientPigment = IotaNbt.deserializePigment(entityData.get(pigmentDataTracker))
			thicknessDataTracker -> this.clientThickness = entityData.get(thicknessDataTracker)
			else -> super.onSyncedDataUpdated(data)
		}
	}

	abstract fun processShape(shape: CompoundTag)

	companion object {
		val shapeDataTracker: EntityDataAccessor<CompoundTag> = SynchedEntityData.defineId(FigureSpecklike::class.java, EntityDataSerializers.COMPOUND_TAG)
		private val pigmentDataTracker: EntityDataAccessor<CompoundTag> = SynchedEntityData.defineId(FigureSpecklike::class.java, EntityDataSerializers.COMPOUND_TAG)
		private val thicknessDataTracker: EntityDataAccessor<Float> = SynchedEntityData.defineId(FigureSpecklike::class.java, EntityDataSerializers.FLOAT)
	}
}