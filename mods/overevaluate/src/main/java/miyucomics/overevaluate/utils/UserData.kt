package miyucomics.overevaluate.utils

import at.petrak.hexcasting.api.casting.eval.vm.CastingImage
import at.petrak.hexcasting.api.casting.eval.vm.ImageComponentType
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.codec.ByteBufCodecs

// Hex Casting 0.12 replaced CastingImage.userData (a free-form CompoundTag) with typed, registered
// image components. Overevaluate keeps its state (pondering, soroban, last_mishap) in one component
// that holds a CompoundTag, so the rest of the code can stay as it was.
object UserData {
	@JvmField
	val TYPE: ImageComponentType<CompoundTag> = ImageComponentType(CompoundTag.CODEC, ByteBufCodecs.COMPOUND_TAG, false)
}

/** Read-only view; an empty tag when nothing has been stored yet. */
val CastingImage.userData: CompoundTag get() = this.getComponent(UserData.TYPE) ?: CompoundTag()

/** Copy-on-write update: returns a new image whose user data is a modified copy. */
fun CastingImage.withUserData(edit: CompoundTag.() -> Unit): CastingImage =
	this.withComponent(UserData.TYPE, this.userData.copy().apply(edit))
