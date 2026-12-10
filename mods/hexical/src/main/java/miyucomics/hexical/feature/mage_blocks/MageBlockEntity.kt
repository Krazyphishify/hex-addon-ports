package miyucomics.hexical.feature.mage_blocks

import com.mojang.datafixers.util.Pair
import miyucomics.hexical.init.HexicalBlocks
import net.minecraft.core.BlockPos
import net.minecraft.core.HolderLookup
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.chat.Component
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.state.BlockState

class MageBlockEntity(pos: BlockPos, state: BlockState) : BlockEntity(HexicalBlocks.MAGE_BLOCK_ENTITY, pos, state) {
	val modifiers: MutableMap<ResourceLocation, MageBlockModifier> = mutableMapOf()

	fun addModifier(modifier: MageBlockModifier) {
		modifiers[modifier.type.id] = modifier
		sync()
	}

	fun clearModifiers() {
		modifiers.clear()
		sync()
	}

	fun sync() {
		setChanged()
		val world = level ?: return
		world.updateNeighborsAt(blockPos, HexicalBlocks.MAGE_BLOCK)
		world.sendBlockUpdated(blockPos, blockState, blockState, 3)
	}

	override fun getUpdateTag(registries: HolderLookup.Provider): CompoundTag = saveWithoutMetadata(registries)
	override fun getUpdatePacket(): ClientboundBlockEntityDataPacket = ClientboundBlockEntityDataPacket.create(this)

	@Suppress("UNCHECKED_CAST")
	fun <T : MageBlockModifier> getModifier(type: MageBlockModifierType<T>): T = modifiers[type.id] as T
	fun hasModifier(type: MageBlockModifierType<*>) = modifiers.containsKey(type.id)

	fun addScryingLensLines(lines: MutableList<Pair<ItemStack, Component>>) {
		modifiers.values.forEach { modifier -> modifier.getScryingLens()?.let(lines::add) }
	}

	override fun saveAdditional(compound: CompoundTag, registries: HolderLookup.Provider) {
		super.saveAdditional(compound, registries)
		compound.put("modifiers", CompoundTag().apply {
			modifiers.forEach { (id, modifier) -> put(id.toString(), modifier.serialize()) }
		})
	}

	override fun loadAdditional(compound: CompoundTag, registries: HolderLookup.Provider) {
		super.loadAdditional(compound, registries)
		modifiers.clear()
		val serialized = compound.getCompound("modifiers")
		for (key in serialized.allKeys) {
			val type = ResourceLocation.tryParse(key)?.let(MageBlockModifierRegistry::get) ?: continue
			modifiers[type.id] = type.deserialize(serialized.get(key)!!)
		}
	}
}
