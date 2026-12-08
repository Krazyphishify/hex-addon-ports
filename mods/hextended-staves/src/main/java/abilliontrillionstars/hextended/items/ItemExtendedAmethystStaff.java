package abilliontrillionstars.hextended.items;

import at.petrak.hexcasting.common.lib.HexAttributes;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.ItemAttributeModifiers;

import static abilliontrillionstars.hextended.HextendedStaves.resloc;

public class ItemExtendedAmethystStaff extends ItemBatteryStaff
{
    public static final long CAPACITY_IN_DUST = 50;

    public static final AttributeModifier GRID_ZOOM = new AttributeModifier(
            resloc("extended_amethyst_staff_zoom"), 0.15, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);

    // upstream: HEAD, MAINHAND and OFFHAND
    public static Item.Properties props() {
        return new Item.Properties().stacksTo(1).attributes(ItemAttributeModifiers.builder()
                .add(HexAttributes.GRID_ZOOM, GRID_ZOOM, EquipmentSlotGroup.HAND)
                .add(HexAttributes.GRID_ZOOM, GRID_ZOOM, EquipmentSlotGroup.HEAD)
                .build());
    }

    // Upstream declares 50 here, but ItemBatteryStaff reads its own field, so the staff actually holds 30.
    // The port keeps the 30 it really had; pass CAPACITY_IN_DUST to super to give it 50.
    public ItemExtendedAmethystStaff(Item.Properties properties)  { super(properties); }
}
