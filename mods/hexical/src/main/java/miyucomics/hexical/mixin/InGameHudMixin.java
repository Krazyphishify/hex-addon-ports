package miyucomics.hexical.mixin;

import miyucomics.hexical.feature.periwinkle.WooleyedEffectRegister;

import miyucomics.hexical.HexicalMain;
import miyucomics.hexical.init.HexicalItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public abstract class InGameHudMixin {
	@Unique
	private static final ResourceLocation HEXICAL_UI = HexicalMain.id("textures/gui/hexical_ui.png");

	// NeoForge 1.21.1 port: drawHeart(..., int v, ...) became renderHeart(..., boolean hardcore, ...); v is rebuilt the way 1.20 computed it
	@Inject(method = "renderHeart", at = @At("HEAD"), cancellable = true)
	private void amethystHearts(GuiGraphics context, Gui.HeartType type, int x, int y, boolean hardcore, boolean blinking, boolean halfHeart, CallbackInfo ci) {
		int v = hardcore ? 45 : 0;
		LocalPlayer player = Minecraft.getInstance().player;
		// Wooleyed (restored) shows amethyst hearts too, as before upstream moved them to the Lei.
		if (player == null || !(player.getItemBySlot(EquipmentSlot.HEAD).is(HexicalItems.LEI) || player.hasEffect(WooleyedEffectRegister.WOOLEYED)))
			return;
		if (type == Gui.HeartType.NORMAL) {
			context.blit(HEXICAL_UI, x, y, halfHeart ? 9 : 0, v, 9, 9);
			ci.cancel();
		} else if (type == Gui.HeartType.CONTAINER) {
			context.blit(HEXICAL_UI, x, y, 18, v, 9, 9);
			ci.cancel();
		}
	}
}