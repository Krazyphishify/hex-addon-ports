package gay.`object`.hexdebug.utils

import at.petrak.hexcasting.api.casting.math.HexAngle
import at.petrak.hexcasting.api.casting.math.HexDir
import at.petrak.hexcasting.api.casting.math.HexPattern
import net.minecraft.world.item.ItemStack

// Hex Casting 0.12 renamed HexPattern's fields (startDir -> orientation) and stores the angles as a
// packed HexSignature; these keep the 0.11 names the rest of HexDebug uses.
val HexPattern.startDir: HexDir get() = orientation
val HexPattern.angles: List<HexAngle> get() = signature.toList()
fun HexPattern.anglesSignature(): String = signature.toAnglesString()

// 1.20 Hex had NBTHelper-style ItemStack.getInt/putInt etc. for the stack's tag; 1.21 stacks use data components,
// so these keep the same keys inside the vanilla minecraft:custom_data component.
private fun ItemStack.customTag(): net.minecraft.nbt.CompoundTag =
    getOrDefault(net.minecraft.core.component.DataComponents.CUSTOM_DATA, net.minecraft.world.item.component.CustomData.EMPTY).copyTag()

fun ItemStack.getInt(key: String): Int = customTag().getInt(key)
fun ItemStack.getBoolean(key: String): Boolean = customTag().getBoolean(key)
fun ItemStack.putInt(key: String, value: Int) =
    net.minecraft.world.item.component.CustomData.update(net.minecraft.core.component.DataComponents.CUSTOM_DATA, this) { it.putInt(key, value) }
fun ItemStack.putBoolean(key: String, value: Boolean) =
    net.minecraft.world.item.component.CustomData.update(net.minecraft.core.component.DataComponents.CUSTOM_DATA, this) { it.putBoolean(key, value) }
