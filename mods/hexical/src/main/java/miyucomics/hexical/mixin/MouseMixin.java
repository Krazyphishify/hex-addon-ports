package miyucomics.hexical.mixin;

import at.petrak.hexcasting.common.lib.HexSounds;
import kotlin.Pair;
import miyucomics.hexical.feature.charming.CharmUtilities;
import miyucomics.hexical.feature.charming.ServerCharmedUseReceiver;
import miyucomics.hexical.feature.curio.CurioItem;
import miyucomics.hexical.neoforge.fabric.ClientPlayNetworking;
import miyucomics.hexical.neoforge.fabric.PacketByteBufs;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = MouseHandler.class)
public class MouseMixin {
	@Shadow @Final private Minecraft minecraft;

	@Inject(method = "onPress", at = @At("HEAD"), cancellable = true)
	private void onMouseButton(long window, int button, int action, int mods, CallbackInfo ci) {
		Minecraft client = this.minecraft;
		if (client.screen != null || client.getOverlay() != null) return;
		if (client.player == null || client.player.isSpectator()) return;
		if (action != GLFW.GLFW_PRESS) return;

		int buttonPressed = switch (button) {
			case GLFW.GLFW_MOUSE_BUTTON_1 -> 0; // left
			case GLFW.GLFW_MOUSE_BUTTON_2 -> 1; // right
			case GLFW.GLFW_MOUSE_BUTTON_3 -> 2; // middle
			case GLFW.GLFW_MOUSE_BUTTON_4 -> 3;
			case GLFW.GLFW_MOUSE_BUTTON_5 -> 4;
			case GLFW.GLFW_MOUSE_BUTTON_6 -> 5;
			case GLFW.GLFW_MOUSE_BUTTON_7 -> 6;
			case GLFW.GLFW_MOUSE_BUTTON_8 -> 7;
			default -> -1;
		};

		if (buttonPressed == -1)
			return;

		for (Pair<InteractionHand, ItemStack> pair : CharmUtilities.getUseableCharmedItems(client.player)) {
			if (!CharmUtilities.shouldIntercept(pair.getSecond(), buttonPressed, client.player.isShiftKeyDown()))
				continue;

			if (!(pair.getSecond().getItem() instanceof CurioItem)) {
				client.player.swing(pair.getFirst());
				client.level.playSound(null, client.player.getX(), client.player.getY(), client.player.getZ(), HexSounds.CAST_HERMES.value(), SoundSource.MASTER, 0.25f, 1f);
			}

			FriendlyByteBuf buf = PacketByteBufs.create();
			buf.writeInt(buttonPressed);
			buf.writeInt(pair.getFirst().ordinal());
			ClientPlayNetworking.tell(ServerCharmedUseReceiver.CHARMED_ITEM_USE_CHANNEL, buf);
			ci.cancel();
			return;
		}
	}
}