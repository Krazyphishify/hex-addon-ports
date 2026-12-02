package miyucomics.hexical.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import miyucomics.hexical.feature.redstone_pin.RedstonePinManager;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.SignalGetter;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(SignalGetter.class)
public interface RedstoneViewMixin {
	@WrapMethod(method = "hasNeighborSignal")
	private boolean addRedstonePower(BlockPos pos, Operation<Boolean> original) {
		if (!(this instanceof ServerLevel world))
			return original.call(pos);
		return original.call(pos) || RedstonePinManager.hasMagicalPower(world, pos);
	}

	@WrapMethod(method = "getBestNeighborSignal")
	private int addStrongPower(BlockPos pos, Operation<Integer> original) {
		if (!(this instanceof ServerLevel world))
			return original.call(pos);
		if (!RedstonePinManager.hasMagicalPower(world, pos))
			return original.call(pos);
		return RedstonePinManager.getMagicalPower(world, pos);
	}
}