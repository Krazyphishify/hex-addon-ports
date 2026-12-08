package miyucomics.hexical.mixin;

import miyucomics.hexical.neoforge.StackNbt;

import at.petrak.hexcasting.api.casting.eval.CastingEnvironment;
import at.petrak.hexcasting.api.casting.iota.GarbageIota;
import at.petrak.hexcasting.api.casting.iota.Iota;
import at.petrak.hexcasting.api.casting.iota.Vec3Iota;
import at.petrak.hexcasting.api.casting.mishaps.MishapBadOffhandItem;
import at.petrak.hexcasting.common.casting.actions.rw.OpRead;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.sugar.Local;
import miyucomics.hexical.init.HexicalItems;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.Tag;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(value = OpRead.class, remap = false)
public class OpReadMixin {
	@WrapMethod(method = "execute")
	private List<Iota> readFromCompassCurio(List<Iota> args, CastingEnvironment env, Operation<List<Iota>> original) throws MishapBadOffhandItem {
		try {
			return original.call(args, env);
		} catch (Throwable exception) { // Java does not know how to handle Kotlin not needing to specify that it throws something, so we just need to be general and just use Throwable
			@SuppressWarnings("DataFlowIssue") CastingEnvironment.HeldItemInfo data = env.getHeldItemToOperateOn(
				item -> item.is(HexicalItems.CURIO_COMPASS)
					&& StackNbt.getTag(item) != null
					&& StackNbt.getTag(item).contains("needle", Tag.TAG_INT_ARRAY)
					&& StackNbt.getTag(item).getIntArray("needle").length >= 3
			);
			if (data == null)
				 throw MishapBadOffhandItem.of(null, "iota.read");

			LivingEntity caster = env.getCastingEntity();
			if (caster == null)
				return List.of(new GarbageIota());

			@SuppressWarnings("DataFlowIssue") int[] coordinates = StackNbt.getTag(data.stack()).getIntArray("needle");
			return List.of(new Vec3Iota(new Vec3(coordinates[0], coordinates[1], coordinates[2]).subtract(caster.getEyePosition()).normalize()));
		}
	}

	@Inject(method = "execute", at = @At(value = "INVOKE", target = "Lat/petrak/hexcasting/api/addldata/ADIotaHolder;readIota()Lat/petrak/hexcasting/api/casting/iota/Iota;"))
	private static void dontEatTwoHexbursts(List<? extends Iota> args, CastingEnvironment env, CallbackInfoReturnable<List<Iota>> cir, @Local(name = "handStack") ItemStack handStack) {
		if (handStack.is(HexicalItems.HEXBURST_ITEM))
			handStack.grow(1);
	}
}