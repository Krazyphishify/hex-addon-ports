package miyucomics.hexical.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import miyucomics.hexical.init.HexicalAttachments;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Entity.class)
public class EntityMixin {
	@WrapMethod(method = "isSilent")
	private boolean muteEntities(Operation<Boolean> original) {
		if (HexicalAttachments.isMuted((Entity) (Object) this))
			return true;
		return original.call();
	}
}