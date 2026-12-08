package miyucomics.hexical.feature.patchouli

import com.google.gson.annotations.SerializedName
import com.mojang.blaze3d.systems.RenderSystem
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.BaseEntityBlock
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.commands.arguments.blocks.BlockStateParser
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.BlockPos
import net.minecraft.world.level.Level
import vazkii.patchouli.client.book.BookContentsBuilder
import vazkii.patchouli.client.book.BookEntry
import vazkii.patchouli.client.book.gui.GuiBook
import vazkii.patchouli.client.book.page.abstr.PageWithText

class BlockPage : PageWithText() {
	@SerializedName("block")
	var blockId: String? = null
	@Transient private var state: BlockState = Blocks.AIR.defaultBlockState()
	@Transient private var entity: BlockEntity? = null

	override fun build(level: Level, entry: BookEntry, builder: BookContentsBuilder, pageNum: Int) {
		super.build(level, entry, builder, pageNum)
		val parsedBlock = BlockStateParser.parseForBlock(BuiltInRegistries.BLOCK.asLookup(), blockId!!, true)
		val block = parsedBlock.blockState.block
		state = parsedBlock.blockState
		if (block is BaseEntityBlock) {
			this.entity = block.newBlockEntity(BlockPos.ZERO, state)
			this.entity?.setLevel(level)
		}
	}

	override fun render(graphics: GuiGraphics, mouseX: Int, mouseY: Int, pticks: Float) {
		RenderSystem.enableBlend()
		RenderSystem.setShaderColor(1f, 1f, 1f, 1f)
		super.render(graphics, mouseX, mouseY, pticks)
		PageUtils.renderBlock(graphics, state, null, GuiBook.PAGE_WIDTH / 2, 20, 20f, pticks)
	}

	override fun getTextHeight() = 45
}