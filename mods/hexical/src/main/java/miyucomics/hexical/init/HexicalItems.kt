package miyucomics.hexical.init

import at.petrak.hexcasting.api.utils.putCompound
import at.petrak.hexcasting.common.items.ItemStaff
import miyucomics.hexical.HexicalMain
import miyucomics.hexical.feature.animated_scrolls.AnimatedScrollItem
import miyucomics.hexical.feature.babelbug.BabelbugItem
import miyucomics.hexical.feature.confection.HexburstItem
import miyucomics.hexical.feature.confection.HextitoItem
import miyucomics.hexical.feature.curio.CurioItem
import miyucomics.hexical.feature.driver_dot.DriverDotItem
import miyucomics.hexical.feature.genie_lamp.ArchLampItem
import miyucomics.hexical.feature.genie_lamp.HandLampItem
import miyucomics.hexical.feature.grimoire.GrimoireItem
import miyucomics.hexical.feature.media_jar.MediaJarBlock
import miyucomics.hexical.feature.periwinkle.LeiItem
import net.minecraft.world.food.FoodProperties
import net.minecraft.world.item.Item
import net.minecraft.world.item.Item.Properties
import net.minecraft.world.item.CreativeModeTab
import net.minecraft.world.item.ItemStack
import net.minecraft.nbt.CompoundTag
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.Registry
import net.minecraft.resources.ResourceKey
import net.minecraft.core.registries.Registries
import net.minecraft.tags.TagKey
import net.minecraft.network.chat.Component

object HexicalItems {
	private val HEXICAL_GROUP_KEY: ResourceKey<CreativeModeTab> = ResourceKey.create(net.minecraft.core.registries.Registries.CREATIVE_MODE_TAB, HexicalMain.id("general"))
	val CAN_NOT_MAGE_MOUTH_TAG: TagKey<Item> = TagKey.create(net.minecraft.core.registries.Registries.ITEM, HexicalMain.id("can_not_mage_mouth"))

	private fun <T : Item> registerItem(path: String, item: T): T {
		val id = HexicalMain.id(path)
		miyucomics.hexical.neoforge.HexicalRegistrar.register(BuiltInRegistries.ITEM, id, item)
		return item
	}

	@JvmField val HAND_LAMP_ITEM = registerItem("hand_lamp", HandLampItem)
	@JvmField val ARCH_LAMP_ITEM = registerItem("arch_lamp", ArchLampItem)

	val GRIMOIRE_ITEM = registerItem("grimoire", GrimoireItem)
	val COPPER_DRIVER_DOT_ITEM = registerItem("copper_driver_dot", DriverDotItem(true))
	val IRON_DRIVER_DOT_ITEM = registerItem("iron_driver_dot", DriverDotItem(true))
	val GOLD_DRIVER_DOT_ITEM = registerItem("gold_driver_dot", DriverDotItem(true))
	val NETHERITE_DRIVER_DOT_ITEM = registerItem("netherite_driver_dot", DriverDotItem(false))

	val BABELBUG_ITEM = registerItem("babelbug", BabelbugItem)

	val MEDIA_LOG_ITEM = registerItem("media_log", miyucomics.hexical.feature.media_log.MediaLogItem)

	val SMALL_ANIMATED_SCROLL_ITEM = registerItem("animated_scroll_small", AnimatedScrollItem(1))
	val MEDIUM_ANIMATED_SCROLL_ITEM = registerItem("animated_scroll_medium", AnimatedScrollItem(2))
	val LARGE_ANIMATED_SCROLL_ITEM = registerItem("animated_scroll_large", AnimatedScrollItem(3))

	val HEX_GUMMY = registerItem("hex_gummy", Item(Properties().food(FoodProperties.Builder().nutrition(2).saturationModifier(0.5f).alwaysEdible().fast().build())))
	@JvmField val HEXBURST_ITEM = registerItem("hexburst", HexburstItem)
	val HEXTITO_ITEM = registerItem("hextito", HextitoItem)

	@JvmField
	val LEI = registerItem("lei", LeiItem)
	private val GAUNTLET_STAFF = registerItem("gauntlet_staff", ItemStaff(Properties().stacksTo(1)))
	private val LIGHTNING_ROD_STAFF = registerItem("lightning_rod_staff", ItemStaff(Properties().stacksTo(1)))

	val CURIO_NAMES: List<String> = listOf("bismuth", "clover", "compass", "conch", "cube", "flute", "handbell", "heart", "interlock", "key", "staff", "charm", "strange", "beauty", "truth", "up", "down")
	val CURIOS: List<Item> = CURIO_NAMES.map { registerItem("curio_$it", CurioItem.getCurioFromName(it)) }
	@JvmField val CURIO_COMPASS = CURIOS[CURIO_NAMES.indexOf("compass")]
	@JvmField val CURIO_FLUTE = CURIOS[CURIO_NAMES.indexOf("flute")]
	@JvmField val CURIO_HANDBELL = CURIOS[CURIO_NAMES.indexOf("handbell")]
	@JvmField val CURIO_STAFF = CURIOS[CURIO_NAMES.indexOf("staff")]

	val PLUSHIE_NAMES: List<String> = listOf("hexxy", "irissy", "trixxy", "pentxxy", "quadxxy", "thothy", "flexxy")
	val PLUSHIES: List<Item> = PLUSHIE_NAMES.map { registerItem("plush_$it", Item(Properties().stacksTo(1))) }
	@JvmStatic
	fun randomPlush() = ItemStack(PLUSHIES.random())

	val HEXICAL_GROUP: CreativeModeTab = CreativeModeTab.builder()
		.icon { ItemStack(CURIO_COMPASS) }
		.title(Component.translatable("itemGroup.hexical.general"))
		.displayItems { _, entries ->
			entries.accept(ItemStack(HAND_LAMP_ITEM))
			entries.accept(ItemStack(ARCH_LAMP_ITEM))

			entries.accept(ItemStack(HEX_GUMMY))

			entries.accept(ItemStack(GRIMOIRE_ITEM))
			entries.accept(ItemStack(COPPER_DRIVER_DOT_ITEM))
			entries.accept(ItemStack(IRON_DRIVER_DOT_ITEM))
			entries.accept(ItemStack(GOLD_DRIVER_DOT_ITEM))
			entries.accept(ItemStack(NETHERITE_DRIVER_DOT_ITEM))

			entries.accept(ItemStack(BABELBUG_ITEM))
			entries.accept(ItemStack(MEDIA_LOG_ITEM))
			entries.accept(ItemStack(SMALL_ANIMATED_SCROLL_ITEM))
			entries.accept(ItemStack(MEDIUM_ANIMATED_SCROLL_ITEM))
			entries.accept(ItemStack(LARGE_ANIMATED_SCROLL_ITEM))

			entries.accept(ItemStack(LEI))
			entries.accept(ItemStack(GAUNTLET_STAFF))
			entries.accept(ItemStack(LIGHTNING_ROD_STAFF))

			entries.accept(ItemStack(HexicalBlocks.MEDIA_JAR_ITEM).also {
				// 1.21: BlockEntityTag became the minecraft:block_entity_data component (needs the BE id)
				val compound = CompoundTag()
				compound.putLong("media", MediaJarBlock.MAX_CAPACITY)
				compound.putString("id", "hexical:media_jar")
				it.set(net.minecraft.core.component.DataComponents.BLOCK_ENTITY_DATA, net.minecraft.world.item.component.CustomData.of(compound))
			})
			entries.accept(ItemStack(HexicalBlocks.HEX_CANDLE_ITEM))
			entries.accept(ItemStack(HexicalBlocks.CASTING_CARPET_ITEM))
			entries.accept(ItemStack(HexicalBlocks.SENTINEL_BED_ITEM))
			entries.accept(ItemStack(HexicalBlocks.PERIWINKLE_FLOWER_ITEM))

			CURIOS.forEach { entries.accept(it) }
			PLUSHIES.forEach { entries.accept(it) }
			entries.accept(ItemStack(HexicalBlocks.PEDESTAL_ITEM))
			HexicalBlocks.PEDESTAL_BLOCK_ITEMS.forEach { entries.accept(it) }
		}
		.build()

	fun init() {
		miyucomics.hexical.neoforge.HexicalRegistrar.register(BuiltInRegistries.CREATIVE_MODE_TAB, HEXICAL_GROUP_KEY, HEXICAL_GROUP)
	}
}