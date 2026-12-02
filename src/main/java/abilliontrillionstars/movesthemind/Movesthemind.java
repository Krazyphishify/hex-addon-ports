package abilliontrillionstars.movesthemind;

import abilliontrillionstars.movesthemind.casting.MovesthemindPatterns;
import at.petrak.hexcasting.common.lib.HexRegistries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.RegisterEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(Movesthemind.MOD_ID)
public class Movesthemind {
	public static final String MOD_ID = "movesthemind";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public Movesthemind(IEventBus modBus) {
		modBus.addListener((RegisterEvent event) ->
			event.register(HexRegistries.ACTION, helper -> MovesthemindPatterns.register(helper::register)));
	}
}
