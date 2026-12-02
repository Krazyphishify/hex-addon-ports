package miyucomics.hexical.feature.pedestal

import at.petrak.hexcasting.api.casting.eval.vm.CastingImage
import at.petrak.hexcasting.api.casting.eval.vm.CastingImage.ParenthesizedIota
import at.petrak.hexcasting.api.casting.iota.EntityIota
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.iota.IotaType
import at.petrak.hexcasting.api.casting.iota.NullIota
import miyucomics.hexical.init.HexicalBlocks
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.nbt.CompoundTag
import net.minecraft.core.BlockPos
import net.minecraft.world.phys.AABB

class CarpetedPedestalBlockEntity(pos: BlockPos, state: BlockState) : PedestalBlockEntity(HexicalBlocks.CARPETED_PEDESTAL_BLOCK_ENTITY, pos, state) {
	override fun modifyImage(image: CastingImage): CastingImage {
		val iota = getIota()
		return if (image.parenCount == 0) {
			image.copy(stack = image.stack.appended(iota))
		} else {
			image.copy(parenthesized = image.parenthesized.appended(ParenthesizedIota(iota, false)))
		}
	}

	override fun writeable() = false
	override fun writeIota(iota: Iota?, simulate: Boolean) = false
	override fun readIota(): Iota = getIota()

	private fun getIota(): Iota {
		if (this.heldEntity != null)
			return EntityIota(this.heldEntity!!)
		val entity = this.level!!.getEntities(null, AABB(this.blockPos.above())) { entity -> !entity.isSpectator && !entity.isRemoved }.firstOrNull() ?: return NullIota()
		return EntityIota(entity)
	}
}