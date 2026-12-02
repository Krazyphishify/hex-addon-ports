package miyucomics.hexical.feature.pedestal

import net.minecraft.world.level.block.state.BlockState
import net.minecraft.core.BlockPos

class CarpetedPedestalBlock : PedestalBlock() {
	override fun codec(): com.mojang.serialization.MapCodec<out PedestalBlock> = simpleCodec { CarpetedPedestalBlock() }
	override fun newBlockEntity(pos: BlockPos, state: BlockState) = CarpetedPedestalBlockEntity(pos, state)
}