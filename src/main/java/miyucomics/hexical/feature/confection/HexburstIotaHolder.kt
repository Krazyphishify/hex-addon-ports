package miyucomics.hexical.feature.confection

import at.petrak.hexcasting.api.addldata.ADIotaHolder
import at.petrak.hexcasting.api.casting.iota.Iota
import miyucomics.hexical.neoforge.IotaNbt
import miyucomics.hexical.neoforge.StackNbt
import net.minecraft.world.item.ItemStack

// NeoForge 1.21.1 port: was a Cardinal Components item iota holder; now exposed through Hex's IOTA item capability.
class HexburstIotaHolder(val hexburst: ItemStack) : ADIotaHolder {
	override fun writeable() = false
	override fun writeIota(iota: Iota?, simulate: Boolean) = false
	override fun readIota(): Iota {
		val iota = IotaNbt.deserialize(StackNbt.getCompound(hexburst, "iota"))
		hexburst.grow(-1)
		return iota
	}
}
