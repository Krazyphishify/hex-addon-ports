package miyucomics.hexical.feature.charming

import at.petrak.hexcasting.api.utils.TreeList
import at.petrak.hexcasting.api.casting.asActionResult
import at.petrak.hexcasting.api.casting.eval.vm.CastingImage
import at.petrak.hexcasting.api.casting.eval.vm.CastingVM
import miyucomics.hexical.HexicalMain
import miyucomics.hexical.feature.curio.CurioItem
import miyucomics.hexical.misc.InitHook
import miyucomics.hexical.neoforge.fabric.ServerPlayNetworking
import net.minecraft.world.InteractionHand
import net.minecraft.resources.ResourceLocation
import kotlin.enums.enumEntries

object ServerCharmedUseReceiver : InitHook() {
	@JvmField
	val CHARMED_ITEM_USE_CHANNEL: ResourceLocation = HexicalMain.id("charmed_item")

	override fun init() {
		ServerPlayNetworking.registerGlobalReceiver(CHARMED_ITEM_USE_CHANNEL) { server, player, _, buf, _ ->
			val inputMethod = buf.readInt()
			val hand = enumEntries<InteractionHand>()[buf.readInt()]
			val stack = player.getItemInHand(hand)
			server.execute {
				val vm = CastingVM(CastingImage().copy(stack = TreeList.from(inputMethod.asActionResult)), CharmCastEnv(player, hand, stack))
				vm.queueExecuteAndWrapIotas(CharmUtilities.getHex(stack, player.serverLevel()), player.serverLevel())
				if (stack.item is CurioItem)
					(stack.item as CurioItem).postCharmCast(player, stack, hand, player.serverLevel(), vm.image.stack)
			}
		}
	}
}