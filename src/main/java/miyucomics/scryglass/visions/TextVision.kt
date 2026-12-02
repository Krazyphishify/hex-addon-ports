package miyucomics.scryglass.visions

import com.mojang.blaze3d.vertex.PoseStack
import miyucomics.scryglass.ScryglassMain.Companion.id
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.core.HolderLookup
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.ComponentSerialization
import org.joml.Vector3f

class TextVision(visionType: VisionType<TextVision>) : AbstractVision(visionType) {
	lateinit var text: Component
	lateinit var position: Vector3f
	lateinit var justification: TextJustification

	constructor(text: Component, position: Vector3f, justification: TextJustification) : this(TYPE) {
		this.text = text
		this.position = position
		this.justification = justification
	}

	override fun renderCustom(matrices: PoseStack, drawContext: GuiGraphics, deltaTime: Float) {
		val width = Minecraft.getInstance().font.width(text)
		val xOffset = when (justification) {
			TextJustification.LEFT -> 0
			TextJustification.CENTER -> width / 2
			TextJustification.RIGHT -> width
		}

		val height = Minecraft.getInstance().font.lineHeight
		drawContext.drawString(Minecraft.getInstance().font, text, position.x.toInt() - xOffset, position.y.toInt() - height / 2, 0xff_ffffff.toInt())
	}

	override fun writeNBTCustom(compound: CompoundTag, registries: HolderLookup.Provider) {
		compound.putString("text", Component.Serializer.toJson(text, registries))
		compound.putFloat("x", position.x)
		compound.putFloat("y", position.y)
		compound.putFloat("z", position.z)
		compound.putInt("justification", justification.ordinal)
	}

	override fun readNBTCustom(compound: CompoundTag, registries: HolderLookup.Provider) {
		text = Component.Serializer.fromJson(compound.getString("text"), registries) ?: Component.empty()
		position = Vector3f(compound.getFloat("x"), compound.getFloat("y"), compound.getFloat("z"))
		justification = enumValues<TextJustification>()[compound.getInt("justification")]
	}

	override fun writeBufCustom(buf: RegistryFriendlyByteBuf) {
		ComponentSerialization.STREAM_CODEC.encode(buf, text)
		buf.writeVector3f(position)
		buf.writeEnum(justification)
	}

	override fun readBufCustom(buf: RegistryFriendlyByteBuf) {
		text = ComponentSerialization.STREAM_CODEC.decode(buf)
		position = buf.readVector3f()
		justification = buf.readEnum(TextJustification::class.java)
	}

	companion object {
		val TYPE = visionType(::TextVision, id("text"))
	}
}

enum class TextJustification {
	CENTER,
	LEFT,
	RIGHT
}