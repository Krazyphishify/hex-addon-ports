package miyucomics.hexpose.utils

import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.network.chat.Style
import net.minecraft.network.chat.contents.PlainTextContents
import net.minecraft.network.chat.contents.TranslatableContents
import net.minecraft.ChatFormatting
import net.minecraft.resources.ResourceLocation
import net.minecraft.locale.Language

object TextUtils {
	fun disintegrateText(text: Component, parentStyle: Style, out: MutableList<Component>) {
		val effectiveStyle = text.style.applyTo(parentStyle)
		val content = text.contents
		if (content is PlainTextContents.LiteralContents)
			content.text().forEach { out += Component.literal(it.toString()).setStyle(effectiveStyle) }
		for (child in text.siblings)
			disintegrateText(child, effectiveStyle, out)
	}
}

// turns an identifier string like `minecraft:the_end` into a Text saying The End, useful for various iota displays
fun ResourceLocation.wordify(): String = this.path.split("_").joinToString(" ") { it.lowercase().replaceFirstChar(Char::titlecase) }
fun String.wordify(): MutableComponent = Component.literal(this.split(":")[1].split("_").joinToString(" ") { it.lowercase().replaceFirstChar(Char::titlecase) })

// a little utility method that returns a copy of a text with default values for styles so that it does not take on anything from its parent if one exists
fun Component.makeIndependent(): Component {
	var independentStyle = style
	if (style.color == null)
		independentStyle = independentStyle.withColor(ChatFormatting.WHITE)
	if (style.bold == null)
		independentStyle = independentStyle.withBold(false)
	if (style.italic == null)
		independentStyle = independentStyle.withItalic(false)
	if (style.underlined == null)
		independentStyle = independentStyle.withUnderlined(false)
	if (style.strikethrough == null)
		independentStyle = independentStyle.withStrikethrough(false)
	if (style.obfuscated == null)
		independentStyle = independentStyle.withObfuscated(false)
	if (style.font == null)
		independentStyle = independentStyle.withFont(Style.DEFAULT_FONT)
	return this.copy().setStyle(independentStyle)
}

// nice little function that recursively explores and flattens Text into English literals
fun Component.cleanName(): Component {
	val sanitizedRoot: MutableComponent = when (val content = this.contents) {
		is PlainTextContents.LiteralContents -> Component.literal(content.text())
		is TranslatableContents -> {
			val pattern = Language.getInstance().getOrDefault(content.key)
			val args = content.args.map { arg ->
				when (arg) {
					is Component -> arg.cleanName().string
					else -> arg.toString()
				}
			}.toTypedArray()
			Component.literal(String.format(pattern, *args))
		}
		else -> Component.literal("arimfexendrapuse")
	}

	sanitizedRoot.setStyle(this.style
		.withClickEvent(null)
		.withHoverEvent(null)
		.withInsertion(null))

	for (child in this.siblings)
		sanitizedRoot.append(child.cleanName())

	return sanitizedRoot
}