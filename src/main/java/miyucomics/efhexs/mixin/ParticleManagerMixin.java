package miyucomics.efhexs.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import miyucomics.efhexs.client.ClientState;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.particles.ParticleOptions;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(ParticleEngine.class)
public class ParticleManagerMixin {
	@WrapMethod(method = "createParticle")
	private Particle onCreateParticle(ParticleOptions particleEffect, double d, double e, double f, double g, double h, double i, Operation<Particle> original) {
		Particle x = original.call(particleEffect, d, e, f, g, h, i);
		// createParticle returns null when there is no provider; the original would have crashed here
		if (x != null)
			ClientState.pushParticle(particleEffect, x);
		return x;
	}
}
