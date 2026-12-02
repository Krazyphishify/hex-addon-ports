package miyucomics.hexical.feature.periwinkle

import at.petrak.hexcasting.common.lib.HexAttributes
import com.google.common.collect.ImmutableMultimap
import com.google.common.collect.Multimap
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.ai.attributes.Attribute
import net.minecraft.world.entity.ai.attributes.AttributeModifier
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ArmorItem
import net.minecraft.world.item.ItemStack
import net.minecraft.world.InteractionResult
import net.minecraft.world.InteractionHand
import miyucomics.hexical.HexicalMain
import net.minecraft.world.entity.EquipmentSlotGroup
import net.minecraft.world.item.component.ItemAttributeModifiers

object LeiItem : ArmorItem(LeiArmorMaterial.INSTANCE, Type.HELMET, Properties()) {
	// NeoForge 1.21.1 port: attribute modifiers are keyed by id instead of UUID
	private val ZOOM_MODIFIER = AttributeModifier(HexicalMain.id("lei_scrying_zoom"), 0.25, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)

	override fun interactLivingEntity(stack: ItemStack, player: Player, friend: LivingEntity, hand: InteractionHand): InteractionResult {
		if (friend is Player && friend.getItemBySlot(EquipmentSlot.HEAD).isEmpty) {
			friend.setItemSlot(EquipmentSlot.HEAD, stack.copy())
			stack.shrink(1)
			return InteractionResult.SUCCESS
		}
		return InteractionResult.PASS
	}

	override fun getDefaultAttributeModifiers(stack: ItemStack): ItemAttributeModifiers =
		super.getDefaultAttributeModifiers(stack).withModifierAdded(HexAttributes.GRID_ZOOM, ZOOM_MODIFIER, EquipmentSlotGroup.HEAD)
}