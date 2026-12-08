package miyucomics.overevaluate.mixin;

import at.petrak.hexcasting.api.casting.eval.CastResult;
import at.petrak.hexcasting.api.casting.eval.ExecutionClientView;
import at.petrak.hexcasting.api.casting.eval.vm.CastingVM;
import at.petrak.hexcasting.api.casting.eval.vm.SpellContinuation;
import at.petrak.hexcasting.api.casting.iota.Iota;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import miyucomics.overevaluate.actions.modifiers.OpKeepArguments;
import miyucomics.overevaluate.frames.AthenaFrame;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(value = CastingVM.class, remap = false)
public class CastingVMMixin {
	@WrapMethod(method = "executeInner")
	private CastResult onMishapCatch(Iota iota, ServerLevel world, SpellContinuation continuation, Operation<CastResult> original) {
		return AthenaFrame.handleAthena(iota, (CastingVM) (Object) this, world, continuation, original);
	}

	// Same point as before (just before postExecution). The image is now immutable, so the updated
	// image is written back to the VM instead of editing userData in place.
	@Inject(method = "queueExecuteAndWrapIotas", at = @At(value = "INVOKE", target = "Lat/petrak/hexcasting/api/casting/eval/CastingEnvironment;postExecution(Lat/petrak/hexcasting/api/casting/eval/CastResult;)V"))
	private void decrementPondering(List<? extends Iota> iotas, ServerLevel world, CallbackInfoReturnable<ExecutionClientView> cir) {
		CastingVM vm = (CastingVM) (Object) this;
		vm.setImage(OpKeepArguments.tickPondering(vm.getImage()));
	}
}
