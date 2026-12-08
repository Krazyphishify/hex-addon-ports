package abilliontrillionstars.hextended.items;

import at.petrak.hexcasting.common.items.ItemStaff;
import at.petrak.hexcasting.common.lib.HexAttributes;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.ItemAttributeModifiers;

import static abilliontrillionstars.hextended.HextendedStaves.resloc;

public class ItemExtendedStaff extends ItemStaff
{
    // 1.21 attribute modifiers are keyed by id instead of UUID (upstream: a370ec84-ea18-4de6-8730-4271516dcf9c)
    public static final AttributeModifier GRID_ZOOM = new AttributeModifier(
            resloc("extended_staff_zoom"), 0.15, AttributeModifier.Operation.ADD_VALUE);

    // upstream overrode getDefaultAttributeModifiers for MAINHAND/OFFHAND; 1.21 puts them on the item's properties
    public static Item.Properties props() {
        return new Item.Properties().stacksTo(1).attributes(ItemAttributeModifiers.builder()
                .add(HexAttributes.GRID_ZOOM, GRID_ZOOM, EquipmentSlotGroup.HAND).build());
    }

    public ItemExtendedStaff(Properties properties)  { super(properties); }
}
