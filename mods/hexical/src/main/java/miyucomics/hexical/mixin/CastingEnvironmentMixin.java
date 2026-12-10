package miyucomics.hexical.mixin;

import miyucomics.hexical.feature.periwinkle.WooleyedEffectRegister;
import net.minecraft.world.effect.MobEffectInstance;

import at.petrak.hexcasting.api.casting.eval.CastingEnvironment;
import miyucomics.hexical.init.HexicalItems;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = CastingEnvironment.class, remap = false)
public abstract class CastingEnvironmentMixin {
	@Shadow public abstract @Nullable LivingEntity getCastingEntity();

	@Inject(method = "isEnlightened", at = @At("HEAD"), cancellable = true)
	private void canDoGreatSpells(CallbackInfoReturnable<Boolean> cir) {
		if (this.getCastingEntity() == null)
			return;
		if (this.getCastingEntity() instanceof Player player && player.getInventory().armor.get(3).is(HexicalItems.LEI))
			cir.setReturnValue(true);
		// Restored with Wooleyed (removed upstream in 5eec07080): a strong dose forbids great spells, a weak one allows them.
		MobEffectInstance wooleye = this.getCastingEntity().getEffect(WooleyedEffectRegister.WOOLEYED);
		if (wooleye != null)
			cir.setReturnValue(wooleye.getAmplifier() < 1);
	}
}