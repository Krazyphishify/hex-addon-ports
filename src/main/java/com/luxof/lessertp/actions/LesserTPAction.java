package com.luxof.lessertp.actions;

import at.petrak.hexcasting.api.casting.OperatorUtils;
import at.petrak.hexcasting.api.casting.ParticleSpray;
import at.petrak.hexcasting.api.casting.RenderedSpell;
import at.petrak.hexcasting.api.casting.castables.SpellAction;
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment;
import at.petrak.hexcasting.api.casting.iota.Iota;
import at.petrak.hexcasting.api.casting.mishaps.MishapBadLocation;
import at.petrak.hexcasting.api.misc.MediaConstants;
import at.petrak.hexcasting.api.mod.HexConfig;
import at.petrak.hexcasting.common.casting.actions.spells.great.OpTeleport;
import com.mojang.datafixers.util.Either;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

import java.util.List;

import static com.luxof.lessertp.LesserTeleport.assertEntityMayBeTeleported;

public class LesserTPAction implements SpellAction {
	@Override
	public int getArgc() {
		return 2;
	}

	// why
	private static double clamp(double value, double min, double max) {
		return Math.max(min, Math.min(value, max));
	}

	@Override
	public @NotNull SpellAction.Result execute(@NotNull List<? extends Iota> args, @NotNull CastingEnvironment ctx) {
		@SuppressWarnings("unchecked") List<Iota> a = (List<Iota>) args;
		Entity teleportee = OperatorUtils.getEntity(a, ctx.getWorld(), 0, getArgc());
		ctx.assertEntityInRange(teleportee);
		assertEntityMayBeTeleported(teleportee);

		Either<Double, Vec3> arg2 = OperatorUtils.getNumOrVec(a, 1, getArgc());
		Vec3 fract;
		if (arg2.left().isPresent()) {
			double num = clamp(arg2.left().get(), 0.001, 0.999);
			fract = new Vec3(num, num, num);
		} else {
			Vec3 vec = arg2.right().get();
			fract = new Vec3(
				clamp(vec.x, 0.001, 0.999),
				clamp(vec.y, 0.001, 0.999),
				clamp(vec.z, 0.001, 0.999)
			);
		}

		if (!HexConfig.server().canTeleportInThisDimension(ctx.getWorld().dimension()))
			throw new MishapBadLocation(fract, "bad_dimension");

		return new SpellAction.Result(
			new Spell(teleportee, fract),
			(long) (MediaConstants.DUST_UNIT * 0.01),
			List.of(ParticleSpray.burst(ctx.mishapSprayPos(), 3, 10)),
			1
		);
	}

	public static class Spell implements RenderedSpell {
		private final Entity teleportee;
		private final Vec3 fract;

		public Spell(Entity teleportee, Vec3 fract) {
			this.teleportee = teleportee;
			this.fract = fract;
		}

		@Override
		public void cast(@NotNull CastingEnvironment ctx) {
			Vec3 entityPos = teleportee.position();
			// negative coordinates :tasuqe_waaanager:
			Vec3 newFract = new Vec3(
				entityPos.x > 0 ? fract.x : 1 - fract.x,
				entityPos.y > 0 ? fract.y : 1 - fract.y,
				entityPos.z > 0 ? fract.z : 1 - fract.z
			);
			Vec3 offset = new Vec3(
				Math.floor(entityPos.x),
				Math.floor(entityPos.y),
				Math.floor(entityPos.z)
			).add(newFract).subtract(entityPos);
			OpTeleport.INSTANCE.teleportRespectSticky(teleportee, offset, ctx.getWorld());
		}
	}
}
