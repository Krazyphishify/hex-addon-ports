package miyucomics.hexical.mixin;

import dev.kosmx.playerAnim.api.layered.ModifierLayer;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationAccess;
import miyucomics.hexical.feature.curio.HandbellCurioPlayerModel;
import miyucomics.hexical.feature.curio.curios.HandbellCurio;
import miyucomics.hexical.init.HexicalItems;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.ItemInHandRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.InteractionHand;
import com.mojang.math.Axis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandRenderer.class)
public class HeldItemRendererMixin {
	@Inject(method = "renderArmWithItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/ItemInHandRenderer;applyItemArmTransform(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/entity/HumanoidArm;F)V", shift = At.Shift.AFTER))
	void shakeBell(AbstractClientPlayer player, float tickDelta, float pitch, InteractionHand hand, float swingProgress, ItemStack item, float equipProgress, PoseStack matrices, MultiBufferSource vertexConsumers, int light, CallbackInfo ci) {
		if (!item.is(HexicalItems.CURIO_HANDBELL))
			return;
		@SuppressWarnings({"unchecked", "DataFlowIssue"})
		float roll = ((ModifierLayer<HandbellCurioPlayerModel>) PlayerAnimationAccess.getPlayerAssociatedData(player).get(HandbellCurio.CHANNEL)).getAnimation().getRoll(tickDelta);
		matrices.translate(0f, 0.25f, -0.25f);
		if (hand == InteractionHand.MAIN_HAND)
			matrices.mulPose(Axis.ZP.rotationDegrees(roll));
		else
			matrices.mulPose(Axis.ZP.rotationDegrees(-roll));
		matrices.translate(0f, -0.25f, 0f);
	}
}