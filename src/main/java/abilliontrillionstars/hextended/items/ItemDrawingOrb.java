package abilliontrillionstars.hextended.items;

import at.petrak.hexcasting.api.casting.iota.Iota;
import at.petrak.hexcasting.api.item.IotaHolderItem;
import at.petrak.hexcasting.common.items.ItemStaff;
import at.petrak.hexcasting.common.lib.HexDataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Unit;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.jetbrains.annotations.Nullable;

import java.util.List;

import static at.petrak.hexcasting.api.HexAPI.modLoc;

/**
 * A staff that also holds an iota, like a focus. Upstream kept the iota and seal in NBT ("data", "sealed");
 * here they use Hex 0.12's own focus components (hexcasting:iota, hexcasting:sealed), so reading uses
 * IotaHolderItem's default readIota.
 */
public class ItemDrawingOrb extends ItemStaff implements IotaHolderItem
{
    public ItemDrawingOrb(Properties pProperties)  { super(pProperties); }

    public static final ResourceLocation OVERLAY_PRED = modLoc("overlay_layer");

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag)
    {
        IotaHolderItem.appendHoverText(this, stack, tooltip, flag);
    }

    public static boolean isSealed(ItemStack stack)  { return stack.has(HexDataComponents.SEALED_IOTA_HOLDER.get()); }
    public static void seal(ItemStack stack)  { stack.set(HexDataComponents.SEALED_IOTA_HOLDER.get(), Unit.INSTANCE); }

    @Override
    public boolean writeable(ItemStack stack)  { return !isSealed(stack); }
    @Override
    public boolean canWrite(ItemStack stack, @Nullable Iota iota)  { return iota == null || !isSealed(stack); }
    @Override
    public void writeDatum(ItemStack stack, @Nullable Iota iota)
    {
        if (iota == null)
        {
            stack.remove(HexDataComponents.IOTA_HOLDER_IOTA.get());
            stack.remove(HexDataComponents.SEALED_IOTA_HOLDER.get());
        }
        else if (!isSealed(stack))
            stack.set(HexDataComponents.IOTA_HOLDER_IOTA.get(), iota);
    }
}
