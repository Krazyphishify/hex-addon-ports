package miyucomics.hexical.feature.specklike.mesh

import at.petrak.hexcasting.api.casting.iota.Vec3Iota
import at.petrak.hexcasting.api.utils.asFloat
import at.petrak.hexcasting.api.utils.putList
import miyucomics.hexical.feature.specklike.FigureSpecklike
import miyucomics.hexical.init.HexicalEntities
import net.minecraft.world.entity.EntityType
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.Tag
import net.minecraft.nbt.FloatTag
import net.minecraft.nbt.ListTag
import net.minecraft.world.phys.Vec3
import net.minecraft.world.level.Level
import org.joml.Vector3f

class MeshEntity(entityType: EntityType<out MeshEntity>, world: Level) : FigureSpecklike(entityType, world) {
	constructor(world: Level) : this(HexicalEntities.MESH_ENTITY, world)

	var clientVertices: MutableList<Vector3f> = mutableListOf()

	fun getShape(): List<Vec3Iota> {
		val list = entityData.get(shapeDataTracker).getList("shape", Tag.TAG_FLOAT.toInt()).iterator()
		val deserializedVertices = mutableListOf<Vec3Iota>()
		while (list.hasNext())
			deserializedVertices.add(Vec3Iota(Vec3(list.next().asFloat.toDouble(), list.next().asFloat.toDouble(), list.next().asFloat.toDouble())))
		return deserializedVertices
	}

	fun setShape(shape: List<Vector3f>) {
		val compound = CompoundTag()
		val list = ListTag()
		for (vertex in shape) {
			list.add(FloatTag.valueOf(vertex.x))
			list.add(FloatTag.valueOf(vertex.y))
			list.add(FloatTag.valueOf(vertex.z))
		}
		compound.putList("shape", list)
		this.entityData.set(shapeDataTracker, compound)
	}

	override fun processShape(shape: CompoundTag) {
		this.clientVertices.clear()
		val list = shape.getList("shape", Tag.TAG_FLOAT.toInt()).iterator()
		while (list.hasNext())
			clientVertices.add(Vector3f(list.next().asFloat, list.next().asFloat, list.next().asFloat))
	}
}