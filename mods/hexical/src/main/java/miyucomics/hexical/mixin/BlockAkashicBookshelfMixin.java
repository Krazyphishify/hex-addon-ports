package miyucomics.hexical.mixin;

import miyucomics.hexical.neoforge.IotaNbt;
import at.petrak.hexcasting.api.casting.iota.IotaType;
import at.petrak.hexcasting.common.blocks.akashic.BlockAkashicBookshelf;
import at.petrak.hexcasting.common.blocks.akashic.BlockEntityAkashicBookshelf;
import miyucomics.hexical.init.HexicalSounds;
import miyucomics.hexical.misc.CastingUtils;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.entity.player.Player;
import at.petrak.hexcasting.api.casting.iota.Iota;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import static net.minecraft.sounds.SoundSource.BLOCKS;

@Mixin(BlockAkashicBookshelf.class)
public class BlockAkashicBookshelfMixin {
	// NeoForge 1.21.1 port: Hex 0.12 routes useItemOn/useWithoutItem through this "use" helper, which has upstream's old onUse signature
	@Inject(method = "use", at = @At("TAIL"))
	private void copyIota(BlockState pState, Level pLevel, BlockPos pPos, Player pPlayer, InteractionHand pHand, BlockHitResult pHit, CallbackInfoReturnable<InteractionResult> cir) {
		if (pLevel.isClientSide || pPlayer.isShiftKeyDown() || pHand == InteractionHand.OFF_HAND || !pPlayer.getMainHandItem().isEmpty())
			return;

		BlockEntity shelf = pLevel.getBlockEntity(pPos);
		if (!(shelf instanceof BlockEntityAkashicBookshelf))
			return;

		Iota iota = ((BlockEntityAkashicBookshelf) shelf).getIota();
		if (iota == null)
			return;

		CastingUtils.giveIota((ServerPlayer) pPlayer, iota);
		pLevel.playSound(null, pPos, HexicalSounds.SUDDEN_REALIZATION, BLOCKS, 1f, 1f);
		pPlayer.swing(pHand, true);
	}
}