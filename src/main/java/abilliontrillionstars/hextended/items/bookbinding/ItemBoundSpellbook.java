package abilliontrillionstars.hextended.items.bookbinding;

import abilliontrillionstars.hextended.registry.HextendedStavesComponents;
import at.petrak.hexcasting.common.items.storage.ItemSpellbook;
import at.petrak.hexcasting.common.lib.HexDataComponents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import vazkii.patchouli.api.PatchouliAPI;

import java.util.Collections;

/**
 * A spellbook whose page count is set by what it was crafted from. Pages, names and seals use Hex 0.12's
 * spellbook components, so highestPage/readIota/writeDatum are the spellbook's own; only the page limit
 * differs (see MsgShiftScrollMixin).
 */
public class ItemBoundSpellbook extends ItemSpellbook
{
    public static final int MAX_PAGES = 32;

    public ItemBoundSpellbook(Properties properties) { super(properties); }

    public static int maxPages(ItemStack stack) {
        return stack.getOrDefault(HextendedStavesComponents.MAX_PAGES, MAX_PAGES);
    }

    /** ItemSpellbook.rotatePageIdx with this book's page limit instead of 64. */
    public static int rotatePageIdx(ItemStack stack, boolean increase) {
        int idx = getPage(stack, 0);
        if (idx != 0)
        {
            idx += increase ? 1 : -1;
            idx = Math.max(1, idx);
        }
        idx = Mth.clamp(idx, 0, maxPages(stack));
        stack.set(HexDataComponents.SELECTED_SPELLBOOK_PAGE.get(), idx);

        var names = stack.getOrDefault(HexDataComponents.SPELLBOOK_PAGE_NAMES.get(), Collections.<String, Component>emptyMap());
        Component name = names.get(String.valueOf(Math.max(1, idx)));
        if (name != null)
            stack.set(DataComponents.CUSTOM_NAME, name);
        else
            stack.remove(DataComponents.CUSTOM_NAME);
        return idx;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level world, Player player, InteractionHand hand)
    {
        ItemStack stack = player.getItemInHand(hand);
        String useAction = stack.get(HextendedStavesComponents.BOOK_USE_ACTION);
        // upstream called the client-only openBookGUI(id) on both sides; this opens it from the server
        if ("hexbook".equals(useAction) && player instanceof ServerPlayer serverPlayer)
            PatchouliAPI.get().openBookGUI(serverPlayer, ResourceLocation.fromNamespaceAndPath("hexcasting", "thehexbook"));
        return super.use(world, player, hand);
    }
}
