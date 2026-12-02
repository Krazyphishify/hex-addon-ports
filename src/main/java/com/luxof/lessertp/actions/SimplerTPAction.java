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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

import java.util.List;

import static com.luxof.lessertp.LesserTeleport.assertEntityMayBeTeleported;

// Hex Casting 0.12: the SpellAction/RenderedSpell defaults are interface methods now, so the
// hand-written DefaultImpls overrides of the 0.11 version are gone (executeWithUserdata no longer exists)
public class SimplerTPAction implements SpellAction {
	@Override
	public int getArgc() {
		return 2;
	}

	@Override
	public @NotNull SpellAction.Result execute(@NotNull List<? extends Iota> args, @NotNull CastingEnvironment ctx) {
		@SuppressWarnings("unchecked") List<Iota> a = (List<Iota>) args;
		Entity teleportee = OperatorUtils.getEntity(a, ctx.getWorld(), 0, getArgc());
		ctx.assertEntityInRange(teleportee);
		assertEntityMayBeTeleported(teleportee);
		Vec3 offset = OperatorUtils.getVec3(a, 1, getArgc());
		Vec3 posAfterTeleport = teleportee.position().add(offset);
		ctx.assertVecInRange(posAfterTeleport);

		if (teleportee.position().distanceToSqr(posAfterTeleport) > 16 * 16)
			throw new MishapBadLocation(posAfterTeleport, "too_far");
		if (!HexConfig.server().canTeleportInThisDimension(ctx.getWorld().dimension()))
			throw new MishapBadLocation(posAfterTeleport, "bad_dimension");

		return new SpellAction.Result(
			new Spell(teleportee, offset),
			(long) (MediaConstants.DUST_UNIT * 2.5),
			List.of(ParticleSpray.burst(ctx.mishapSprayPos(), 3, 10)),
			1
		);
	}

	public static class Spell implements RenderedSpell {
		private final Entity teleportee;
		private final Vec3 offset;

		public Spell(Entity teleportee, Vec3 offset) {
			this.teleportee = teleportee;
			this.offset = offset;
		}

		@Override
		public void cast(@NotNull CastingEnvironment ctx) {
			OpTeleport.INSTANCE.teleportRespectSticky(this.teleportee, this.offset, ctx.getWorld());
		}
	}
}
