package miyucomics.hexical.mixin;

import at.petrak.hexcasting.api.casting.eval.CastingEnvironment;
import at.petrak.hexcasting.api.casting.eval.env.PlayerBasedCastEnv;
import at.petrak.hexcasting.api.casting.eval.sideeffects.OperatorSideEffect;
import miyucomics.hexical.feature.media_log.MediaLogField;
import miyucomics.hexical.feature.media_log.MediaLogFieldKt;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import miyucomics.hexical.feature.periwinkle.WooleyedEffectRegister;
import miyucomics.hexical.init.HexicalItems;
import net.minecraft.world.entity.EquipmentSlot;

// Restored with the Media Log (removed upstream in 1a6ab8b5b): records the mishap message for the caster's log.
@Mixin(value = PlayerBasedCastEnv.class, remap = false)
public class PlayerBasedCastEnvMixin {
	@Shadow @Final protected ServerPlayer caster;

	@Inject(method = "sendMishapMsgToPlayer", at = @At("HEAD"))
	private void captureMishap(OperatorSideEffect.DoMishap mishap, CallbackInfo ci) {
		CastingEnvironment env = (CastingEnvironment) (Object) this;
		Component message = mishap.getMishap().errorMessageWithName(env, mishap.getErrorCtx());
		if (message != null && MediaLogField.isEnvCompatible(env))
			MediaLogFieldKt.getMediaLog(caster).saveMishap(message);
	}

	// Restored with Wooleyed (removed upstream in 5eec07080): wearing a Lei or having Wooleyed stops overcasting.
	@Inject(method = "canOvercast", at = @At("HEAD"), cancellable = true)
	private void canOvercast(CallbackInfoReturnable<Boolean> cir) {
		if (this.caster.getItemBySlot(EquipmentSlot.HEAD).is(HexicalItems.LEI) || this.caster.hasEffect(WooleyedEffectRegister.WOOLEYED))
			cir.setReturnValue(false);
	}
}
