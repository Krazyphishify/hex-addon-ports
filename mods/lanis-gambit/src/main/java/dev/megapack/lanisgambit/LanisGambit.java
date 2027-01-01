package dev.megapack.lanisgambit;

import at.petrak.hexcasting.api.casting.ActionRegistryEntry;
import at.petrak.hexcasting.api.casting.math.HexDir;
import at.petrak.hexcasting.api.casting.math.HexPattern;
import at.petrak.hexcasting.common.lib.HexRegistries;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.RegisterEvent;

/**
 * Lani's Gambit from Hexic (by poollovernathan, LGPL-3.0-or-later), on its own, for NeoForge 1.21.1.
 * Same pattern as Hexic, so notes and spellbooks match.
 */
@Mod(LanisGambit.MOD_ID)
public class LanisGambit {
	public static final String MOD_ID = "lanisgambit";

	public LanisGambit(IEventBus modBus) {
		modBus.addListener((RegisterEvent event) -> event.register(HexRegistries.ACTION, helper ->
			helper.register(ResourceLocation.fromNamespaceAndPath(MOD_ID, "staffcast"),
				new ActionRegistryEntry(HexPattern.fromAngleString("wwwedqdqdqdqdqdwdeaqq", HexDir.NORTH_EAST), new OpStaffcast()))));
	}
}
