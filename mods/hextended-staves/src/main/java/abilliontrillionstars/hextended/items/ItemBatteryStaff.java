package abilliontrillionstars.hextended.items;

import at.petrak.hexcasting.api.item.MediaHolderItem;
import at.petrak.hexcasting.api.misc.MediaConstants;
import at.petrak.hexcasting.api.utils.MediaHelper;
import at.petrak.hexcasting.common.items.ItemStaff;
import at.petrak.hexcasting.common.lib.HexDataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.text.DecimalFormat;
import java.util.List;

import static at.petrak.hexcasting.common.items.magic.ItemMediaHolder.HEX_COLOR;

public class ItemBatteryStaff extends ItemStaff implements MediaHolderItem
{
    public static final long CAPACITY_IN_DUST = 30;
    private static final DecimalFormat DUST_AMOUNT = new DecimalFormat("###,###.##");
    private static final DecimalFormat PERCENTAGE = new DecimalFormat("####");
    private final long capacityInDust;

    public ItemBatteryStaff(Properties properties)  { this(properties, CAPACITY_IN_DUST); }
    protected ItemBatteryStaff(Properties properties, long capacityInDust)  { super(properties); this.capacityInDust = capacityInDust; }

    @Override
    public void onCraftedBy(ItemStack itemStack, Level level, Player player)  { setMedia(itemStack, getMaxMedia(itemStack)); }

    // upstream stored the media in an NBT tag; Hex 0.12 keeps media in the hexcasting:media component
    @Override
    public long getMedia(ItemStack stack)  { return stack.getOrDefault(HexDataComponents.MEDIA.get(), 0L); }
    @Override
    public long getMaxMedia(ItemStack stack)  { return MediaConstants.DUST_UNIT * capacityInDust; }
    @Override
    public void setMedia(ItemStack stack, long media)  { stack.set(HexDataComponents.MEDIA.get(), Mth.clamp(media, 0, getMaxMedia(stack))); }
    @Override
    public boolean canProvideMedia(ItemStack stack)  { return true; }
    @Override
    public boolean canRecharge(ItemStack stack)  { return false; }

    @Override
    public boolean isBarVisible(ItemStack stack)  { return getMaxMedia(stack) > 0; }
    @Override
    public int getBarWidth(ItemStack stack)  { return MediaHelper.mediaBarWidth(getMedia(stack), getMaxMedia(stack)); }
    @Override
    public int getBarColor(ItemStack stack)  { return MediaHelper.mediaBarColor(getMedia(stack), getMaxMedia(stack)); }

    /** Like the default, but the staff is used up once it's (nearly) empty. */
    @Override
    public long withdrawMedia(ItemStack stack, long cost, boolean simulate) {
        var mediaHere = getMedia(stack);
        if (cost < 0)  { cost = mediaHere; }
        if (!simulate)
        {
            var mediaLeft = mediaHere - cost;
            setMedia(stack, mediaLeft);
            if (mediaLeft < 100)
                stack.shrink(1);
        }
        return Math.min(cost, mediaHere);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        var maxMedia = getMaxMedia(stack);
        if (maxMedia > 0) {
            var media = getMedia(stack);
            var fullness = getMediaFullness(stack);
            var color = TextColor.fromRgb(MediaHelper.mediaBarColor(media, maxMedia));
            var mediamount = Component.literal(DUST_AMOUNT.format(media / (float) MediaConstants.DUST_UNIT));
            var percentFull = Component.literal(PERCENTAGE.format(100f * fullness) + "%");
            var maxCapacity = Component.translatable("hexcasting.tooltip.media", DUST_AMOUNT.format(maxMedia / (float) MediaConstants.DUST_UNIT));
            mediamount.withStyle(style -> style.withColor(HEX_COLOR));
            maxCapacity.withStyle(style -> style.withColor(HEX_COLOR));
            percentFull.withStyle(style -> style.withColor(color));
            tooltip.add(Component.translatable("hexcasting.tooltip.media_amount.advanced", mediamount, maxCapacity, percentFull));
        }
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
