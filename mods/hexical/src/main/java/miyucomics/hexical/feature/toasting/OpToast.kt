package miyucomics.hexical.feature.toasting

import miyucomics.hexical.neoforge.Net
import at.petrak.hexcasting.api.casting.RenderedSpell
import at.petrak.hexcasting.api.casting.castables.SpellAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.getPlayer
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.misc.MediaConstants
import miyucomics.hexical.HexicalMain
import miyucomics.hexical.neoforge.fabric.PacketByteBufs
import miyucomics.hexical.neoforge.fabric.ServerPlayNetworking
import net.minecraft.world.item.ItemStack
import net.minecraft.server.level.ServerPlayer
import net.minecraft.network.chat.Component
import ram.talia.moreiotas.api.getItemStack

object OpToast : SpellAction {
	override val argc = 4
	override fun execute(args: List<Iota>, env: CastingEnvironment): SpellAction.Result {
		val recipient = args.getPlayer(env.world, 0, argc)
		return SpellAction.Result(Spell(recipient, args[1].display(), args[2].display(), args.getItemStack(3, argc)), if (recipient == env.castingEntity) 0 else MediaConstants.SHARD_UNIT, listOf())
	}

	private data class Spell(val recipient: ServerPlayer, val title: Component, val description: Component, val stack: ItemStack) : RenderedSpell {
		override fun cast(env: CastingEnvironment) {
			ServerPlayNetworking.send(recipient, HexicalMain.id("toast"), PacketByteBufs.create().apply {
				Net.writeComponent(this, title)
				Net.writeComponent(this, description)
				Net.writeItemStack(this, stack)
			})
		}
	}
}