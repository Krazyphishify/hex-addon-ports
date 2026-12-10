package miyucomics.hexical.feature.animated_scrolls

import at.petrak.hexcasting.api.casting.math.HexPattern
import miyucomics.hexical.init.HexicalEntities
import miyucomics.hexical.init.HexicalItems
import miyucomics.hexical.neoforge.editTag
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.NbtOps
import net.minecraft.network.protocol.Packet
import net.minecraft.network.protocol.game.ClientGamePacketListener
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.server.level.ServerEntity
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.decoration.HangingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.GameRules
import net.minecraft.world.level.Level
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3

/*
 * NeoForge 1.21.1 port: restored from upstream before 740795122 (animated scrolls were removed after 2.0.0-e0d7ef9).
 * Rebuilt on Hex 0.12's EntityWallScroll (HangingEntity) instead of the 1.20 AbstractDecorationEntity. Everything the
 * client draws is synced data, so no custom spawn packet is needed; the facing travels in the vanilla add-entity
 * packet like a painting's.
 */
class AnimatedScrollEntity(type: EntityType<out AnimatedScrollEntity>, world: Level) : HangingEntity(type, world) {
	var scroll: ItemStack = ItemStack.EMPTY
	var pattern: HexPattern? = null
		private set

	constructor(world: Level, position: BlockPos, dir: Direction, size: Int, scroll: ItemStack) : this(HexicalEntities.ANIMATED_SCROLL_ENTITY, world) {
		this.pos = position
		this.scroll = scroll
		entityData.set(SIZE, size)
		setDirection(dir)
	}

	val size: Int get() = entityData.get(SIZE)
	val state: Int get() = entityData.get(STATE)
	val color: Int get() = entityData.get(COLOR)
	val glowing: Boolean get() = entityData.get(GLOW)

	override fun defineSynchedData(builder: SynchedEntityData.Builder) {
		builder.define(SIZE, 1)
		builder.define(STATE, 0)
		builder.define(COLOR, DEFAULT_COLOR)
		builder.define(GLOW, false)
		builder.define(PATTERN, CompoundTag())
	}

	override fun onSyncedDataUpdated(data: EntityDataAccessor<*>) {
		super.onSyncedDataUpdated(data)
		when (data) {
			SIZE -> if (direction != null) recalculateBoundingBox()
			PATTERN -> pattern = patternFromTag(entityData.get(PATTERN))
		}
	}

	fun setState(state: Int) {
		entityData.set(STATE, state)
		editScroll { it.putInt("state", state) }
	}

	fun setColor(color: Int) {
		entityData.set(COLOR, color)
		editScroll { it.putInt("color", color) }
	}

	fun toggleGlow() {
		val glow = !glowing
		entityData.set(GLOW, glow)
		editScroll { it.putBoolean("glow", glow) }
	}

	/** Port addition: also writes the pattern to the held scroll stack, so a pattern written by Chronicler's Gambit survives breaking the scroll. */
	fun setPatternAndUpdate(pattern: HexPattern?) {
		this.pattern = pattern
		val tag = pattern?.let(::patternToTag) ?: CompoundTag()
		entityData.set(PATTERN, tag)
		editScroll { if (pattern == null) it.remove("pattern") else it.put("pattern", tag.copy()) }
	}

	private fun editScroll(action: (CompoundTag) -> Unit) {
		if (!scroll.isEmpty)
			scroll.editTag(action)
	}

	// Same footprint maths as Hex's EntityWallScroll, with the size taken from synced data.
	override fun calculateBoundingBox(pos: BlockPos, direction: Direction): AABB {
		val blockSize = entityData.get(SIZE)
		val center = Vec3.atCenterOf(pos).relative(direction, -0.46875)
		val offset = if (blockSize % 2 == 0) 0.5 else 0.0
		val shifted = center.relative(direction.counterClockWise, offset).relative(Direction.UP, offset)
		val axis = direction.axis
		val dx = if (axis == Direction.Axis.X) 0.0625 else blockSize.toDouble()
		val dz = if (axis == Direction.Axis.Z) 0.0625 else blockSize.toDouble()
		return AABB.ofSize(shifted, dx, blockSize.toDouble(), dz)
	}

	override fun dropItem(breaker: Entity?) {
		if (!level().gameRules.getBoolean(GameRules.RULE_DOENTITYDROPS))
			return
		playSound(SoundEvents.PAINTING_BREAK, 1f, 1f)
		if (breaker is Player && breaker.abilities.instabuild)
			return
		spawnAtLocation(scroll.copy())
	}

	override fun playPlacementSound() = playSound(SoundEvents.PAINTING_PLACE, 1f, 1f)

	override fun getPickResult(): ItemStack = ItemStack(
		when (size) {
			2 -> HexicalItems.MEDIUM_ANIMATED_SCROLL_ITEM
			3 -> HexicalItems.LARGE_ANIMATED_SCROLL_ITEM
			else -> HexicalItems.SMALL_ANIMATED_SCROLL_ITEM
		}
	)

	override fun getAddEntityPacket(entity: ServerEntity): Packet<ClientGamePacketListener> = ClientboundAddEntityPacket(this, direction.get3DDataValue(), getPos())

	override fun recreateFromPacket(packet: ClientboundAddEntityPacket) {
		super.recreateFromPacket(packet)
		setDirection(Direction.from3DDataValue(packet.data))
	}

	override fun addAdditionalSaveData(tag: CompoundTag) {
		tag.putByte("direction", direction.get3DDataValue().toByte())
		tag.putInt("size", size)
		tag.putInt("state", state)
		tag.putInt("color", color)
		tag.putBoolean("glow", glowing)
		pattern?.let { tag.put("pattern", patternToTag(it)) }
		if (!scroll.isEmpty)
			tag.put("scroll", scroll.save(registryAccess()))
		super.addAdditionalSaveData(tag)
	}

	override fun readAdditionalSaveData(tag: CompoundTag) {
		entityData.set(SIZE, tag.getInt("size").coerceIn(1, 3))
		entityData.set(STATE, tag.getInt("state"))
		entityData.set(COLOR, if (tag.contains("color")) tag.getInt("color") else DEFAULT_COLOR)
		entityData.set(GLOW, tag.getBoolean("glow"))
		scroll = ItemStack.parse(registryAccess(), tag.getCompound("scroll")).orElse(ItemStack.EMPTY)
		val loaded = patternFromTag(tag.getCompound("pattern"))
		pattern = loaded
		entityData.set(PATTERN, loaded?.let(::patternToTag) ?: CompoundTag())
		super.readAdditionalSaveData(tag)
		setDirection(Direction.from3DDataValue(tag.getByte("direction").toInt()))
	}

	override fun moveTo(x: Double, y: Double, z: Double, yaw: Float, pitch: Float) = setPos(x, y, z)

	override fun lerpTo(x: Double, y: Double, z: Double, yaw: Float, pitch: Float, steps: Int) {
		val target = pos.offset((x - this.x).toInt(), (y - this.y).toInt(), (z - this.z).toInt())
		setPos(target.x.toDouble(), target.y.toDouble(), target.z.toDouble())
	}

	companion object {
		const val DEFAULT_COLOR = 0xff_000000.toInt()

		val SIZE: EntityDataAccessor<Int> = SynchedEntityData.defineId(AnimatedScrollEntity::class.java, EntityDataSerializers.INT)
		val STATE: EntityDataAccessor<Int> = SynchedEntityData.defineId(AnimatedScrollEntity::class.java, EntityDataSerializers.INT)
		val COLOR: EntityDataAccessor<Int> = SynchedEntityData.defineId(AnimatedScrollEntity::class.java, EntityDataSerializers.INT)
		val GLOW: EntityDataAccessor<Boolean> = SynchedEntityData.defineId(AnimatedScrollEntity::class.java, EntityDataSerializers.BOOLEAN)
		val PATTERN: EntityDataAccessor<CompoundTag> = SynchedEntityData.defineId(AnimatedScrollEntity::class.java, EntityDataSerializers.COMPOUND_TAG)

		fun patternToTag(pattern: HexPattern): CompoundTag = HexPattern.CODEC.encodeStart(NbtOps.INSTANCE, pattern).result().orElse(null) as? CompoundTag ?: CompoundTag()
		fun patternFromTag(tag: CompoundTag?): HexPattern? = if (tag == null || tag.isEmpty) null else HexPattern.CODEC.parse(NbtOps.INSTANCE, tag).result().orElse(null)
	}
}
