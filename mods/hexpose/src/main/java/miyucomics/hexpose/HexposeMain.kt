package miyucomics.hexpose

import at.petrak.hexcasting.common.lib.HexRegistries
import miyucomics.hexpose.iotas.*
import miyucomics.hexpose.utils.ChatHandler
import net.minecraft.resources.ResourceLocation
import net.neoforged.fml.ModContainer
import net.neoforged.fml.common.Mod
import net.neoforged.neoforge.common.NeoForge
import net.neoforged.neoforge.registries.RegisterEvent

@Mod(HexposeMain.MOD_ID)
class HexposeMain(container: ModContainer) {
	init {
		val modBus = container.eventBus!!
		modBus.addListener { event: RegisterEvent ->
			event.register(HexRegistries.IOTA_TYPE) { helper ->
				helper.register(id("biome"), BiomeIota.TYPE)
				helper.register(id("dimension"), DimensionIota.TYPE)
				helper.register(id("display"), DisplayIota.TYPE)
				helper.register(id("enchantment"), EnchantmentIota.TYPE)
				helper.register(id("status_effect"), StatusEffectIota.TYPE)
				helper.register(id("tag"), TagIota.TYPE)
			}
			event.register(HexRegistries.ACTION) { helper ->
				HexposeActions.init { name, entry -> helper.register(name, entry) }
			}
		}
		NeoForge.EVENT_BUS.addListener(ChatHandler::onChat)
	}

	companion object {
		const val MOD_ID = "hexpose"
		fun id(string: String): ResourceLocation = ResourceLocation.fromNamespaceAndPath(MOD_ID, string)
	}
}
