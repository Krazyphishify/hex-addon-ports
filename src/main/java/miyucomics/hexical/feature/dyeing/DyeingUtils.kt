package miyucomics.hexical.feature.dyeing

import miyucomics.hexical.neoforge.customTag
import com.google.gson.JsonParser
import miyucomics.hexical.HexicalMain
import miyucomics.hexical.misc.InitHook
import miyucomics.hexical.neoforge.fabric.ResourceManagerHelper
import miyucomics.hexical.neoforge.fabric.SimpleSynchronousResourceReloadListener
import net.minecraft.world.level.block.Block
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.Registry
import net.minecraft.server.packs.resources.ResourceManager
import net.minecraft.server.packs.PackType
import net.minecraft.resources.ResourceLocation

object DyeingUtils : InitHook() {
	private val blocks = DyeRegistryWrapper(BuiltInRegistries.BLOCK, "dyeing/block")
	private val items = DyeRegistryWrapper(BuiltInRegistries.ITEM, "dyeing/item")

	fun getDye(block: Block) = blocks.dyeOf(block)
	fun getDye(item: Item): DyeOption? = items.dyeOf(item) ?: (item as? BlockItem)?.let { blocks.dyeOf(it.block) }

	fun getResult(block: Block, dye: DyeOption) = blocks.convert(block, dye)
	fun getResult(stack: ItemStack, dye: DyeOption): ItemStack? {
		val item = items.convert(stack.item, dye)
			?: (stack.item as? BlockItem)?.let { blocks.convert(it.block, dye) }?.asItem()
			?: return null
		return stack.transmuteCopy(item, stack.count)
	}

	override fun init() {
		ResourceManagerHelper.get(PackType.SERVER_DATA).registerReloadListener(object : SimpleSynchronousResourceReloadListener {
			override fun getFabricId() = HexicalMain.id("dyes")
			override fun reload(manager: ResourceManager) {
				blocks.reload(manager)
				items.reload(manager)
			}
		})
	}
}

private class DyeRegistryWrapper<T : Any>(private val registry: Registry<T>, private val folder: String) {
	private val dyes = mutableMapOf<T, DyeOption>()
	private val families = mutableMapOf<T, Map<DyeOption, T>>()

	fun dyeOf(thing: T): DyeOption? = dyes[thing]
	fun convert(thing: T, dye: DyeOption): T? = families[thing]?.get(dye)

	fun reload(manager: ResourceManager) {
		dyes.clear()
		families.clear()
		manager.listResources(folder) { it.path.endsWith(".json") }.values.forEach { resource ->
			val json = resource.openAsReader().use { JsonParser.parseReader(it).asJsonObject }
			val family = json.entrySet().mapNotNull { (key, value) ->
				val dye = DyeOption.fromKey(key) ?: return@mapNotNull null
				val id = ResourceLocation.tryParse(value.asString) ?: return@mapNotNull null
				val thing = registry.getOptional(id).orElse(null) ?: return@mapNotNull null
				dye to thing
			}.toMap()

			family.forEach { (dye, thing) ->
				dyes[thing] = dye
				families[thing] = family
			}
		}
	}
}