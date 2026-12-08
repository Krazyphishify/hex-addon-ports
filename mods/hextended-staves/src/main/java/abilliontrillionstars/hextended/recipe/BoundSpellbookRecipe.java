package abilliontrillionstars.hextended.recipe;

import abilliontrillionstars.hextended.registry.HextendedStavesComponents;
import abilliontrillionstars.hextended.registry.HextendedStavesItems;
import at.petrak.hexcasting.common.lib.HexItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public class BoundSpellbookRecipe extends CustomRecipe {
    public static final SimpleCraftingRecipeSerializer<BoundSpellbookRecipe> BOUND_SPELLBOOK_SERIALIZER =
            new SimpleCraftingRecipeSerializer<>(BoundSpellbookRecipe::new);

    public BoundSpellbookRecipe(CraftingBookCategory category) { super(category); }

    private static boolean isBookPart(ItemStack stack) {
        return stack.is(HexItems.FOCUS.get()) || stack.is(HexItems.SCROLL_LARGE.get()) || stack.is(HexItems.SCROLL_MEDIUM.get())
                || stack.is(HexItems.SCROLL_SMOL.get()) || stack.is(Items.BOOK);
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 9;
    }

    @Override
    public boolean matches(CraftingInput container, Level level) {
        boolean foundCover = false;
        int foundParts = 0;
        for (int i = 0; i < container.size(); i++) {
            var stack = container.getItem(i);
            if (stack.is(HextendedStavesItems.SPELLBOOK_COVER)) {
                if (foundCover) return false;
                foundCover = true;
            } else if (isBookPart(stack)) {
                if (foundParts > 8) return false;
                foundParts++;
            }
            else if (!stack.isEmpty()) // don't eat non-part items
                return false;
        }
        return foundCover && foundParts > 0;
    }

    @Override
    public ItemStack assemble(CraftingInput inv, HolderLookup.Provider registries) {
        ItemStack result = HextendedStavesItems.BOUND_SPELLBOOK_TEST.getDefaultInstance();
        int pageCount = 0;
        for (int i = 0; i < inv.size(); i++)
        {
            var stack = inv.getItem(i);
            if (stack.is(HexItems.FOCUS.get()))
                pageCount += 8;
            else if (stack.is(HexItems.SCROLL_LARGE.get()))
                pageCount += 4;
            else if (stack.is(HexItems.SCROLL_MEDIUM.get()))
                pageCount += 2;
            else if (stack.is(HexItems.SCROLL_SMOL.get()))
                pageCount += 1;
            else if (stack.is(Items.BOOK))
                result.set(HextendedStavesComponents.BOOK_USE_ACTION, "hexbook");
        }
        result.set(HextendedStavesComponents.MAX_PAGES, pageCount);
        return result;
    }

    @Override
    public @NotNull RecipeSerializer<?> getSerializer() {
        return BOUND_SPELLBOOK_SERIALIZER;
    }
}
