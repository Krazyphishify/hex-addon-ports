package gay.object.hexdebug.mixin;

import at.petrak.hexcasting.client.ShiftScrollListener;
import gay.object.hexdebug.config.HexDebugClientConfig;
import gay.object.hexdebug.items.DebuggerItem;
import gay.object.hexdebug.items.base.ShiftScrollable;
import gay.object.hexdebug.registry.HexDebugItems;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Contract;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// client side
@Mixin(ShiftScrollListener.class)
public abstract class MixinShiftScrollListener {
    @Shadow(remap = false)
    private static double offHandDelta;

    @Contract
    @Invoker(value = "isScrollableStack", remap = false)
    public static boolean hexdebug$invokeIsScrollableStack(ItemStack stack) {
        throw new AssertionError();
    }

    // Hex 0.12: IsScrollableItem(Item) became isScrollableStack(ItemStack)
    @Inject(method = "isScrollableStack", at = @At("RETURN"), cancellable = true, remap = false)
    private static void hexdebug$isScrollableStack(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        var item = stack.getItem();
        var isCtrl = Minecraft.getInstance().options.keySprint.isDown();
        if (item instanceof ShiftScrollable scrollable && scrollable.canShiftScroll(isCtrl)) {
            cir.setReturnValue(true);
        }
    }

    // TODO: the duplicated logic here feels nasty, but everything else I tried had issues with remapping
    // Hex 0.12 added an allowInverting overload; the 2-argument onScroll delegates to this one
    @Inject(method = "onScroll(DZZ)Z", at = @At("HEAD"), cancellable = true, remap = false)
    private static void hexdebug$preferOffhandIfNotDebugging(double delta, boolean needsSneaking, boolean allowInverting, CallbackInfoReturnable<Boolean> cir) {
        var player = Minecraft.getInstance().player;
        if (
            // onScroll preconditions
            player != null
            && (player.isShiftKeyDown() || !needsSneaking)
            && !player.isSpectator()
            // additional logic
            && HexDebugClientConfig.getConfig().getSmartDebuggerSneakScroll()
            && player.getMainHandItem().getItem() == HexDebugItems.DEBUGGER.getValue()
            && !DebuggerItem.isDebugging(player.getMainHandItem())
            && hexdebug$invokeIsScrollableStack(player.getOffhandItem())
        ) {
            offHandDelta += delta;
            cir.setReturnValue(true);
        }
    }
}
