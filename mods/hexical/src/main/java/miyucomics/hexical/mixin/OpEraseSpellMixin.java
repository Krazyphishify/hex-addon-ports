package miyucomics.hexical.mixin;

import net.minecraft.world.item.component.CustomData;

import net.minecraft.core.component.DataComponents;

import at.petrak.hexcasting.api.addldata.ADIotaHolder;
import at.petrak.hexcasting.xplat.IXplatAbstractions;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "at.petrak.hexcasting.common.casting.actions.spells.OpErase$Spell", remap = false)
public class OpEraseSpellMixin {
	@WrapOperation(method = "cast(Lat/petrak/hexcasting/api/casting/eval/CastingEnvironment;)V", at = @At(value = "INVOKE", target = "Lat/petrak/hexcasting/xplat/IXplatAbstractions;findDataHolder(Lnet/minecraft/world/item/ItemStack;)Lat/petrak/hexcasting/api/addldata/ADIotaHolder;"))
	private ADIotaHolder eraseSignatures(IXplatAbstractions instance, ItemStack stack, Operation<ADIotaHolder> original) {
		// NeoForge 1.21.1 port: autographs live in the custom_data component (removed entirely if it ends up empty)
		CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.remove("autographs"));
		return original.call(instance, stack);
	}
}