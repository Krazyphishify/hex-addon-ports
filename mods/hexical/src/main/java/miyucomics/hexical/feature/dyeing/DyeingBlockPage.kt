package miyucomics.hexical.feature.dyeing

import miyucomics.hexical.feature.patchouli.PageUtils
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.BaseEntityBlock
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.ResourceLocation
import net.minecraft.core.BlockPos

class DyeingBlockPage : AbstractDyeingPage<BlockBundle>() {
	override fun parseProvided(name: String): BlockBundle {
		val block = BuiltInRegistries.BLOCK.get(ResourceLocation.parse(name))
		val state = block.defaultBlockState()
		val entity = if (block is BaseEntityBlock) block.newBlockEntity(BlockPos.ZERO, state) else null
		Minecraft.getInstance().level?.let { entity?.setLevel(it) }
		return BlockBundle(state, entity)
	}

	override fun renderCustom(graphics: GuiGraphics, thing: BlockBundle, x: Int, y: Int, mouseX: Int, mouseY: Int, tickDelta: Float) {
		PageUtils.renderBlock(graphics, thing.state, thing.entity, x, y, 10f, tickDelta)
	}
}

data class BlockBundle(val state: BlockState, val entity: BlockEntity?)