@file:JvmName("StackNbtExt")

package miyucomics.hexical.neoforge

import net.minecraft.core.component.DataComponents
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.ListTag
import net.minecraft.nbt.Tag
import net.minecraft.world.item.ItemStack

/*
 * NeoForge 1.21.1 port: Kotlin shims for upstream's 1.20 per-stack NBT calls (stack.nbt / orCreateTag and Hex's
 * old ItemStack NBTHelper overloads). The data now lives in the minecraft:custom_data component under the same keys.
 * Reads return a copy; writes must go through editTag so the component is replaced.
 */

/** A copy of the stack's custom data, or null if it has none (was stack.nbt / stack.tag). */
val ItemStack.customTag: CompoundTag? get() = StackNbt.getTag(this)

/** A copy of the stack's custom data, or an empty tag (for reads that used orCreateTag). */
val ItemStack.customTagOrEmpty: CompoundTag get() = StackNbt.getTag(this) ?: CompoundTag()

fun ItemStack.hasCustomTag(): Boolean = has(DataComponents.CUSTOM_DATA)

/** Changes the stack's custom data in place (for writes that used orCreateTag). */
fun ItemStack.editTag(action: (CompoundTag) -> Unit) = StackNbt.edit(this) { action(it) }

/** Replaces the stack's custom data; null or an empty tag removes it (was stack.nbt = ...). */
fun ItemStack.setCustomTag(tag: CompoundTag?) {
	if (tag == null || tag.isEmpty) remove(DataComponents.CUSTOM_DATA)
	else set(DataComponents.CUSTOM_DATA, net.minecraft.world.item.component.CustomData.of(tag))
}

fun ItemStack.containsTag(key: String): Boolean = customTag?.contains(key) == true
fun ItemStack.getCompound(key: String): CompoundTag? = customTag?.let { if (it.contains(key, Tag.TAG_COMPOUND.toInt())) it.getCompound(key) else null }
fun ItemStack.getList(key: String, type: Int): ListTag? = customTag?.let { if (it.contains(key, Tag.TAG_LIST.toInt())) it.getList(key, type) else null }
fun ItemStack.getString(key: String): String? = customTag?.let { if (it.contains(key, Tag.TAG_STRING.toInt())) it.getString(key) else null }
