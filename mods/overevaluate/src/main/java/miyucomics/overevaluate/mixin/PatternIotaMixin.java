package miyucomics.overevaluate.mixin;

import at.petrak.hexcasting.api.casting.castables.Action;
import at.petrak.hexcasting.api.casting.castables.ConstMediaAction;
import at.petrak.hexcasting.api.casting.castables.SpellAction;
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment;
import at.petrak.hexcasting.api.casting.eval.OperationResult;
import at.petrak.hexcasting.api.casting.eval.vm.CastingImage;
import at.petrak.hexcasting.api.casting.eval.vm.SpellContinuation;
import at.petrak.hexcasting.api.casting.iota.PatternIota;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import miyucomics.overevaluate.actions.modifiers.OpKeepArguments;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// Replaces the Fabric version's ConstMediaActionMixin and SpellActionMixin. In Hex Casting 0.12 those
// operate() bodies are interface default methods with immutable stacks, so the "keep arguments"
// (pondering) behaviour is applied where PatternIota calls the action instead.
@Mixin(value = PatternIota.class, remap = false)
public class PatternIotaMixin {
	@WrapOperation(method = "lookupAndOperate", at = @At(value = "INVOKE", target = "Lat/petrak/hexcasting/api/casting/castables/Action;operate(Lat/petrak/hexcasting/api/casting/eval/CastingEnvironment;Lat/petrak/hexcasting/api/casting/eval/vm/CastingImage;Lat/petrak/hexcasting/api/casting/eval/vm/SpellContinuation;)Lat/petrak/hexcasting/api/casting/eval/OperationResult;"))
	private OperationResult dontEatArguments(Action action, CastingEnvironment env, CastingImage image, SpellContinuation continuation, Operation<OperationResult> original) {
		OperationResult result = original.call(action, env, image, continuation);
		if (!OpKeepArguments.shouldKeepArguments(image))
			return result;
		if (action instanceof ConstMediaAction constAction)
			return OpKeepArguments.keepArguments(image, result, constAction.getArgc());
		if (action instanceof SpellAction spellAction)
			return OpKeepArguments.keepArguments(image, result, spellAction.getArgc());
		return result;
	}
}
