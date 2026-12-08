package miyucomics.hexpose.mixin;

import com.samsthenerd.inline.api.data.ItemInlineData;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ram.talia.moreiotas.api.casting.iota.ItemStackIota;

// Hex Casting 0.12: display() lives on the iota itself, not on its anonymous IotaType ($1)
@Mixin(value = ItemStackIota.class, remap = false)
public abstract class ItemStackIotaMixin {
	@Inject(method = "display", at = @At("HEAD"), cancellable = true)
	private void onDisplay(CallbackInfoReturnable<Component> cir) {
		ItemStack stack = ((ItemStackIota) (Object) this).getItemStack();
		if (stack.isEmpty()) {
			cir.setReturnValue(Component.translatable("hexpose.item_stack.null").withStyle(ChatFormatting.GRAY));
			return;
		}

		cir.setReturnValue(stack.getHoverName().copy()
			.append(" (")
			.append(Component.literal(String.valueOf(stack.getCount())).withStyle(stack.getRarity().color()))
			.append("): ")
			.append(ItemInlineData.make(stack)));
	}
}
