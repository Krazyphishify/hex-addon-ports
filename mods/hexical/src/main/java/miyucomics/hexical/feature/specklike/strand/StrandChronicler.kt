package miyucomics.hexical.feature.specklike.strand

import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.iota.IotaType
import at.petrak.hexcasting.api.casting.iota.ListIota
import at.petrak.hexcasting.api.casting.iota.Vec3Iota
import at.petrak.hexcasting.api.addldata.ADIotaHolder
import net.minecraft.nbt.CompoundTag
import net.minecraft.world.phys.Vec2
import kotlin.math.pow

class StrandChronicler(val strand: StrandEntity) : ADIotaHolder {
	override fun writeable() = true
	override fun readIota(): Iota = ListIota(strand.getShape())
	override fun writeIota(iota: Iota?, simulate: Boolean): Boolean {
		if (iota !is ListIota)
			return false
		if (iota.size() > 32)
			return false

		val points = iota.list.toList().map {
			if (it !is Vec3Iota)
				return false
			val vector = it.vec3
			if (vector.x.pow(2) + vector.y.pow(2) > 100)
				return false
			Vec2(vector.x.toFloat(), vector.y.toFloat())
		}

		if (!simulate)
			strand.setShape(points)

		return true
	}
}