package miyucomics.hexical.mixin;

import at.petrak.hexcasting.api.utils.MediaHelper;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import miyucomics.hexical.feature.charming.CharmUtilities;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiGraphics.class)
public class DrawContextMixin {
	@Inject(method = "renderItemDecorations(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;pushPose()V"))
	public void renderCharmedItemMedia(Font textRenderer, ItemStack stack, int x, int y, String countOverride, CallbackInfo ci) {
		GuiGraphics graphics = (GuiGraphics) (Object) this;
		if (!Screen.hasShiftDown() || !CharmUtilities.isStackCharmed(stack))
			return;
		float progress = (float) CharmUtilities.getMedia(stack) / CharmUtilities.getMaxMedia(stack);
		int color = MediaHelper.mediaBarColor(CharmUtilities.getMedia(stack), CharmUtilities.getMaxMedia(stack));
		graphics.fill(RenderType.guiOverlay(), x + 2, y + 13, x + 15, y + 15, -16777216);
		graphics.fill(RenderType.guiOverlay(), x + 2, y + 13, x + 2 + (int) (progress * 13f), y + 14, color | -16777216);
	}

	@WrapOperation(method = "renderItemDecorations(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;isBarVisible()Z"))
	public boolean turnOffDurabilityBar(ItemStack stack, Operation<Boolean> original) {
		if (Screen.hasShiftDown() && CharmUtilities.isStackCharmed(stack))
			return false;
		return original.call(stack);
	}
}