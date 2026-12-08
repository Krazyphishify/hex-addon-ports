package miyucomics.hexical.feature.curio

import miyucomics.hexical.misc.InitHook
import miyucomics.hexical.HexicalMain
import miyucomics.hexical.init.HexicalHooksClient
import net.neoforged.neoforge.client.event.ModelEvent
import net.minecraft.client.resources.model.ModelResourceLocation

object FluteCurioItemModel : InitHook() {
	// NeoForge 1.21.1 port: the held model is an extra standalone model (Fabric added it via ModelLoadingPlugin)
	@JvmField val heldFluteModel: ModelResourceLocation = ModelResourceLocation.standalone(HexicalMain.id("item/held_curio_flute"))
	@JvmField val fluteModel: ModelResourceLocation = ModelResourceLocation.inventory(HexicalMain.id("curio_flute"))

	override fun init() {
		HexicalHooksClient.modBus.addListener { event: ModelEvent.RegisterAdditional -> event.register(heldFluteModel) }
	}
}