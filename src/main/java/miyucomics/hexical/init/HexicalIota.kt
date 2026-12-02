package miyucomics.hexical.init

import at.petrak.hexcasting.common.lib.hex.HexIotaTypes
import miyucomics.hexical.HexicalMain
import miyucomics.hexical.feature.dyeing.DyeIota
import miyucomics.hexical.feature.pigment.PigmentIota
import net.minecraft.core.Registry

object HexicalIota {
	fun init() {
		miyucomics.hexical.neoforge.HexicalRegistrar.register(HexIotaTypes.REGISTRY, HexicalMain.id("dye"), DyeIota.TYPE)
		miyucomics.hexical.neoforge.HexicalRegistrar.register(HexIotaTypes.REGISTRY, HexicalMain.id("pigment"), PigmentIota.TYPE)
	}
}