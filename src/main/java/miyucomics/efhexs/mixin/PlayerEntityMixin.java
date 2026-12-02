package miyucomics.efhexs.mixin;

import net.minecraft.resources.ResourceLocation;
import miyucomics.efhexs.c2s.SoundC2S;
import miyucomics.efhexs.misc.PlayerEntityMinterface;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import java.util.ArrayList;

@Mixin(Player.class)
public class PlayerEntityMixin implements PlayerEntityMinterface {
	@Unique private final ArrayList<ResourceLocation> particles = new ArrayList<>(32);
	@Unique private final ArrayList<SoundC2S> sounds = new ArrayList<>(32);

	@Override
	public @NotNull ArrayList<ResourceLocation> getParticles() {
		return particles;
	}

	@Override
	public @NotNull ArrayList<SoundC2S> getSounds() {
		return sounds;
	}
}
