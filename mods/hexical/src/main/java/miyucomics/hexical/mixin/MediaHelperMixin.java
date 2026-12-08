package miyucomics.hexical.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;

import at.petrak.hexcasting.api.addldata.ADMediaHolder;
import at.petrak.hexcasting.api.utils.MediaHelper;
import at.petrak.hexcasting.common.lib.HexItems;
import at.petrak.hexcasting.xplat.IXplatAbstractions;
import miyucomics.hexical.feature.wristpocket.WristpocketFieldKt;
import net.minecraft.world.item.ItemStack;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(MediaHelper.class)
public class MediaHelperMixin {
	// NeoForge 1.21.1 port: returns a copy instead of adding to Hex's list, in case that list is not mutable
	@ModifyReturnValue(method = "scanPlayerForMediaStuff", at = @At("RETURN"))
	private static List<ADMediaHolder> useWristpocketPhial(List<ADMediaHolder> original, ServerPlayer player) {
		ItemStack wristpocket = WristpocketFieldKt.getWristpocket(player);
		ADMediaHolder holder = wristpocket.is(HexItems.BATTERY.get()) ? IXplatAbstractions.INSTANCE.findMediaHolder(wristpocket) : null;
		if (holder == null)
			return original;
		List<ADMediaHolder> result = new java.util.ArrayList<>(original);
		result.add(0, holder);
		return result;
	}
}