package com.bluup.manifestation.server.item;

import at.petrak.hexcasting.common.lib.HexAttributes;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;

/**
 * Staff variant with expanded ambit and reduced media consumption.
 */
public class ItemEmpoweredStaff extends ItemManifestationStaff {
    // Same id as the base staff's ambit bonus (upstream reused the UUID), so this replaces it rather than stacking
    private static final AttributeModifier AMBIT_BONUS = new AttributeModifier(
        com.bluup.manifestation.Manifestation.id("staff_ambit"),
        4.0,
        AttributeModifier.Operation.ADD_VALUE
    );

    public ItemEmpoweredStaff(Properties properties) {
        super(properties);
    }

    @Override
    public net.minecraft.world.item.component.ItemAttributeModifiers getDefaultAttributeModifiers(ItemStack stack) {
        return super.getDefaultAttributeModifiers(stack)
            .withModifierAdded(HexAttributes.AMBIT_RADIUS, AMBIT_BONUS, net.minecraft.world.entity.EquipmentSlotGroup.HAND);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(Component.translatable("tooltip.manifestation.staff.empowered_ambit").withStyle(ChatFormatting.LIGHT_PURPLE));
    }
}
