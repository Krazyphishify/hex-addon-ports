package miyucomics.hexical.feature.animated_scrolls

import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.iota.PatternIota
import at.petrak.hexcasting.api.item.IotaHolderItem
import at.petrak.hexcasting.common.blocks.akashic.BlockEntityAkashicBookshelf
import at.petrak.hexcasting.common.lib.HexSounds
import miyucomics.hexical.neoforge.customTag
import miyucomics.hexical.neoforge.editTag
import miyucomics.hexical.neoforge.getCompound
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.sounds.SoundSource
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.tooltip.TooltipComponent
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.context.UseOnContext
import net.minecraft.world.level.gameevent.GameEvent
import java.util.Optional

/*
 * NeoForge 1.21.1 port: restored from upstream before 740795122. The pattern, state, color and glow stay in the
 * stack's custom data under upstream's keys; the pattern is encoded with Hex 0.12's HexPattern codec.
 */
class AnimatedScrollItem(private val size: Int) : Item(Properties()), IotaHolderItem {
	private fun mayPlace(player: Player, side: Direction, stack: ItemStack, pos: BlockPos) = !side.axis.isVertical && player.mayUseItemAt(pos, side, stack)

	override fun useOn(context: UseOnContext): InteractionResult {
		val player = context.player
		val stack = context.itemInHand
		val world = context.level

		val bookshelf = world.getBlockEntity(context.clickedPos)
		if (bookshelf is BlockEntityAkashicBookshelf) {
			val key = bookshelf.pattern
			if (key != null) {
				if (!world.isClientSide) {
					world.playSound(null, context.clickedPos, HexSounds.SCROLL_SCRIBBLE.value(), SoundSource.BLOCKS, 1f, 1f)
					writeDatum(stack, PatternIota(key))
				}
				return InteractionResult.sidedSuccess(world.isClientSide)
			}
		}

		val direction = context.clickedFace
		val position = context.clickedPos.relative(direction)
		if (player != null && !mayPlace(player, direction, stack, position))
			return InteractionResult.FAIL

		val tag = stack.customTag
		val scroll = AnimatedScrollEntity(world, position, direction, size, stack.copyWithCount(1))
		if (tag != null) {
			scroll.setPatternAndUpdate(AnimatedScrollEntity.patternFromTag(stack.getCompound("pattern")))
			scroll.setState(tag.getInt("state"))
			if (tag.getBoolean("glow"))
				scroll.toggleGlow()
			if (tag.contains("color"))
				scroll.setColor(tag.getInt("color"))
		}

		if (!scroll.survives())
			return InteractionResult.CONSUME

		if (!world.isClientSide) {
			scroll.playPlacementSound()
			world.gameEvent(player, GameEvent.ENTITY_PLACE, scroll.position())
			world.addFreshEntity(scroll)
		}
		stack.shrink(1)
		return InteractionResult.sidedSuccess(world.isClientSide)
	}

	override fun getTooltipImage(stack: ItemStack): Optional<TooltipComponent> {
		val pattern = AnimatedScrollEntity.patternFromTag(stack.getCompound("pattern")) ?: return Optional.empty()
		val tag = stack.customTag!!
		val color = if (tag.contains("color")) tag.getInt("color") else AnimatedScrollEntity.DEFAULT_COLOR
		return Optional.of(AnimatedPatternTooltip(color, pattern, tag.getInt("state")))
	}

	override fun readIota(stack: ItemStack): Iota? = AnimatedScrollEntity.patternFromTag(stack.getCompound("pattern"))?.let(::PatternIota)

	override fun writeable(stack: ItemStack) = true

	override fun canWrite(stack: ItemStack, iota: Iota?) = if (iota == null) stack.getCompound("pattern") != null else iota is PatternIota

	override fun writeDatum(stack: ItemStack, iota: Iota?) {
		if (iota == null)
			stack.editTag { it.remove("pattern") }
		else
			stack.editTag { it.put("pattern", AnimatedScrollEntity.patternToTag((iota as PatternIota).pattern)) }
	}
}
