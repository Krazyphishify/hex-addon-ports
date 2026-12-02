package miyucomics.hexical.mixin;

import miyucomics.hexical.feature.spell_circle.HexicalImageComponents;

import at.petrak.hexcasting.api.casting.circles.CircleExecutionState;
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment;
import at.petrak.hexcasting.api.casting.eval.env.CircleCastEnv;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import miyucomics.hexical.feature.pedestal.PedestalBlockEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.core.BlockPos;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

@Mixin(value = CircleCastEnv.class, remap = false)
public abstract class CircleCastEnvMixin {
	@Shadow public abstract CircleExecutionState circleState();

	@WrapMethod(method = "getPrimaryStacks")
	public List<CastingEnvironment.HeldItemInfo> addHands(Operation<List<CastingEnvironment.HeldItemInfo>> original) {
		List<CastingEnvironment.HeldItemInfo> initial = new ArrayList<>(original.call());
		if (circleState().currentImage.getComponent(HexicalImageComponents.IMPETUS_HAND) != null) {
			PedestalBlockEntity pedestal = getPedestal();
			initial.add(new CastingEnvironment.HeldItemInfo(pedestal.getItem(0), InteractionHand.OFF_HAND));
		}
		return initial;
	}

	@Inject(method = "replaceItem", at = @At("HEAD"), cancellable = true)
	public void addHands(Predicate<ItemStack> stackOk, ItemStack replaceWith, @Nullable InteractionHand hand, CallbackInfoReturnable<Boolean> cir) {
		if (circleState().currentImage.getComponent(HexicalImageComponents.IMPETUS_HAND) != null) {
			PedestalBlockEntity pedestal = getPedestal();
			ItemStack heldStack = pedestal.getItem(0);
			if (stackOk.test(heldStack)) {
				pedestal.setItem(0, replaceWith);
				cir.setReturnValue(true);
			}
		}
	}

	@Unique
	private PedestalBlockEntity getPedestal() {
		// NeoForge 1.21.1 port: the pedestal position is a typed image component instead of userData["impetus_hand"]
		BlockPos position = circleState().currentImage.getComponent(HexicalImageComponents.IMPETUS_HAND);
		ServerLevel world = ((CastingEnvironment) (Object) this).getWorld();
		PedestalBlockEntity pedestal = (PedestalBlockEntity) world.getBlockEntity(position);
		assert pedestal != null;
		return pedestal;
	}
}