package miyucomics.hexical.feature.flora

import com.google.gson.JsonParser
import miyucomics.hexical.HexicalMain
import miyucomics.hexical.misc.InitHook
import miyucomics.hexical.neoforge.fabric.ResourceManagerHelper
import miyucomics.hexical.neoforge.fabric.SimpleSynchronousResourceReloadListener
import net.minecraft.world.level.block.Block
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.server.packs.resources.ResourceManager
import net.minecraft.server.packs.PackType
import net.minecraft.resources.ResourceLocation

object ConjureFloraUtils : InitHook() {
	val CONJURABLE_FLORA: HashMap<Block, Long> = HashMap()

	override fun init() {
		ResourceManagerHelper.get(PackType.SERVER_DATA).registerReloadListener(object : SimpleSynchronousResourceReloadListener {
			override fun getFabricId() = HexicalMain.id("flora")
			override fun reload(manager: ResourceManager) {
				CONJURABLE_FLORA.clear()
				manager.listResources("flora") { it.path.endsWith(".json") }.values.forEach { resource ->
					val json = resource.openAsReader().use { JsonParser.parseReader(it).asJsonObject }
					json.entrySet().forEach { (key, value) ->
						val id = ResourceLocation.tryParse(key) ?: return@forEach
						if (!BuiltInRegistries.BLOCK.containsKey(id))
							return@forEach
						CONJURABLE_FLORA[BuiltInRegistries.BLOCK.get(id)] = value.asLong
					}
				}
			}
		})
	}
}