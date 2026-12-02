package com.bluup.manifestation.mixin;

import com.bluup.manifestation.server.item.ItemManifestationStaff;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ItemInHandRenderer.class)
public abstract class ItemInHandRendererStaffRechargeMixin {
    private static final String TAG_STORED_MEDIA = "ManifestationStaffStoredMedia";
    private static final String TAG_RECHARGE_ANCHOR_TICK = "ManifestationStaffRechargeAnchorTick";
    private static final String TAG_RECHARGE_ACTIVE = "ManifestationStaffRechargeActive";

    @Redirect(
        method = "tick",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/item/ItemStack;matches(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;)Z"
        )
    )
    private boolean manifestation$ignoreRechargeOnlyStaffNbtForSwapAnim(ItemStack previous, ItemStack current) {
        if (ItemStack.matches(previous, current)) {
            return true;
        }
        if (!(previous.getItem() instanceof ItemManifestationStaff)
            || !previous.is(current.getItem())
            || previous.getCount() != current.getCount()) {
            return false;
        }
        // 1.21: compare every component, with the staff's battery keys stripped from custom data
        return ItemStack.isSameItemSameComponents(stripBattery(previous), stripBattery(current));
    }

    private static ItemStack stripBattery(ItemStack stack) {
        ItemStack copy = stack.copy();
        CompoundTag tag = normalize(com.bluup.manifestation.compat.StackNbt.getTag(copy));
        if (tag.isEmpty()) {
            copy.remove(net.minecraft.core.component.DataComponents.CUSTOM_DATA);
        } else {
            copy.set(net.minecraft.core.component.DataComponents.CUSTOM_DATA, net.minecraft.world.item.component.CustomData.of(tag));
        }
        return copy;
    }

    private static CompoundTag normalize(CompoundTag tag) {
        CompoundTag out = tag == null ? new CompoundTag() : tag.copy();
        out.remove(TAG_STORED_MEDIA);
        out.remove(TAG_RECHARGE_ACTIVE);
        out.remove(TAG_RECHARGE_ANCHOR_TICK);
        return out;
    }
}
