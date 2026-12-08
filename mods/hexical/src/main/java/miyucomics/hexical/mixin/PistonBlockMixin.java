package miyucomics.hexical.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import miyucomics.hexical.feature.redstone_pin.RedstonePinManager;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.SignalGetter;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(PistonBaseBlock.class)
public class PistonBlockMixin {
	@WrapMethod(method = "getNeighborSignal")
	private boolean addRedstonePower(SignalGetter world, BlockPos pos, Direction pistonFace, Operation<Boolean> original) {
		if (!(world instanceof ServerLevel))
			return original.call(world, pos, pistonFace);
		return original.call(world, pos, pistonFace) || RedstonePinManager.hasMagicalPower((ServerLevel) world, pos);
	}
}