package miyucomics.hexical.init

import at.petrak.hexcasting.api.client.ScryingLensOverlayRegistry
import at.petrak.hexcasting.api.misc.MediaConstants
import at.petrak.hexcasting.common.lib.HexItems
import com.mojang.datafixers.util.Pair
import miyucomics.hexical.feature.media_jar.MediaJarBlockEntity
import miyucomics.hexical.feature.media_jar.MediaJarBlockEntityRenderer
import miyucomics.hexical.feature.pedestal.PedestalBlockEntityRenderer
import miyucomics.hexical.init.HexicalBlocks.CARPETED_PEDESTAL_BLOCK_ENTITY
import miyucomics.hexical.init.HexicalBlocks.MEDIA_JAR_BLOCK
import miyucomics.hexical.init.HexicalBlocks.MEDIA_JAR_BLOCK_ENTITY
import miyucomics.hexical.init.HexicalBlocks.PEDESTAL_BLOCK_ENTITY
import miyucomics.hexical.init.HexicalBlocks.PERIWINKLE_FLOWER
import miyucomics.hexical.misc.TextUtilities
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers
import net.minecraft.world.item.ItemStack
import net.minecraft.network.chat.Component

object HexicalBlocksClient {
	// NeoForge: block entity renderers are registered in EntityRenderersEvent.RegisterRenderers
	fun registerRenderers(event: net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers) {
		event.registerBlockEntityRenderer(MEDIA_JAR_BLOCK_ENTITY, ::MediaJarBlockEntityRenderer)
		event.registerBlockEntityRenderer(PEDESTAL_BLOCK_ENTITY, ::PedestalBlockEntityRenderer)
		event.registerBlockEntityRenderer(CARPETED_PEDESTAL_BLOCK_ENTITY, ::PedestalBlockEntityRenderer)
	}

	fun clientInit() {
		@Suppress("DEPRECATION")
		net.minecraft.client.renderer.ItemBlockRenderTypes.setRenderLayer(MEDIA_JAR_BLOCK, RenderType.cutout())
		@Suppress("DEPRECATION")
		net.minecraft.client.renderer.ItemBlockRenderTypes.setRenderLayer(PERIWINKLE_FLOWER, RenderType.cutout())

		// Mage blocks (restored): each modifier adds its own line, e.g. "Energized: 7".
		ScryingLensOverlayRegistry.addDisplayer(HexicalBlocks.MAGE_BLOCK) { lines, _, pos, _, world, _ ->
			(world.getBlockEntity(pos) as? miyucomics.hexical.feature.mage_blocks.MageBlockEntity)?.addScryingLensLines(lines)
		}
		ScryingLensOverlayRegistry.addDisplayer(MEDIA_JAR_BLOCK) { lines, _, pos, _, world, _ ->
			val jar = world.getBlockEntity(pos) as MediaJarBlockEntity
			lines.add(Pair(ItemStack(HexItems.AMETHYST_DUST.get()), Component.translatable("hexcasting.tooltip.media", TextUtilities.DUST_AMOUNT.format(jar.getMedia().toFloat() / MediaConstants.DUST_UNIT.toFloat()))))
		}
	}
}