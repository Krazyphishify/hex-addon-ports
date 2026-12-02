package miyucomics.hexical.feature.specklike.speck

import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.iota.IotaType
import at.petrak.hexcasting.api.addldata.ADIotaHolder
import miyucomics.hexpose.iotas.DisplayIota
import net.minecraft.nbt.CompoundTag

class SpeckChronicler(val speck: SpeckEntity) : ADIotaHolder {
	override fun writeable() = true
	override fun readIota(): Iota = DisplayIota(speck.entityData.get(SpeckEntity.textDataTracker))
	override fun writeIota(iota: Iota?, simulate: Boolean): Boolean {
		if (iota == null)
			return false
		if (!simulate)
			speck.setText(iota.display())
		return true
	}
}