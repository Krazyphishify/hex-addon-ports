package abilliontrillionstars.hextended;

import abilliontrillionstars.hextended.items.DrawingOrbAmbit;
import abilliontrillionstars.hextended.registry.HextendedStavesComponents;
import abilliontrillionstars.hextended.registry.HextendedStavesCreativeTabs;
import abilliontrillionstars.hextended.registry.HextendedStavesItems;
import abilliontrillionstars.hextended.registry.HextendedStavesRecipes;
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(HextendedStaves.MOD_ID)
public class HextendedStaves {
	public static final String MOD_ID = "hextended";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public HextendedStaves(IEventBus modBus) {
		CastingEnvironment.addCreateEventListener((castenv, image) -> castenv.addExtension(new DrawingOrbAmbit(castenv)));

		// Upstream registered through Fabric's Registry.register at init; on NeoForge the item classes are
		// only loaded inside RegisterEvent, while the registries are open.
		modBus.addListener((RegisterEvent event) -> {
			event.register(Registries.DATA_COMPONENT_TYPE, helper -> HextendedStavesComponents.register(helper::register));
			event.register(Registries.ITEM, helper -> HextendedStavesItems.registerItems((item, id) -> helper.register(id, item)));
			event.register(Registries.CREATIVE_MODE_TAB, helper -> HextendedStavesCreativeTabs.registerCreativeTabs((tab, id) -> helper.register(id, tab)));
			event.register(Registries.RECIPE_SERIALIZER, helper -> HextendedStavesRecipes.registerSerializers((rs, id) -> helper.register(id, rs)));
		});

		// Upstream shipped this pack but never registered it. Offered as an optional built-in resource pack
		// (off by default) in the Resource Packs menu.
		modBus.addListener((AddPackFindersEvent event) -> event.addPackFinders(
			resloc("resourcepacks/staff_name_tweaks"), PackType.CLIENT_RESOURCES,
			Component.literal("Hextended: Staff Name Tweaks"), PackSource.BUILT_IN, false, Pack.Position.TOP));
	}

	public static ResourceLocation resloc(String string) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, string);
	}
}
