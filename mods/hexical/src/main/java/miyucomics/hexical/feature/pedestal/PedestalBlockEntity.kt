package miyucomics.hexical.feature.pedestal

import net.minecraft.core.BlockPos
import net.minecraft.core.Vec3i
import net.minecraft.core.HolderLookup
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import at.petrak.hexcasting.api.addldata.ADIotaHolder
import at.petrak.hexcasting.api.casting.eval.vm.CastingImage
import at.petrak.hexcasting.api.casting.eval.vm.CastingImage.ParenthesizedIota
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.xplat.IXplatAbstractions
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.Container
import net.minecraft.world.item.ItemStack
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.InteractionResult
import net.minecraft.world.InteractionHand
import net.minecraft.world.level.Level
import kotlin.math.min

open class PedestalBlockEntity(entity: BlockEntityType<*>, pos: BlockPos, state: BlockState) : BlockEntity(entity, pos, state), Container, ADIotaHolder {
	// has to hold an actual item entity for Hexcasting to refer to, since Hexcasting works with real entities primarily
	// so much complexity here is just meant to keep the held entity in sync and serialize it and all that stuff
	var heldEntity: ItemEntity? = null
	val heldStack: ItemStack
		get() = this.heldEntity?.item ?: ItemStack.EMPTY

	// used for deserialization and client rendering purposes
	var pendingStack: ItemStack? = null
	val normalVector: Vec3i = blockState.getValue(PedestalBlock.FACING).normal

	fun getItemPosition(): Vec3 = Vec3.atCenterOf(this.blockPos).add(Vec3.atLowerCornerOf(normalVector).scale(HEIGHT))

	// Sets the held item stack if the item entity exists, or spawns one in if it does not. Marks dirty. Will set by reference
	private fun setHeldItemAndEntity(stack: ItemStack) {
		val world = this.level ?: return
		if (world.isClientSide) return

		if (stack.isEmpty) {
			this.heldEntity?.discard()
			this.heldEntity = null
			setChanged()
			return
		}

		var held = this.heldEntity

		// If heldEntity reference was lost ( e.g. across server restarts/world reloads ), scan for an existing ItemEntity matching the item stack before spawning a new one
		if (held == null || held.isRemoved) {
			val targetPos = getItemPosition()
			val searchBox = AABB(targetPos, targetPos).inflate(0.5)

			val foundEntity = world.getEntitiesOfClass(
				ItemEntity::class.java,
				searchBox
			) { entity ->
				!entity.isRemoved && ItemStack.isSameItemSameComponents(entity.item, stack)
			}.firstOrNull()

			if (foundEntity != null) {
				held = foundEntity
				this.heldEntity = foundEntity
			}
		}

		if (held != null && !held.isRemoved) {
			held.item = stack
		} else {
			val pos = getItemPosition()
			val new = ItemEntity(world, pos.x, pos.y, pos.z, stack.copy())
			world.addFreshEntity(new)
			new.renewPermanence()
			this.heldEntity = new
		}

		setChanged()
	}

	fun onBlockBreak() {
		this.heldEntity?.discard()
	}

	fun onBlockPlace() {
		if (this.pendingStack != null) {
			this.heldEntity = ItemEntity(this.level, this.blockPos.x + 0.5, this.blockPos.y + 0.5, this.blockPos.z + 0.5, this.pendingStack)
			this.heldEntity?.renewPermanence()
			this.level?.addFreshEntity(this.heldEntity)
			this.pendingStack = null
		}
	}

	fun onUse(player: Player, hand: InteractionHand): InteractionResult {
		val world = this.level ?: return InteractionResult.PASS
		if (world.isClientSide) return InteractionResult.SUCCESS

		val playerStack = player.getItemInHand(hand)
		val held = this.heldEntity

		if (held != null && ItemStack.isSameItemSameComponents(this.heldStack, playerStack)) {
			val amount = min(this.heldStack.maxStackSize - this.heldStack.count, playerStack.count)
			if (amount > 0) {
				this.heldStack.grow(amount)
				playerStack.shrink(amount)
				held.item = this.heldStack
				setChanged()
				return InteractionResult.SUCCESS
			}
		}

		val pedestalStack = this.heldStack.copy()
		setHeldItemAndEntity(playerStack)
		player.setItemInHand(hand, pedestalStack)

		return InteractionResult.SUCCESS
	}

	fun tick(world: Level) {
		if (world.isClientSide)
			return

		if (this.pendingStack != null) {
			setHeldItemAndEntity(this.pendingStack!!)
			this.pendingStack = null
		}

		if (this.heldEntity != null && this.heldStack.isEmpty)
			setHeldItemAndEntity(ItemStack.EMPTY)

		suckOrMergeItems()
		this.heldEntity?.renewPermanence()
	}

	private fun suckOrMergeItems() {
		val world = this.level ?: return
		if (world.isClientSide) return

		world.getEntitiesOfClass(ItemEntity::class.java, AABB(this.blockPos).deflate(0.1)) { !it.isRemoved && !it.hasPickUpDelay() }
			.forEach { target ->
			val held = this.heldEntity

			// adopt an item entity as the held entity
			if (held == null || this.heldStack.isEmpty) {
				this.heldEntity = target
				target.renewPermanence()
				setChanged()
				return
			}

			if (ItemStack.isSameItemSameComponents(this.heldStack, target.item)) {
				val transfer = min(this.heldStack.maxStackSize - this.heldStack.count, target.item.count)

				if (transfer > 0) {
					this.heldStack.grow(transfer)
					target.item.shrink(transfer)

					held.item = this.heldStack
					if (target.item.isEmpty) {
						target.discard()
					} else {
						target.item = target.item
					}

					setChanged()
					return
				}
			}
		}
	}

	open fun modifyImage(image: CastingImage): CastingImage {
		val data = IXplatAbstractions.INSTANCE.findDataHolder(heldStack) ?: return image
		val iota = data.readIota() ?: return image
		return if (image.parenCount == 0) {
			image.copy(stack = image.stack.appended(iota))
		} else {
			image.copy(parenthesized = image.parenthesized.appended(ParenthesizedIota(iota, false)))
		}
	}

	override fun getContainerSize() = 1
	override fun isEmpty() = heldStack.isEmpty
	override fun stillValid(player: Player) = false

	override fun getItem(slot: Int): ItemStack = if (slot == 0) heldStack else ItemStack.EMPTY

	override fun setItem(slot: Int, stack: ItemStack) {
		if (slot != 0) return
		setHeldItemAndEntity(stack)
	}

	override fun removeItemNoUpdate(slot: Int): ItemStack {
		if (slot != 0) return ItemStack.EMPTY
		val removed = this.heldStack.copy()
		setHeldItemAndEntity(ItemStack.EMPTY)
		return removed
	}

	override fun removeItem(slot: Int, amount: Int): ItemStack {
		if (slot != 0 || this.heldStack.isEmpty) return ItemStack.EMPTY
		val held = this.heldEntity ?: return ItemStack.EMPTY

		val currentlyHeldStack = held.item
		val splitStack = currentlyHeldStack.split(amount)

		if (currentlyHeldStack.isEmpty) {
			setHeldItemAndEntity(ItemStack.EMPTY)
		} else {
			held.item = currentlyHeldStack
		}

		setChanged()
		return splitStack
	}

	override fun clearContent() = setHeldItemAndEntity(ItemStack.EMPTY)

	fun ItemEntity.renewPermanence() {
		setPos(getItemPosition().subtract(Vec3.atLowerCornerOf(normalVector).scale(0.1)))
		boundingBox = AABB(getItemPosition(), getItemPosition()).inflate(0.25)
		noPhysics = true
		setUnlimitedLifetime()
		setNoGravity(true)
		isInvisible = true
		isInvulnerable = true
		deltaMovement = Vec3.ZERO
		setNeverPickUp()
	}

	override fun loadAdditional(nbt: CompoundTag, registries: HolderLookup.Provider) {
		super.loadAdditional(nbt, registries)
		this.pendingStack = ItemStack.parseOptional(registries, nbt.getCompound("stack"))
	}

	override fun saveAdditional(nbt: CompoundTag, registries: HolderLookup.Provider) {
		super.saveAdditional(nbt, registries)
		nbt.put("stack", this.heldStack.saveOptional(registries))
	}

	override fun writeable() = true
	override fun readIota() = IXplatAbstractions.INSTANCE.findDataHolder(this.heldStack)?.readIota()
	override fun writeIota(iota: Iota?, simulate: Boolean) = IXplatAbstractions.INSTANCE.findDataHolder(this.heldStack)?.writeIota(iota, simulate) ?: false

	override fun getUpdatePacket(): ClientboundBlockEntityDataPacket = ClientboundBlockEntityDataPacket.create(this)
	override fun getUpdateTag(registries: HolderLookup.Provider): CompoundTag = CompoundTag().also { saveAdditional(it, registries) }
	override fun setChanged() {
		level?.sendBlockUpdated(blockPos, blockState, blockState, 3)
		super.setChanged()
	}

	companion object {
		const val HEIGHT = 0.75
	}
}