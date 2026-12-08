package abilliontrillionstars.hextended.mixin;

import abilliontrillionstars.hextended.items.bookbinding.ItemBoundSpellbook;
import abilliontrillionstars.hextended.registry.HextendedStavesItems;
import at.petrak.hexcasting.common.msgs.MsgShiftScrollC2S;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Hex 0.12 scrolls any stack with a selected-page component, so the bound spellbook is scrollable and
 * reaches spellbook() without upstream's handleForHand/ShiftScrollListener hooks. Only the page limit
 * needs changing.
 */
@Mixin(MsgShiftScrollC2S.class)
public abstract class MsgShiftScrollMixin
{
    @WrapOperation(method = "spellbook",
            at = @At(value = "INVOKE", target = "Lat/petrak/hexcasting/common/items/storage/ItemSpellbook;rotatePageIdx(Lnet/minecraft/world/item/ItemStack;ZLnet/minecraft/world/level/Level;)I"))
    private int hextended$boundRotateIdx(ItemStack stack, boolean increase, Level level, Operation<Integer> original)
    {
        if (stack.getItem() == HextendedStavesItems.BOUND_SPELLBOOK_TEST)
            return ItemBoundSpellbook.rotatePageIdx(stack, increase);
        return original.call(stack, increase, level);
    }
}
