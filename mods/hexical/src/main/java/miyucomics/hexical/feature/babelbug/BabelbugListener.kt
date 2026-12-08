package miyucomics.hexical.feature.babelbug

import at.petrak.hexcasting.api.casting.eval.vm.CastingImage
import at.petrak.hexcasting.api.casting.eval.vm.CastingVM
import miyucomics.hexical.feature.item_cache.itemCache
import miyucomics.hexical.misc.InitHook
import miyucomics.hexpose.iotas.asActionResult
import at.petrak.hexcasting.api.utils.TreeList
import net.neoforged.neoforge.common.NeoForge
import net.neoforged.neoforge.event.ServerChatEvent
import net.minecraft.server.level.ServerPlayer
import net.minecraft.network.chat.Component
import net.minecraft.world.InteractionHand
import java.util.concurrent.CompletableFuture

object BabelbugListener : InitHook() {
	override fun init() {
		// NeoForge 1.21.1 port: Fabric's ServerMessageDecoratorEvent (content phase) becomes NeoForge's ServerChatEvent.
		// Upstream cancelled the message by returning null when the hex left an empty stack; here the event is cancelled.
		NeoForge.EVENT_BUS.addListener { event: ServerChatEvent ->
			val sender = event.player
			val babelbugProgram = sender.itemCache().babelbugProgram ?: return@addListener

			val contents = event.message.string
			val vm = CastingVM(CastingImage().copy(stack = TreeList.from(Component.literal(contents).asActionResult)), BabelbugCastEnv(sender, InteractionHand.MAIN_HAND))
			vm.queueExecuteAndWrapIotas(babelbugProgram, sender.serverLevel())

			val remainingStack = vm.image.stack
			if (remainingStack.isNotEmpty())
				event.message = remainingStack[remainingStack.lastIndex].display()
			else
				event.isCanceled = true
		}
	}
}