package miyucomics.hexical.mixin;

import at.petrak.hexcasting.common.lib.HexAttributes;
import miyucomics.hexical.feature.mute.MuteRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderer.class)
public class EntityRendererMixin {
	@Shadow @Final protected EntityRenderDispatcher entityRenderDispatcher;

	@Inject(method = "render", at = @At("HEAD"))
	void renderMuteIcon(Entity entity, float yaw, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers, int light, CallbackInfo ci) {
		LocalPlayer player = Minecraft.getInstance().player;
		assert player != null;
		if (player.getAttributeValue(HexAttributes.SCRY_SIGHT) <= 0.0)
			return;

		double distance = this.entityRenderDispatcher.distanceToSqr(entity);
		if (distance <= 4096.0)
			MuteRenderer.render(entity, matrices, vertexConsumers, this.entityRenderDispatcher);
	}
}