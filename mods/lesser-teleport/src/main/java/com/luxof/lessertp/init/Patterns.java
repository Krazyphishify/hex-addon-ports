package com.luxof.lessertp.init;

import at.petrak.hexcasting.api.casting.ActionRegistryEntry;
import at.petrak.hexcasting.api.casting.castables.Action;
import at.petrak.hexcasting.api.casting.math.HexDir;
import at.petrak.hexcasting.api.casting.math.HexPattern;
import com.luxof.lessertp.LesserTeleport;
import com.luxof.lessertp.actions.LesserTPAction;
import com.luxof.lessertp.actions.SimplerTPAction;
import net.minecraft.resources.ResourceLocation;

import java.util.function.BiConsumer;

public class Patterns {
	public static void init(BiConsumer<ResourceLocation, ActionRegistryEntry> sink) {
		register(sink, "lesser_tp", "edqdewqaeaq", HexDir.NORTH_EAST, new LesserTPAction());
		register(sink, "simpler_tp", "qqqqqwqqwqqeqqwqqqw", HexDir.NORTH_WEST, new SimplerTPAction());
	}

	private static void register(BiConsumer<ResourceLocation, ActionRegistryEntry> sink, String name, String signature, HexDir startDir, Action action) {
		sink.accept(ResourceLocation.fromNamespaceAndPath(LesserTeleport.MOD_ID, name),
			new ActionRegistryEntry(HexPattern.fromAngleString(signature, startDir), action));
	}
}
