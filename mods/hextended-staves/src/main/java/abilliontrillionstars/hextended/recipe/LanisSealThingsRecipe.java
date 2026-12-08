package abilliontrillionstars.hextended.recipe;

import abilliontrillionstars.hextended.items.ItemDrawingOrb;
import abilliontrillionstars.hextended.registry.HextendedStavesItems;
import at.petrak.hexcasting.api.mod.HexTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public class LanisSealThingsRecipe extends CustomRecipe {
    public static final SimpleCraftingRecipeSerializer<LanisSealThingsRecipe> DRAWING_ORB_SERIALIZER =
            new SimpleCraftingRecipeSerializer<>(LanisSealThingsRecipe::new);

    public LanisSealThingsRecipe(CraftingBookCategory category) {
        super(category);
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public boolean matches(CraftingInput container, Level level) {
        boolean foundComb = false;
        boolean foundSealee = false;
        for (int i = 0; i < container.size(); i++) {
            var stack = container.getItem(i);
            if (isCorrectSealee(stack)) {
                if (foundSealee) return false;
                foundSealee = true;
            } else if (stack.is(HexTags.Items.SEAL_MATERIALS)) {
                if (foundComb) return false;
                foundComb = true;
            }
        }
        return foundComb && foundSealee;
    }

    @Override
    public ItemStack assemble(CraftingInput inv, HolderLookup.Provider registries) {
        ItemStack sealee = ItemStack.EMPTY;
        for (int i = 0; i < inv.size(); i++) {
            var stack = inv.getItem(i);
            if (isCorrectSealee(stack)) {
                sealee = stack.copy();
                break;
            }
        }
        if (!sealee.isEmpty()) {
            ItemDrawingOrb.seal(sealee);
            sealee.setCount(1);
        }
        return sealee;
    }

    @Override
    public @NotNull RecipeSerializer<?> getSerializer() {
        return DRAWING_ORB_SERIALIZER;
    }

    private boolean isCorrectSealee(ItemStack stack)
    {
        return stack.is(HextendedStavesItems.DRAWING_ORB)
                && HextendedStavesItems.DRAWING_ORB.readIota(stack) != null
                && !ItemDrawingOrb.isSealed(stack);
    }
}
