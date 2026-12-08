package miyucomics.hexical.feature.spell_circle

import at.petrak.hexcasting.api.casting.eval.vm.ImageComponentType
import at.petrak.hexcasting.xplat.IXplatAbstractions
import miyucomics.hexical.HexicalMain
import miyucomics.hexical.neoforge.HexicalRegistrar
import net.minecraft.core.BlockPos

/**
 * NeoForge 1.21.1 port: Hex 0.12 replaced CastingImage.userData (a free-form CompoundTag) with typed image components.
 * Upstream stored the circle's "impetus hand" pedestal as an int array under userData["impetus_hand"].
 */
object HexicalImageComponents {
	@JvmField
	val IMPETUS_HAND: ImageComponentType<BlockPos> = ImageComponentType(BlockPos.CODEC, BlockPos.STREAM_CODEC, false)

	fun init() {
		HexicalRegistrar.register(IXplatAbstractions.INSTANCE.imageComponentRegistry, HexicalMain.id("impetus_hand"), IMPETUS_HAND)
	}
}
