package dev.megapack.lanisgambit;

import at.petrak.hexcasting.api.casting.castables.Action;
import at.petrak.hexcasting.api.casting.eval.CastResult;
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment;
import at.petrak.hexcasting.api.casting.eval.OperationResult;
import at.petrak.hexcasting.api.casting.eval.env.StaffCastEnv;
import at.petrak.hexcasting.api.casting.eval.sideeffects.OperatorSideEffect;
import at.petrak.hexcasting.api.casting.eval.vm.CastingImage;
import at.petrak.hexcasting.api.casting.eval.vm.CastingVM;
import at.petrak.hexcasting.api.casting.eval.vm.SpellContinuation;
import at.petrak.hexcasting.api.casting.iota.Iota;
import at.petrak.hexcasting.api.casting.iota.PatternIota;
import at.petrak.hexcasting.api.casting.math.HexDir;
import at.petrak.hexcasting.api.casting.math.HexPattern;
import at.petrak.hexcasting.api.casting.mishaps.Mishap;
import at.petrak.hexcasting.api.casting.mishaps.MishapBadCaster;
import at.petrak.hexcasting.api.casting.mishaps.MishapNotEnoughArgs;
import at.petrak.hexcasting.api.utils.TreeList;
import at.petrak.hexcasting.common.lib.hex.HexEvalSounds;
import at.petrak.hexcasting.xplat.IXplatAbstractions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;

import java.util.List;

/**
 * Lani's Gambit: [hex] → (nothing). Casts the hex as if from the caster's staff, on the staff's stack.
 * The op count and the image components (the ravenmind and anything else stored there) travel into
 * the staff cast and back out again, like Hexic does.
 *
 * A mishap inside the staff cast is passed back out to the outer cast (Hexic's default). When that
 * happens the staff's saved state is left as it was before the gambit.
 */
public class OpStaffcast implements Action {
	// Hermes' Gambit, run inside the staff's VM to evaluate the hex we put on its stack
	private static final HexPattern HERMES = HexPattern.fromAngleString("deaqq", HexDir.SOUTH_EAST);

	@Override
	public OperationResult operate(CastingEnvironment env, CastingImage image, SpellContinuation continuation) throws Mishap {
		TreeList<Iota> outerStack = image.getStack();
		if (outerStack.isEmpty())
			throw new MishapNotEnoughArgs(1, 0);
		if (!(env.getCastingEntity() instanceof ServerPlayer player))
			throw new MishapBadCaster();

		Iota hex = outerStack.last();
		TreeList<Iota> outerRest = outerStack.init();
		InteractionHand hand = env.getCastingHand();

		CastingImage savedStaff = IXplatAbstractions.INSTANCE.getStaffcastVM(player, hand).getImage();
		// the staff's stack with the hex on top, outside any parentheses, carrying the outer cast's op count and components
		CastingImage inner = savedStaff.copy(savedStaff.getStack().appended(hex), 0, TreeList.empty(),
			false, false, image.getOpsConsumed(), image.getComponents());

		CapturingStaffEnv staffEnv = new CapturingStaffEnv(player, hand);
		CastingVM vm = new CastingVM(inner, staffEnv);
		vm.queueExecuteAndWrapIota(new PatternIota(HERMES), player.serverLevel());
		CastingImage after = vm.getImage();

		if (staffEnv.mishap != null) {
			// leave the staff untouched and let the outer cast mishap
			throw staffEnv.mishap;
		}

		// save the staff's new stack, keeping the rest of its saved state
		IXplatAbstractions.INSTANCE.setStaffcastImage(player,
			savedStaff.copy(after.getStack(), savedStaff.getParenCount(), savedStaff.getParenthesized(),
				savedStaff.getEscapeNext(), savedStaff.getSimulateNext(), savedStaff.getOpsConsumed(), savedStaff.getComponents()));

		// the outer cast continues with the hex removed, and takes back the op count and components
		CastingImage result = image.copy(outerRest, image.getParenCount(), image.getParenthesized(),
			image.getEscapeNext(), image.getSimulateNext(), after.getOpsConsumed(), after.getComponents());
		return new OperationResult(result, List.of(), continuation, HexEvalSounds.HERMES.get());
	}

	/** The staff's casting environment, except mishaps are caught (and their chat message held back) so they can be passed out. */
	private static final class CapturingStaffEnv extends StaffCastEnv {
		Mishap mishap;

		CapturingStaffEnv(ServerPlayer player, InteractionHand hand) {
			super(player, hand);
		}

		@Override
		public void postExecution(CastResult result) {
			List<OperatorSideEffect> kept = new java.util.ArrayList<>();
			for (OperatorSideEffect effect : result.getSideEffects()) {
				if (effect instanceof OperatorSideEffect.DoMishap doMishap) {
					if (mishap == null) mishap = doMishap.getMishap();
				} else {
					kept.add(effect);
				}
			}
			super.postExecution(new CastResult(result.getCast(), result.getContinuation(), result.getNewData(),
				kept, result.getResolutionType(), result.getSound()));
		}
	}
}
