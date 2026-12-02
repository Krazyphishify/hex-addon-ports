package abilliontrillionstars.hextended.client;

import abilliontrillionstars.hextended.HextendedStaves;
import abilliontrillionstars.hextended.items.ItemDrawingOrb;
import abilliontrillionstars.hextended.registry.HextendedStavesItems;
import at.petrak.hexcasting.client.render.GaslightingTracker;
import at.petrak.hexcasting.common.lib.HexDataComponents;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.world.item.Item;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;

import static at.petrak.hexcasting.client.RegisterClientStuff.makeIotaStorageColorizer;

@Mod(value = HextendedStaves.MOD_ID, dist = Dist.CLIENT)
public class HextendedStavesClient
{
	public HextendedStavesClient(IEventBus modBus)
	{
		modBus.addListener((FMLClientSetupEvent event) -> event.enqueueWork(() -> {
			registerDrawingOrbOverlay(HextendedStavesItems.DRAWING_ORB);
			registerGaslight4(HextendedStavesItems.EXTENDED_QUENCHED_STAFF);
		}));
		modBus.addListener((RegisterColorHandlersEvent.Item event) ->
			event.register(makeIotaStorageColorizer(HextendedStavesItems.DRAWING_ORB::getColor), HextendedStavesItems.DRAWING_ORB));
	}

	private static void registerGaslight4(Item item)
	{
		ItemProperties.register(item, GaslightingTracker.GASLIGHTING_PRED,
			(stack, level, holder, holderID) -> Math.abs(GaslightingTracker.getGaslightingAmount() % 4));
	}

	// 0 = empty, 1 = holds an iota, 2 = sealed
	private static void registerDrawingOrbOverlay(ItemDrawingOrb item)
	{
		ItemProperties.register(item, ItemDrawingOrb.OVERLAY_PRED, (stack, level, holder, holderID) -> {
			if (item.readIota(stack) == null && !stack.has(HexDataComponents.VISUAL_OVERRIDE.get()))
				return 0;
			if (!ItemDrawingOrb.isSealed(stack))
				return 1;
			return 2;
		});
	}
}
