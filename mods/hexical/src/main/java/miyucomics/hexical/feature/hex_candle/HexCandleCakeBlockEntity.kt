package miyucomics.hexical.feature.hex_candle

import miyucomics.hexical.neoforge.IotaNbt
import net.minecraft.core.HolderLookup
import at.petrak.hexcasting.api.pigment.FrozenPigment
import miyucomics.hexical.init.HexicalBlocks
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket
import net.minecraft.core.BlockPos

class HexCandleCakeBlockEntity(pos: BlockPos, state: BlockState) : BlockEntity(HexicalBlocks.HEX_CANDLE_CAKE_BLOCK_ENTITY, pos, state) {
	private var pigment: FrozenPigment = FrozenPigment.DEFAULT.get()

	fun getPigment() = this.pigment
	fun setPigment(pigment: FrozenPigment) {
		this.pigment = pigment
		setChanged()
	}

	override fun saveAdditional(nbt: CompoundTag, registries: HolderLookup.Provider) {
		nbt.put("pigment", IotaNbt.serializePigment(pigment))
	}

	override fun loadAdditional(nbt: CompoundTag, registries: HolderLookup.Provider) {
		pigment = IotaNbt.deserializePigment(nbt.getCompound("pigment"))
	}

	override fun getUpdateTag(registries: HolderLookup.Provider): CompoundTag = saveWithoutMetadata(registries)
	override fun getUpdatePacket(): ClientboundBlockEntityDataPacket = ClientboundBlockEntityDataPacket.create(this)
}