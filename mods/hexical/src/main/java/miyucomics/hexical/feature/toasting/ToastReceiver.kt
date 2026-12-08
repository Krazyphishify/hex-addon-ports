package miyucomics.hexical.feature.toasting

import miyucomics.hexical.neoforge.Net
import miyucomics.hexical.HexicalMain
import miyucomics.hexical.misc.InitHook
import miyucomics.hexical.neoforge.fabric.ClientPlayNetworking

object ToastReceiver : InitHook() {
	override fun init() {
		ClientPlayNetworking.registerGlobalReceiver(HexicalMain.id("toast")) { client, _, buf, _ ->
			val title = Net.readComponent(buf)
			val description = Net.readComponent(buf)
			val stack = Net.readItemStack(buf)
			client.execute {
				client.toasts.addToast(HexToast(title, description, stack))
			}
		}
	}
}