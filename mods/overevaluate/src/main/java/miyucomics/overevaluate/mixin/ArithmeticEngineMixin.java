package miyucomics.overevaluate.mixin;

import at.petrak.hexcasting.api.casting.arithmetic.engine.ArithmeticEngine;
import at.petrak.hexcasting.api.casting.arithmetic.operator.Operator;
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment;
import at.petrak.hexcasting.api.casting.eval.OperationResult;
import at.petrak.hexcasting.api.casting.eval.vm.CastingImage;
import at.petrak.hexcasting.api.casting.eval.vm.SpellContinuation;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import miyucomics.overevaluate.actions.modifiers.OpKeepArguments;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// Keep arguments (pondering) for arithmetic operators. Unlike the 0.11 version, the kept arguments
// stay in their original order (0.11 put them back reversed, which swapped operands of e.g. subtraction).
@Mixin(value = ArithmeticEngine.class, remap = false)
public class ArithmeticEngineMixin {
	@WrapOperation(method = "run", at = @At(value = "INVOKE", target = "Lat/petrak/hexcasting/api/casting/arithmetic/operator/Operator;operate(Lat/petrak/hexcasting/api/casting/eval/CastingEnvironment;Lat/petrak/hexcasting/api/casting/eval/vm/CastingImage;Lat/petrak/hexcasting/api/casting/eval/vm/SpellContinuation;)Lat/petrak/hexcasting/api/casting/eval/OperationResult;"))
	private OperationResult dontEatArguments(Operator op, CastingEnvironment env, CastingImage image, SpellContinuation continuation, Operation<OperationResult> original) {
		OperationResult result = original.call(op, env, image, continuation);
		if (OpKeepArguments.shouldKeepArguments(image))
			return OpKeepArguments.keepArguments(image, result, op.arity);
		return result;
	}
}
