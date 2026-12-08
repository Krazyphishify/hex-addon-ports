package miyucomics.hexical.feature.media_jar

import com.mojang.blaze3d.vertex.PoseStack
import miyucomics.hexical.init.HexicalBlocks
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.world.item.ItemDisplayContext
import net.minecraft.world.item.ItemStack
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent

// NeoForge 1.21.1 port: was a Fabric BuiltinItemRendererRegistry renderer; NeoForge uses a BEWLR via client item extensions
object MediaJarItemRenderer : BlockEntityWithoutLevelRenderer(Minecraft.getInstance().blockEntityRenderDispatcher, Minecraft.getInstance().entityModels) {
	override fun renderByItem(stack: ItemStack, mode: ItemDisplayContext, matrices: PoseStack, vertexConsumers: MultiBufferSource, light: Int, overlay: Int) {
		Minecraft.getInstance().blockRenderer.renderSingleBlock(HexicalBlocks.MEDIA_JAR_BLOCK.defaultBlockState(), matrices, vertexConsumers, light, overlay)
		val tag = MediaJarItem.getJarData(stack)
		val media = tag?.getLong("media") ?: 0
		MediaJarRenderer.renderFluid(matrices, vertexConsumers, media.toFloat() / MediaJarBlock.MAX_CAPACITY.toFloat())
	}
}

// Kept outside MediaJarItemRenderer so the renderer is only built on first use, once the game's models exist
object MediaJarItemExtensions {
	fun register(event: RegisterClientExtensionsEvent) {
		event.registerItem(object : IClientItemExtensions {
			override fun getCustomRenderer(): BlockEntityWithoutLevelRenderer = MediaJarItemRenderer
		}, HexicalBlocks.MEDIA_JAR_ITEM)
	}
}
