package miyucomics.hexical.init

import miyucomics.hexical.feature.mage_blocks.MageBlock
import miyucomics.hexical.feature.mage_blocks.MageBlockEntity

import miyucomics.hexical.HexicalMain
import miyucomics.hexical.feature.hex_candle.HexCandleBlock
import miyucomics.hexical.feature.hex_candle.HexCandleBlockEntity
import miyucomics.hexical.feature.hex_candle.HexCandleCakeBlock
import miyucomics.hexical.feature.hex_candle.HexCandleCakeBlockEntity
import miyucomics.hexical.feature.media_jar.MediaJarBlock
import miyucomics.hexical.feature.media_jar.MediaJarBlockEntity
import miyucomics.hexical.feature.media_jar.MediaJarItem
import miyucomics.hexical.feature.pedestal.CarpetedPedestalBlock
import miyucomics.hexical.feature.pedestal.CarpetedPedestalBlockEntity
import miyucomics.hexical.feature.pedestal.PedestalBlock
import miyucomics.hexical.feature.pedestal.PedestalBlockEntity
import miyucomics.hexical.feature.sentinel_bed.SentinelBedBlock
import net.minecraft.world.level.block.state.BlockBehaviour.Properties
import net.minecraft.world.level.block.WoolCarpetBlock
import net.minecraft.world.level.block.PinkPetalsBlock
import net.minecraft.world.level.material.MapColor
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.material.PushReaction
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.Item
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.Registry
import net.minecraft.world.level.block.SoundType
import net.minecraft.world.item.DyeColor

object HexicalBlocks {
	val HEX_CANDLE_BLOCK: HexCandleBlock = HexCandleBlock()
	val HEX_CANDLE_CAKE_BLOCK: HexCandleCakeBlock = HexCandleCakeBlock()

	val MEDIA_JAR_BLOCK: MediaJarBlock = MediaJarBlock()

	@JvmField
	val CASTING_CARPET = WoolCarpetBlock(DyeColor.PURPLE, Properties.of().mapColor(MapColor.COLOR_PURPLE).strength(0.1f).sound(SoundType.WOOL).ignitedByLava())
	val CASTING_CARPET_ITEM = BlockItem(CASTING_CARPET, Item.Properties())

	@JvmField
	val SENTINEL_BED_BLOCK = SentinelBedBlock()

	val PERIWINKLE_FLOWER = PinkPetalsBlock(Properties.of().mapColor(MapColor.COLOR_PURPLE).noCollission().sound(SoundType.PINK_PETALS).pushReaction(PushReaction.DESTROY))
	val PERIWINKLE_FLOWER_ITEM = BlockItem(PERIWINKLE_FLOWER, Item.Properties())

	val MEDIA_JAR_ITEM = MediaJarItem()
	val HEX_CANDLE_ITEM = BlockItem(HEX_CANDLE_BLOCK, Item.Properties())
	val SENTINEL_BED_ITEM = BlockItem(SENTINEL_BED_BLOCK, Item.Properties())

	val HEX_CANDLE_BLOCK_ENTITY: BlockEntityType<HexCandleBlockEntity> = BlockEntityType.Builder.of(::HexCandleBlockEntity, HEX_CANDLE_BLOCK).build(null)
	val HEX_CANDLE_CAKE_BLOCK_ENTITY: BlockEntityType<HexCandleCakeBlockEntity> = BlockEntityType.Builder.of(::HexCandleCakeBlockEntity, HEX_CANDLE_CAKE_BLOCK).build(null)
	val MEDIA_JAR_BLOCK_ENTITY: BlockEntityType<MediaJarBlockEntity> = BlockEntityType.Builder.of(::MediaJarBlockEntity, MEDIA_JAR_BLOCK).build(null)

	// Restored (removed upstream in 6975c3afa)
	@JvmField val MAGE_BLOCK: MageBlock = MageBlock()
	val MAGE_BLOCK_ITEM = BlockItem(MAGE_BLOCK, Item.Properties())
	@JvmField val MAGE_BLOCK_ENTITY: BlockEntityType<MageBlockEntity> = BlockEntityType.Builder.of(::MageBlockEntity, MAGE_BLOCK).build(null)

	val PEDESTAL_BLOCK = PedestalBlock()
	val PEDESTAL_ITEM = BlockItem(PEDESTAL_BLOCK, Item.Properties())
	val PEDESTAL_BLOCK_ENTITY: BlockEntityType<PedestalBlockEntity> = BlockEntityType.Builder.of({ pos, state -> PedestalBlockEntity(PEDESTAL_BLOCK_ENTITY, pos, state) }, PEDESTAL_BLOCK).build(null)
	lateinit var CARPETED_PEDESTAL_BLOCK_ENTITY: BlockEntityType<CarpetedPedestalBlockEntity>

	val PEDESTAL_BLOCKS: MutableList<Pair<String, PedestalBlock>> = mutableListOf()
	val PEDESTAL_BLOCK_ITEMS: MutableList<BlockItem> = mutableListOf()

	fun init() {
		miyucomics.hexical.neoforge.HexicalRegistrar.register(BuiltInRegistries.BLOCK, HexicalMain.id("hex_candle"), HEX_CANDLE_BLOCK)
		miyucomics.hexical.neoforge.HexicalRegistrar.register(BuiltInRegistries.BLOCK, HexicalMain.id("hex_candle_cake"), HEX_CANDLE_CAKE_BLOCK)
		miyucomics.hexical.neoforge.HexicalRegistrar.register(BuiltInRegistries.BLOCK, HexicalMain.id("media_jar"), MEDIA_JAR_BLOCK)
		miyucomics.hexical.neoforge.HexicalRegistrar.register(BuiltInRegistries.BLOCK, HexicalMain.id("sentinel_bed"), SENTINEL_BED_BLOCK)
		miyucomics.hexical.neoforge.HexicalRegistrar.register(BuiltInRegistries.BLOCK, HexicalMain.id("periwinkle"), PERIWINKLE_FLOWER)
		miyucomics.hexical.neoforge.HexicalRegistrar.register(BuiltInRegistries.BLOCK, HexicalMain.id("casting_carpet"), CASTING_CARPET)

		miyucomics.hexical.neoforge.HexicalRegistrar.register(BuiltInRegistries.ITEM, HexicalMain.id("hex_candle"), HEX_CANDLE_ITEM)
		miyucomics.hexical.neoforge.HexicalRegistrar.register(BuiltInRegistries.ITEM, HexicalMain.id("sentinel_bed"), SENTINEL_BED_ITEM)
		miyucomics.hexical.neoforge.HexicalRegistrar.register(BuiltInRegistries.ITEM, HexicalMain.id("media_jar"), MEDIA_JAR_ITEM)
		miyucomics.hexical.neoforge.HexicalRegistrar.register(BuiltInRegistries.ITEM, HexicalMain.id("periwinkle"), PERIWINKLE_FLOWER_ITEM)
		miyucomics.hexical.neoforge.HexicalRegistrar.register(BuiltInRegistries.ITEM, HexicalMain.id("casting_carpet"), CASTING_CARPET_ITEM)

		miyucomics.hexical.neoforge.HexicalRegistrar.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, HexicalMain.id("hex_candle"), HEX_CANDLE_BLOCK_ENTITY)
		miyucomics.hexical.neoforge.HexicalRegistrar.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, HexicalMain.id("hex_candle_cake"), HEX_CANDLE_CAKE_BLOCK_ENTITY)
		miyucomics.hexical.neoforge.HexicalRegistrar.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, HexicalMain.id("media_jar"), MEDIA_JAR_BLOCK_ENTITY)

		miyucomics.hexical.neoforge.HexicalRegistrar.register(BuiltInRegistries.BLOCK, HexicalMain.id("mage_block"), MAGE_BLOCK)
		miyucomics.hexical.neoforge.HexicalRegistrar.register(BuiltInRegistries.ITEM, HexicalMain.id("mage_block"), MAGE_BLOCK_ITEM)
		miyucomics.hexical.neoforge.HexicalRegistrar.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, HexicalMain.id("mage_block"), MAGE_BLOCK_ENTITY)

		PEDESTAL_BLOCKS.add(Pair("pedestal", PEDESTAL_BLOCK))
		miyucomics.hexical.neoforge.HexicalRegistrar.register(BuiltInRegistries.BLOCK, HexicalMain.id("pedestal"), PEDESTAL_BLOCK)
		miyucomics.hexical.neoforge.HexicalRegistrar.register(BuiltInRegistries.ITEM, HexicalMain.id("pedestal"), PEDESTAL_ITEM)
		miyucomics.hexical.neoforge.HexicalRegistrar.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, HexicalMain.id("pedestal"), PEDESTAL_BLOCK_ENTITY)

		DyeColor.entries.forEach { color ->
			val name = color.getName() + "_carpeted_pedestal"
			val id = HexicalMain.id(name)
			val block = CarpetedPedestalBlock()
			miyucomics.hexical.neoforge.HexicalRegistrar.register(BuiltInRegistries.BLOCK, id, block)
			PEDESTAL_BLOCKS.add(Pair(name, block))
			PEDESTAL_BLOCK_ITEMS.add(miyucomics.hexical.neoforge.HexicalRegistrar.register(BuiltInRegistries.ITEM, id, BlockItem(block, Item.Properties())))
		}

		CARPETED_PEDESTAL_BLOCK_ENTITY = miyucomics.hexical.neoforge.HexicalRegistrar.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, HexicalMain.id("carpeted_pedestal"), BlockEntityType.Builder.of(::CarpetedPedestalBlockEntity, *PEDESTAL_BLOCKS.map { (_, block) -> block }.toTypedArray()).build(null))
	}
}