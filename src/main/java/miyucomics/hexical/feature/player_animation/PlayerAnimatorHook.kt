package miyucomics.hexical.feature.player_animation

import dev.kosmx.playerAnim.api.layered.ModifierLayer
import dev.kosmx.playerAnim.api.layered.modifier.MirrorModifier
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationAccess
import miyucomics.hexical.feature.curio.FluteCurioPlayerModel
import miyucomics.hexical.feature.curio.HandbellCurioPlayerModel
import miyucomics.hexical.feature.curio.curios.HandbellCurio
import miyucomics.hexical.feature.evocation.EvocationAnimation
import miyucomics.hexical.init.HexicalItems
import miyucomics.hexical.misc.InitHook
import net.minecraft.world.entity.HumanoidArm
import net.minecraft.world.InteractionHand

object PlayerAnimatorHook : InitHook() {
	override fun init() {
		PlayerAnimationAccess.REGISTER_ANIMATION_EVENT.register { player, stack ->
			stack.addAnimLayer(200, EvocationAnimation(player))

			stack.addAnimLayer(100, ModifierLayer(FluteCurioPlayerModel(player)).also {
				it.addModifierBefore(object : MirrorModifier() {
					override fun isEnabled() = (player.mainArm == HumanoidArm.LEFT) xor (player.getItemInHand(InteractionHand.OFF_HAND).`is`(HexicalItems.CURIO_FLUTE) && !player.getItemInHand(InteractionHand.MAIN_HAND).`is`(HexicalItems.CURIO_FLUTE))
				})
			})

			stack.addAnimLayer(100, ModifierLayer(HandbellCurioPlayerModel(player)).also {
				it.addModifierBefore(object : MirrorModifier() {
					override fun isEnabled() = (player.mainArm == HumanoidArm.LEFT) xor (player.getItemInHand(InteractionHand.OFF_HAND).`is`(HexicalItems.CURIO_HANDBELL) && !player.getItemInHand(InteractionHand.MAIN_HAND).`is`(HexicalItems.CURIO_HANDBELL))
				})
				PlayerAnimationAccess.getPlayerAssociatedData(player).set(HandbellCurio.CHANNEL, it)
			})
		}
	}
}