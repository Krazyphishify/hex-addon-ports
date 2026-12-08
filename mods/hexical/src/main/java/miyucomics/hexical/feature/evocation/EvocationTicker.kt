package miyucomics.hexical.feature.evocation

import net.minecraft.core.particles.ColorParticleOption
import at.petrak.hexcasting.api.casting.eval.vm.CastingImage
import at.petrak.hexcasting.api.casting.eval.vm.CastingVM
import at.petrak.hexcasting.xplat.IXplatAbstractions
import miyucomics.hexical.feature.player_state.types.PlayerTicker
import miyucomics.hexical.init.HexicalAdvancements
import miyucomics.hexical.init.HexicalSounds
import miyucomics.hexical.misc.CastingUtils
import miyucomics.hexical.misc.HexSerialization
import net.minecraft.world.entity.player.Player
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.server.level.ServerPlayer
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundSource
import net.minecraft.world.InteractionHand
import net.minecraft.util.FastColor
import net.minecraft.util.Mth

class EvocationTicker : PlayerTicker {
	override fun tick(player: Player) {
		if (player.level().isClientSide && player.evocationActive) {
			val rot = player.visualRotationYInDegrees * (Math.PI.toFloat() / 180) + Mth.cos(player.tickCount.toFloat() * 0.6662f) * 0.25f
			val cos = Mth.cos(rot)
			val sin = Mth.sin(rot)
			val color = IXplatAbstractions.INSTANCE.getPigment(player).colorProvider.getColor((player.level().gameTime * 10).toFloat(), player.position())
			val r = FastColor.ARGB32.red(color) / 255f
			val g = FastColor.ARGB32.green(color) / 255f
			val b = FastColor.ARGB32.blue(color) / 255f
			player.level().addParticle(ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, r, g, b), player.x + cos.toDouble() * 0.6, player.y + 1.8, player.z + sin.toDouble() * 0.6, 0.0, 0.0, 0.0)
			player.level().addParticle(ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, r, g, b), player.x - cos.toDouble() * 0.6, player.y + 1.8, player.z - sin.toDouble() * 0.6, 0.0, 0.0, 0.0)
		}

		if (player.level().isClientSide)
			return

		if (player.evocationActive)
			player.evocationDuration -= 1

		if (player.evocationActive && player.evocationDuration == 0 && CastingUtils.isEnlightened(player as ServerPlayer)) {
			player.awardStat(HexicalAdvancements.EVOCATION_STATISTIC)
			player.evocationDuration = ServerEvocationManager.EVOKE_DURATION
			val hand = if(!player.getItemInHand(InteractionHand.MAIN_HAND).isEmpty && player.getItemInHand(InteractionHand.OFF_HAND).isEmpty){ InteractionHand.OFF_HAND } else { InteractionHand.MAIN_HAND }
			val vm = CastingVM(CastingImage(), EvocationCastEnv(player, hand))
			vm.queueExecuteAndWrapIotas(HexSerialization.deserializeHex(player.evocation, player.level() as ServerLevel), player.serverLevel())
			player.level().playSound(null, player.x, player.y, player.z, HexicalSounds.MAGIC_WOOSHES, SoundSource.PLAYERS, 1f, 1f)
		}
	}
}