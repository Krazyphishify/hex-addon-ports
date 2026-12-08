package org.agent.hexstruction

import net.neoforged.api.distmarker.Dist
import net.neoforged.fml.ModContainer
import net.neoforged.fml.common.Mod
import net.neoforged.neoforge.client.gui.ConfigurationScreen
import net.neoforged.neoforge.client.gui.IConfigScreenFactory

/** Config screen (upstream: Cloth AutoConfig through Mod Menu / Forge's config button). */
@Mod(value = Hexstruction.MODID, dist = [Dist.CLIENT])
class HexstructionClient(container: ModContainer) {
    init {
        container.registerExtensionPoint(IConfigScreenFactory::class.java, IConfigScreenFactory { mc, parent -> ConfigurationScreen(container, parent) })
    }
}
