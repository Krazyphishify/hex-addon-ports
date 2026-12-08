package miyucomics.hexical.mixin;

import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(DispenserBlock.class)
public interface DispenserBlockInvoker {
	// NeoForge 1.21.1 port: Yarn's getBehaviorForItem(ItemStack) is Mojang's getDispenseMethod(Level, ItemStack)
	@Invoker("getDispenseMethod")
	DispenseItemBehavior invokeGetBehaviorForItem(Level level, ItemStack item);
}
