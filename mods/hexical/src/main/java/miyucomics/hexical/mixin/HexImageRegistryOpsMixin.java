package miyucomics.hexical.mixin;

import at.petrak.hexcasting.api.casting.circles.CircleExecutionState;
import at.petrak.hexcasting.forge.xplat.ForgeXplatImpl;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import miyucomics.hexical.neoforge.Registries;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/*
 * Workaround for a Hex Casting 0.12.0-devel-pre-68 bug (hex-addon-ports issue #9): the staff's saved stack and
 * spell circles' saved images are written and read with plain NbtOps, with no registry access. Item iotas whose
 * stacks hold registry-backed data (enchantments, for one) then throw "Can't access registry", the server never
 * answers the staff, and the drawn pattern stays grey. This swaps in RegistryOps for those four calls only.
 * Remove it once Hex Casting serialises these with registry access itself.
 */
@Mixin(value = {ForgeXplatImpl.class, CircleExecutionState.class}, remap = false)
public class HexImageRegistryOpsMixin {
	@SuppressWarnings("unchecked")
	private static <T> DynamicOps<T> hexical$withRegistries(DynamicOps<T> ops) {
		if (ops == NbtOps.INSTANCE)
			return (DynamicOps<T>) Registries.access().createSerializationContext(NbtOps.INSTANCE);
		return ops;
	}

	@WrapOperation(
		method = {"setStaffcastImage", "save"},
		at = @At(value = "INVOKE", target = "Lcom/mojang/serialization/Codec;encodeStart(Lcom/mojang/serialization/DynamicOps;Ljava/lang/Object;)Lcom/mojang/serialization/DataResult;"),
		require = 0
	)
	private DataResult<Tag> hexical$encodeWithRegistries(Codec<Object> codec, DynamicOps<Tag> ops, Object value, Operation<DataResult<Tag>> original) {
		return original.call(codec, hexical$withRegistries(ops), value);
	}

	@WrapOperation(
		method = {"getStaffcastVM", "load"},
		at = @At(value = "INVOKE", target = "Lcom/mojang/serialization/Codec;parse(Lcom/mojang/serialization/DynamicOps;Ljava/lang/Object;)Lcom/mojang/serialization/DataResult;"),
		require = 0
	)
	private static DataResult<Object> hexical$parseWithRegistries(Codec<Object> codec, DynamicOps<Tag> ops, Object input, Operation<DataResult<Object>> original) {
		return original.call(codec, hexical$withRegistries(ops), input);
	}
}
