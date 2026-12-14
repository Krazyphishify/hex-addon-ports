package dev.tizu.hexcessible;

import me.shedaniel.autoconfig.AutoConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;

// NeoForge: replaces the Fabric ClientModInitializer and the Mod Menu integration
// (the settings screen is now the "Config" button in the Mods list).
@Mod(value = Hexcessible.MOD_ID, dist = Dist.CLIENT)
public class HexcessibleClient {

	public HexcessibleClient(ModContainer container) {
		container.registerExtensionPoint(IConfigScreenFactory.class, (modContainer, parent) -> {
			Hexcessible.cfg();
			return AutoConfig.getConfigScreen(HexcessibleConfig.class, parent).get();
		});

		NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingIn event) -> {
			// Port addition: lets players turn the join message off in the config.
			if (!Hexcessible.cfg().showExperimentalWarning) return;
			var url = "https://g.tizu.dev/hexcessible/@issues";
			event.getPlayer().displayClientMessage(
				Component.empty()
					.append(
						Component.literal("[!] ").setStyle(
							Style.EMPTY.withColor(ChatFormatting.RED)
						)
					)
					.append("This is an experimental build of ")
					.append(
						Component.literal("Hexcessible").setStyle(
							Style.EMPTY.withColor(ChatFormatting.LIGHT_PURPLE)
						)
					)
					.append(". Please report any issues you encounter ")
					.append(
						Component.literal("here").setStyle(
							Style.EMPTY.withColor(ChatFormatting.BLUE)
								.withUnderlined(true)
								.withClickEvent(
									new ClickEvent(
										ClickEvent.Action.OPEN_URL,
										url
									)
								)
						)
					)
					.append(Component.literal(".")),
				false
			);
		});
	}
}
