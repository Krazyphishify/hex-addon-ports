package miyucomics.hexical.mixin;

import at.petrak.hexcasting.api.casting.eval.ExecutionClientView;
import at.petrak.hexcasting.api.casting.eval.vm.CastingVM;
import at.petrak.hexcasting.api.casting.iota.Iota;
import miyucomics.hexical.feature.grimoire.GrimoireHandler;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment;
import at.petrak.hexcasting.api.casting.eval.sideeffects.OperatorSideEffect;
import miyucomics.hexical.feature.media_log.MediaLogField;
import miyucomics.hexical.feature.media_log.MediaLogFieldKt;
import net.minecraft.server.level.ServerPlayer;
import java.util.List;

@Mixin(value = CastingVM.class, priority = 100, remap = false)
public class CastingVMMixin {
	@Inject(method = "queueExecuteAndWrapIota", at = @At("HEAD"), cancellable = true)
	void expandGrimoire(Iota iota, ServerLevel world, CallbackInfoReturnable<ExecutionClientView> cir) {
		ExecutionClientView view = GrimoireHandler.handleGrimoire((CastingVM) (Object) this, iota, world);
		if (view != null)
			cir.setReturnValue(view);
	}

	// Restored with the Media Log (removed upstream in 1a6ab8b5b). Upstream injected at the DoMishap's performEffect
	// call; the image does not change between the start of performSideEffects and that call, so HEAD saves the
	// same stack without depending on the Kotlin loop's local variable.
	@Inject(method = "performSideEffects", at = @At("HEAD"))
	void captureStack(List<? extends OperatorSideEffect> sideEffects, CallbackInfo ci) {
		if (sideEffects.stream().noneMatch(effect -> effect instanceof OperatorSideEffect.DoMishap))
			return;
		CastingVM vm = (CastingVM) (Object) this;
		CastingEnvironment env = vm.getEnv();
		if (!MediaLogField.isEnvCompatible(env))
			return;
		//noinspection DataFlowIssue
		MediaLogFieldKt.getMediaLog((ServerPlayer) env.getCastingEntity()).saveStack(vm.getImage().getStack());
	}
}
