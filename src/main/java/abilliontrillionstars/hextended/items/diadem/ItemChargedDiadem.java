package abilliontrillionstars.hextended.items.diadem;

import at.petrak.hexcasting.common.items.HexBaubleItem;
import at.petrak.hexcasting.common.items.ItemLens;
import at.petrak.hexcasting.common.lib.HexAttributes;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class ItemChargedDiadem extends Item implements HexBaubleItem
{
    public ItemChargedDiadem(Item.Properties properties) { super(properties); }

    @Override
    public Multimap<Holder<Attribute>, AttributeModifier> getHexBaubleAttrs(ItemStack stack) {
        HashMultimap<Holder<Attribute>, AttributeModifier> out = HashMultimap.create();
        out.put(HexAttributes.SCRY_SIGHT, ItemLens.SCRY_SIGHT);
        return out;
    }
}
