package miyucomics.hexical.feature.curio

import dev.kosmx.playerAnim.api.layered.ModifierLayer
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationAccess
import miyucomics.hexical.feature.curio.curios.HandbellCurio
import miyucomics.hexical.misc.InitHook
import miyucomics.hexical.HexicalMain
import miyucomics.hexical.init.HexicalHooksClient
import net.neoforged.neoforge.client.event.ModelEvent
import miyucomics.hexical.neoforge.fabric.ClientPlayNetworking
import net.minecraft.client.player.AbstractClientPlayer
import net.minecraft.client.resources.model.ModelResourceLocation

object HandbellCurioItemModel : InitHook() {
	// NeoForge 1.21.1 port: the held model is an extra standalone model (Fabric added it via ModelLoadingPlugin)
	@JvmField val heldHandbellModel: ModelResourceLocation = ModelResourceLocation.standalone(HexicalMain.id("item/held_curio_handbell"))
	@JvmField val handbellModel: ModelResourceLocation = ModelResourceLocation.inventory(HexicalMain.id("curio_handbell"))

	override fun init() {
		HexicalHooksClient.modBus.addListener { event: ModelEvent.RegisterAdditional -> event.register(heldHandbellModel) }

		ClientPlayNetworking.registerGlobalReceiver(HandbellCurio.CHANNEL) { client, _, buf, _ ->
			val player = client.level!!.getPlayerByUUID(buf.readUUID()) ?: return@registerGlobalReceiver
			val handbellAnimation = (PlayerAnimationAccess.getPlayerAssociatedData(player as AbstractClientPlayer).get(HandbellCurio.CHANNEL) as ModifierLayer<HandbellCurioPlayerModel>).animation
			handbellAnimation!!.shakingBellTimer = 10
		}
	}
}