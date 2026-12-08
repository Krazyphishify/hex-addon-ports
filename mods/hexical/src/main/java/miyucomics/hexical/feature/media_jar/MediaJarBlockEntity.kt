package miyucomics.hexical.feature.media_jar

import net.minecraft.core.HolderLookup
import at.petrak.hexcasting.api.addldata.ADMediaHolder
import at.petrak.hexcasting.api.utils.putCompound
import at.petrak.hexcasting.api.utils.serializeToNBT
import miyucomics.hexical.feature.transmuting.TransmutationResult
import miyucomics.hexical.feature.transmuting.TransmutingHelper
import miyucomics.hexical.init.HexicalBlocks
import miyucomics.hexical.init.HexicalSounds
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.Container
import net.minecraft.world.item.ItemStack
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket
import net.minecraft.sounds.SoundSource
import net.minecraft.core.BlockPos
import kotlin.math.max
import kotlin.math.min

class MediaJarBlockEntity(pos: BlockPos, state: BlockState) : BlockEntity(HexicalBlocks.MEDIA_JAR_BLOCK_ENTITY, pos, state), Container, ADMediaHolder {
	private var media: Long = 0
	private var heldStack = ItemStack.EMPTY

	override fun canRecharge() = true
	override fun canProvide() = true
	override fun canConstructBattery() = true
	override fun getConsumptionPriority() = 10000
	override fun getMedia() = this.media
	override fun getMaxMedia() = MediaJarBlock.MAX_CAPACITY
	override fun setMedia(media: Long) {
		this.media = max(min(media, MediaJarBlock.MAX_CAPACITY), 0)
		setChanged()
		if (!level!!.isClientSide)
			level!!.sendBlockUpdated(blockPos, blockState, blockState, Block.UPDATE_ALL)
	}

	fun insertMedia(media: Long): Long {
		val currentMedia = this.media
		setMedia(currentMedia + media)
		return this.getMedia() - currentMedia
	}
	fun withdrawMedia(media: Long): Boolean {
		if (getMedia() >= media) {
			setMedia(getMedia() - media)
			return true
		} else {
			setMedia(0)
			return false
		}
	}

	override fun saveAdditional(nbt: CompoundTag, registries: HolderLookup.Provider) {
		nbt.putLong("media", media)
		nbt.put("heldStack", heldStack.saveOptional(registries))
	}

	override fun loadAdditional(nbt: CompoundTag, registries: HolderLookup.Provider) {
		this.media = nbt.getLong("media")
		this.heldStack = ItemStack.parseOptional(registries, nbt.getCompound("heldStack"))
	}

	override fun getContainerSize() = 1
	override fun getMaxStackSize() = 1
	override fun stillValid(playerEntity: Player) = false
	override fun getItem(i: Int): ItemStack = if (i == 0) heldStack else ItemStack.EMPTY
	override fun isEmpty() = heldStack.isEmpty

	override fun removeItem(i: Int, amount: Int): ItemStack {
		if (i == 0) {
			setChanged()
			return heldStack.split(amount)
		}
		return ItemStack.EMPTY
	}

	override fun removeItemNoUpdate(i: Int): ItemStack {
		if (i == 0) {
			val originalHeld = heldStack
			heldStack = ItemStack.EMPTY
			setChanged()
			return originalHeld
		}
		return ItemStack.EMPTY
	}

	override fun setItem(i: Int, stack: ItemStack) {
		if (i != 0)
			return
		if (level == null)
			return

		when (val result = TransmutingHelper.transmuteItem(level!!, stack, getMedia(), ::insertMedia, ::withdrawMedia)) {
			is TransmutationResult.AbsorbedMedia -> {
				level!!.playSound(null, blockPos, HexicalSounds.AMETHYST_MELT, SoundSource.BLOCKS, 1f, 1f)
				heldStack = stack
			}
			is TransmutationResult.TransmutedItems -> {
				val outputs = result.output.toMutableList()
				heldStack = outputs.removeAt(0).copy()
				val spawnPosition = blockPos.below().getCenter()
				outputs.forEach { level!!.addFreshEntity(ItemEntity(level!!, spawnPosition.x, spawnPosition.y, spawnPosition.z, it.copy(), 0.0, 0.0, 0.0)) }
				level!!.playSound(null, blockPos, HexicalSounds.ITEM_DUNKS, SoundSource.BLOCKS, 1f, 1f)
			}
			is TransmutationResult.RefilledHolder -> {
				level!!.playSound(null, blockPos, HexicalSounds.ITEM_DUNKS, SoundSource.BLOCKS, 1f, 1f)
				heldStack = stack
			}
			is TransmutationResult.Pass -> {
				heldStack = stack
			}
		}

		setChanged()
	}

	override fun clearContent() {
		heldStack = ItemStack.EMPTY
		setChanged()
	}

	override fun getUpdateTag(registries: HolderLookup.Provider): CompoundTag = saveWithoutMetadata(registries)
	override fun getUpdatePacket(): ClientboundBlockEntityDataPacket = ClientboundBlockEntityDataPacket.create(this)
}