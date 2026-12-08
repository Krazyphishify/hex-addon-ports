package com.luxof.lessertp;

import at.petrak.hexcasting.api.casting.mishaps.MishapImmuneEntity;
import at.petrak.hexcasting.api.mod.HexTags;
import at.petrak.hexcasting.common.lib.HexRegistries;
import com.luxof.lessertp.init.Patterns;
import net.minecraft.world.entity.Entity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.RegisterEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(LesserTeleport.MOD_ID)
public class LesserTeleport {
	public static final String MOD_ID = "lessertp";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public LesserTeleport(IEventBus modBus) {
		modBus.addListener((RegisterEvent event) ->
			event.register(HexRegistries.ACTION, helper -> Patterns.init(helper::register)));
		LOGGER.info("Luxof says you're welcome.");
	}

	private static boolean cannotTeleport(Entity entity) {
		return entity.getType().is(HexTags.Entities.CANNOT_TELEPORT);
	}

	public static void assertEntityMayBeTeleported(Entity teleportee) throws MishapImmuneEntity {
		if (cannotTeleport(teleportee))
			throw new MishapImmuneEntity(teleportee);
		if (teleportee.getType().is(HexTags.Entities.STICKY_TELEPORTERS)) {
			var immunePassengers = teleportee.getPassengers().stream()
				.filter(LesserTeleport::cannotTeleport).toList();
			if (!immunePassengers.isEmpty())
				throw new MishapImmuneEntity(immunePassengers.get(0));
		}
	}
}
