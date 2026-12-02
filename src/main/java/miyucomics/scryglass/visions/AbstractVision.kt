package miyucomics.scryglass.visions

import com.mojang.math.Axis
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.core.HolderLookup
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.resources.ResourceLocation

abstract class AbstractVision(val type: VisionType<out AbstractVision>) {
	var scale: Float = 1f
	var rotation: Float = 0f

	fun render(drawContext: GuiGraphics, deltaTime: Float) {
		val matrices = drawContext.pose()
		matrices.pushPose()
		matrices.translate(Minecraft.getInstance().window.guiScaledWidth / 2.0, Minecraft.getInstance().window.guiScaledHeight / 2.0, 0.0)
		matrices.scale(scale, scale, scale)
		matrices.mulPose(Axis.ZN.rotation(rotation * 6.283f))
		renderCustom(matrices, drawContext, deltaTime)
		matrices.popPose()
	}

	fun writeToCompound(compound: CompoundTag, registries: HolderLookup.Provider) {
		compound.putFloat("scale", this.scale)
		compound.putFloat("rotation", this.rotation)
		writeNBTCustom(compound, registries)
	}

	fun writeToBuf(buf: RegistryFriendlyByteBuf) {
		buf.writeResourceLocation(this.type.identifier)
		buf.writeFloat(this.scale)
		buf.writeFloat(this.rotation)
		writeBufCustom(buf)
	}

	abstract fun renderCustom(matrices: PoseStack, drawContext: GuiGraphics, deltaTime: Float)

	abstract fun writeNBTCustom(compound: CompoundTag, registries: HolderLookup.Provider)
	abstract fun readNBTCustom(compound: CompoundTag, registries: HolderLookup.Provider)

	abstract fun writeBufCustom(buf: RegistryFriendlyByteBuf)
	abstract fun readBufCustom(buf: RegistryFriendlyByteBuf)

	companion object {
		/** Returns null for an unknown type instead of crashing (the original used !!). */
		fun createFromNbt(compound: CompoundTag, registries: HolderLookup.Provider): AbstractVision? {
			val type = Visions.get(ResourceLocation.parse(compound.getString("type"))) ?: return null
			return type.create().apply {
				this.scale = compound.getFloat("scale")
				this.rotation = compound.getFloat("rotation")
				this.readNBTCustom(compound, registries)
			}
		}

		fun createFromBuf(buf: RegistryFriendlyByteBuf): AbstractVision {
			val id = buf.readResourceLocation()
			return (Visions.get(id) ?: throw IllegalStateException("Unknown Scryglass vision type $id")).create().apply {
				this.scale = buf.readFloat()
				this.rotation = buf.readFloat()
				this.readBufCustom(buf)
			}
		}
	}
}

fun <T> visionType(factory: (VisionType<T>) -> T, identifier: ResourceLocation): VisionType<T> where T : AbstractVision {
	return object : VisionType<T> {
		override val identifier = identifier
		override fun create() = factory(this)
	}
}

interface VisionType<T : AbstractVision> {
	val identifier: ResourceLocation
	fun create(): T
}
