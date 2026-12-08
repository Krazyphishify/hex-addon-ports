package miyucomics.hexpose

import at.petrak.hexcasting.api.HexAPI
import at.petrak.hexcasting.api.casting.ActionRegistryEntry
import at.petrak.hexcasting.api.casting.asActionResult
import at.petrak.hexcasting.api.casting.castables.Action
import at.petrak.hexcasting.api.casting.eval.env.CircleCastEnv
import at.petrak.hexcasting.api.casting.eval.env.PackagedItemCastEnv
import at.petrak.hexcasting.api.casting.eval.env.StaffCastEnv
import at.petrak.hexcasting.api.casting.iota.EntityIota
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.iota.NullIota
import at.petrak.hexcasting.api.casting.math.HexDir
import at.petrak.hexcasting.api.casting.math.HexPattern
import at.petrak.hexcasting.api.item.VariantItem
import at.petrak.hexcasting.api.misc.MediaConstants
import at.petrak.hexcasting.common.lib.hex.HexActions
import at.petrak.hexcasting.xplat.IXplatAbstractions
import miyucomics.hexpose.actions.blockstates.OpGetBlockProperties
import miyucomics.hexpose.actions.blockstates.OpQueryBlockProperty
import miyucomics.hexpose.actions.display.OpCompareStyles
import miyucomics.hexpose.actions.display.OpCreateDisplay
import miyucomics.hexpose.actions.display.OpDisintegrateDisplay
import miyucomics.hexpose.actions.display.OpParseDisplay
import miyucomics.hexpose.actions.display.chat.OpGetMessage
import miyucomics.hexpose.actions.display.chat.OpGetMessageIndexed
import miyucomics.hexpose.actions.display.formatting.OpDisplayBoolean
import miyucomics.hexpose.actions.display.formatting.OpDisplayChildren
import miyucomics.hexpose.actions.display.formatting.OpDisplayColor
import miyucomics.hexpose.actions.display.formatting.OpDisplayFont
import miyucomics.hexpose.actions.item_stack.*
import miyucomics.hexpose.actions.lore.OpItemLore
import miyucomics.hexpose.actions.lore.OpItemName
import miyucomics.hexpose.actions.media.OpGetMaxMedia
import miyucomics.hexpose.actions.media.OpGetMedia
import miyucomics.hexpose.actions.misc.*
import miyucomics.hexpose.actions.processors.*
import miyucomics.hexpose.actions.tags.OpBlockTags
import miyucomics.hexpose.actions.tags.OpEntityTags
import miyucomics.hexpose.actions.tags.OpItemTags
import miyucomics.hexpose.iotas.DisplayIota
import miyucomics.hexpose.iotas.EnchantmentIota
import miyucomics.hexpose.iotas.StatusEffectIota
import miyucomics.hexpose.iotas.asActionResult
import net.minecraft.world.item.enchantment.EnchantmentHelper
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.monster.Enemy
import net.minecraft.world.entity.animal.Animal
import net.minecraft.nbt.Tag
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.level.block.state.properties.BlockStateProperties
import net.minecraft.network.chat.Style
import net.minecraft.network.chat.Component
import net.minecraft.world.InteractionHand
import net.minecraft.core.Direction
import net.minecraft.core.component.DataComponents
import net.minecraft.tags.EnchantmentTags
import net.minecraft.tags.ItemTags
import net.minecraft.util.FastColor
import net.minecraft.util.Mth
import net.minecraft.world.level.ChunkPos
import net.minecraft.world.phys.Vec3
import net.minecraft.world.level.levelgen.WorldgenRandom
import ram.talia.moreiotas.api.asActionResult
import kotlin.math.max

object HexposeActions {
	private lateinit var sink: (ResourceLocation, ActionRegistryEntry) -> Unit

	fun init(sink: (ResourceLocation, ActionRegistryEntry) -> Unit) {
		this.sink = sink
		register("is_enlightened", "awqaqqq", HexDir.SOUTH_EAST, OpGetPlayerData {
			val advancement = it.getServer()!!.advancements.get(HexAPI.modLoc("enlightenment"))
				?: return@OpGetPlayerData false.asActionResult
			return@OpGetPlayerData it.advancements.getOrStartProgress(advancement).isDone.asActionResult
		})
		register("is_brainswept", "qqqaqqq", HexDir.SOUTH_EAST, OpGetLivingEntityData {
			if (it is Mob)
				return@OpGetLivingEntityData IXplatAbstractions.INSTANCE.isBrainswept(it).asActionResult
			return@OpGetLivingEntityData false.asActionResult
		})

		register("create_display", "awaqeeeee", HexDir.SOUTH_WEST, OpCreateDisplay)
		register("parse_display", "dwdewqqqwqqaeq", HexDir.SOUTH_EAST, OpParseDisplay)
		register("compare_style", "dwdeqqqqqdda", HexDir.SOUTH_EAST, OpCompareStyles)
		register("disintegrate_display", "dwdeqqqqqdeee", HexDir.SOUTH_EAST, OpDisintegrateDisplay)
		register("display_children", "dwdeqqqqq", HexDir.SOUTH_EAST, OpDisplayChildren)
		register("display_color", "awaqeeeeewded", HexDir.SOUTH_WEST, OpDisplayColor)
		register("display_bold", "awaqeeeeedd", HexDir.SOUTH_WEST, OpDisplayBoolean(Style::bold, Style::withBold))
		register("display_italics", "awaqeeeeede", HexDir.SOUTH_WEST, OpDisplayBoolean(Style::italic, Style::withItalic))
		register("display_underline", "awaqeeeeedw", HexDir.SOUTH_WEST, OpDisplayBoolean(Style::underlined, Style::withUnderlined))
		register("display_strikethrough", "awaqeeeeedq", HexDir.SOUTH_WEST, OpDisplayBoolean(Style::strikethrough, Style::withStrikethrough))
		register("display_obfuscated", "awaqeeeeeda", HexDir.SOUTH_WEST, OpDisplayBoolean(Style::obfuscated, Style::withObfuscated))
		register("display_font", "awaqeeeeedaqa", HexDir.SOUTH_WEST, OpDisplayFont)

		register("is_block_air", "edeeeee", HexDir.NORTH_EAST, OpGetBlockStateData { it.isAir.asActionResult })
		register("is_block_replaceable", "eaqqqqqe", HexDir.NORTH_EAST, OpGetBlockStateData { it.canBeReplaced().asActionResult })
		register("block_hardness", "qaqqqqqeeeeedq", HexDir.EAST, OpGetBlockTypeData { it.defaultDestroyTime().asActionResult })
		register("block_blast_resistance", "qaqqqqqewaawaawa", HexDir.EAST, OpGetBlockTypeData { it.explosionResistance.asActionResult })
		register("blockstate_rotation", "qaqqqqqwadeeed", HexDir.EAST, OpGetBlockStateData { state ->
			val candidates = listOf(
				BlockStateProperties.FACING to { unit(state.getValue(BlockStateProperties.FACING)) },
				BlockStateProperties.HORIZONTAL_FACING to { unit(state.getValue(BlockStateProperties.HORIZONTAL_FACING)) },
				BlockStateProperties.VERTICAL_DIRECTION to { unit(state.getValue(BlockStateProperties.VERTICAL_DIRECTION)) },
				BlockStateProperties.AXIS to { unit(Direction.fromAxisAndDirection(state.getValue(BlockStateProperties.AXIS), Direction.AxisDirection.POSITIVE)) },
				BlockStateProperties.HORIZONTAL_AXIS to { unit(Direction.fromAxisAndDirection(state.getValue(BlockStateProperties.HORIZONTAL_AXIS), Direction.AxisDirection.POSITIVE)) },
				BlockStateProperties.FACING_HOPPER to { unit(state.getValue(BlockStateProperties.FACING_HOPPER)) }
			)

			for ((prop, extractor) in candidates)
				if (state.hasProperty(prop))
					return@OpGetBlockStateData extractor().asActionResult

			return@OpGetBlockStateData listOf(NullIota())
		})
		register("blockstate_crop", "qaqqqqqwaea", HexDir.EAST, OpGetBlockStateData { state ->
			val candidates = listOf(
				BlockStateProperties.AGE_1 to 1.0,
				BlockStateProperties.AGE_2 to 2.0,
				BlockStateProperties.AGE_3 to 3.0,
				BlockStateProperties.AGE_4 to 4.0,
				BlockStateProperties.AGE_5 to 5.0,
				BlockStateProperties.AGE_7 to 7.0,
				BlockStateProperties.AGE_15 to 15.0,
				BlockStateProperties.LEVEL_CAULDRON to 3.0,
				BlockStateProperties.LEVEL_COMPOSTER to 8.0,
				BlockStateProperties.LEVEL_HONEY to 15.0,
				BlockStateProperties.BITES to 6.0
			)

			for ((prop, divisor) in candidates)
				if (state.hasProperty(prop))
					return@OpGetBlockStateData (state.getValue(prop).toDouble() / divisor).asActionResult

			return@OpGetBlockStateData listOf(NullIota())
		})
		register("get_blockstates", "qaqqqeqqqwqaww", HexDir.EAST, OpGetBlockProperties)
		register("query_blockstate", "qaqqqqqeawa", HexDir.EAST, OpQueryBlockProperty)
		register("block_slipperiness", "qaqqqqqdaqwqwqa", HexDir.EAST, OpGetBlockTypeData { it.friction.asActionResult })
		register("block_map_color", "qwedewqqqqq", HexDir.EAST, OpGetBlockTypeData { block ->
			val color = block.defaultMapColor().col
			Vec3(
				FastColor.ARGB32.red(color) / 255.0,
				FastColor.ARGB32.green(color) / 255.0,
				FastColor.ARGB32.blue(color) / 255.0
			).asActionResult
		})

		register("get_message", "aeeedw", HexDir.SOUTH_WEST, OpGetMessage)
		register("get_message_indexed", "dqqqaw", HexDir.SOUTH_EAST, OpGetMessageIndexed)

		register("get_enchantments", "waqwwqawqwawaw", HexDir.WEST, OpGetItemStackData { stack ->
			// 1.21: normal and stored (book) enchantments are separate data components
			val enchantments = stack.enchantments.keySet() + (stack.get(DataComponents.STORED_ENCHANTMENTS)?.keySet() ?: setOf())
			enchantments.map { EnchantmentIota(it) }.asActionResult
		})
		register("get_enchantment_strength", "wdewwedwewdwdw", HexDir.EAST, OpGetEnchantmentStrength)
		register("enchantment_weight", "waawdedwd", HexDir.NORTH_EAST, OpGetEnchantmentTypeData { it.value().weight.asActionResult })
		// port: upstream used "aaqqadaqwqa", the same signature as Hexical's absorb_arm. Now the mirror image of
		// Conjuring Purification (enchantment_weight, "waawdedwd" NORTH_EAST).
		register("enchantment_compatibility", "wddwaqawa", HexDir.NORTH_WEST, OpGetEnchantmentCompat)
		register("enchantment_min_level", "waqwqaqwaaw", HexDir.WEST, OpGetEnchantmentTypeData { it.value().minLevel.asActionResult })
		register("enchantment_max_level", "wdewedqwaaw", HexDir.EAST, OpGetEnchantmentTypeData { it.value().maxLevel.asActionResult })
		register("is_enchantment_cursed", "aeaqwqaqwaaw", HexDir.NORTH_WEST, OpGetEnchantmentTypeData { it.`is`(EnchantmentTags.CURSE).asActionResult })
		register("is_enchantment_treasure", "aqwqaeaqwddw", HexDir.WEST, OpGetEnchantmentTypeData { it.`is`(EnchantmentTags.TREASURE).asActionResult })

		register("shooter", "aadedade", HexDir.EAST, OpShooter)
		register("projectile_age", "wwaaw", HexDir.NORTH_EAST, OpGetEntityData { entity -> max(200, entity.tickCount).asActionResult })
		register("entity_width", "dwe", HexDir.NORTH_WEST, OpGetEntityTypeData { entity -> entity.width.asActionResult })
		register("body_yaw", "we", HexDir.NORTH_EAST, OpGetEntityData { entity -> entity.visualRotationYInDegrees.asActionResult })
		register("theodolite", "wqaa", HexDir.EAST, OpGetEntityData { entity ->
			val upPitch = (-entity.xRot + 90) * (Math.PI.toFloat() / 180)
			val yaw = -entity.yHeadRot * (Math.PI.toFloat() / 180)
			val h = Mth.cos(yaw).toDouble()
			val j = Mth.cos(upPitch).toDouble()
			Vec3(Mth.sin(yaw).toDouble() * j, Mth.sin(upPitch).toDouble(), h * j).asActionResult
		})
		register("get_health", "wddwaqqwawq", HexDir.SOUTH_EAST, OpGetLivingEntityData { entity -> entity.health.asActionResult })
		register("get_max_health", "wddwwawaeqwawq", HexDir.SOUTH_EAST, OpGetLivingEntityData { entity -> entity.maxHealth.asActionResult })
		register("burning", "eewdead", HexDir.WEST, OpGetEntityData { entity -> (entity.remainingFireTicks.toDouble() / 20).asActionResult })
		register("is_wet", "qqqqwaadq", HexDir.SOUTH_WEST, OpGetEntityData { entity -> entity.isInWaterRainOrBubble.asActionResult })
		register("get_air", "wwaade", HexDir.EAST, OpGetLivingEntityData { entity -> (entity.airSupply.toDouble() / 20).asActionResult })
		register("get_max_air", "wwaadee", HexDir.EAST, OpGetLivingEntityData { entity -> (entity.maxAirSupply.toDouble() / 20).asActionResult })
		register("is_sleeping", "aqaew", HexDir.NORTH_WEST, OpGetLivingEntityData { entity -> entity.isSleeping.asActionResult })
		register("is_sprinting", "eaq", HexDir.WEST, OpGetLivingEntityData { entity -> entity.isSprinting.asActionResult })
		register("is_baby", "awaqdwaaw", HexDir.SOUTH_WEST, OpGetLivingEntityData { entity -> entity.isBaby.asActionResult })
		register("breedable", "awaaqdqaawa", HexDir.EAST, OpGetLivingEntityData { entity ->
			if (entity !is Animal)
				return@OpGetLivingEntityData listOf(NullIota())
			return@OpGetLivingEntityData entity.isInLove.asActionResult
		})
		register("entity_vehicle", "eqqedwewew", HexDir.EAST, OpGetEntityData { entity -> entity.vehicle.asActionResult })
		register("entity_passengers", "qeeqawqwqw", HexDir.EAST, OpGetEntityData { entity -> entity.passengers.map(::EntityIota).asActionResult })
		register("angry_at", "aqwedewwded", HexDir.SOUTH_WEST, OpGetAngryAt)
		register("angry_time", "aqawwqaqwed", HexDir.NORTH_EAST, OpGetAngryTime)
		register("last_attacker", "qqqwaeqa", HexDir.NORTH_WEST, OpGetAttacker)
		register("last_attacked", "deqdweee", HexDir.EAST, OpGetLivingEntityData { entity -> (entity.tickCount - entity.lastHurtByMobTimestamp).asActionResult })
		register("entity_name", "edeweedw", HexDir.SOUTH_WEST, OpGetEntityData { it.name.asActionResult })
		register("pet_owner", "qdaqwawqeewde", HexDir.WEST, OpPetOwner)
		register("is_monster", "qaedwaa", HexDir.NORTH_EAST, OpGetEntityData { (it is Enemy).asActionResult })
		register("absorption_hearts", "waawedwdwd", HexDir.NORTH_EAST, OpGetLivingEntityData { entity -> entity.absorptionAmount.asActionResult })

		register("env_ambit", "wawaw", HexDir.EAST, OpGetAmbit)
		register("env_staff", "waaq", HexDir.NORTH_EAST, OpGetEnvData { env -> (env is StaffCastEnv).asActionResult })
		register("env_offhand", "qaqqqwaaq", HexDir.NORTH_EAST, OpGetEnvData { env -> (env.castingHand == InteractionHand.MAIN_HAND).asActionResult })
		register("env_packaged_hex", "waaqwwaqqqqq", HexDir.NORTH_EAST, OpGetEnvData { env -> (env is PackagedItemCastEnv).asActionResult })
		register("env_circle", "waaqdeaqwqae", HexDir.NORTH_EAST, OpGetEnvData { env -> (env is CircleCastEnv).asActionResult })

		register("get_player_hunger", "qqqadaddw", HexDir.WEST, OpGetPlayerData { player -> player.foodData.foodLevel.asActionResult })
		register("get_player_saturation", "qqqadaddq", HexDir.WEST, OpGetPlayerData { player -> player.foodData.saturationLevel.asActionResult })
		register("get_hunger", "adaqqqddqe", HexDir.WEST, OpGetFoodTypeData { food, _ -> food.nutrition().asActionResult })
		// 1.21 stores the final saturation (nutrition * modifier * 2); undo that to keep returning the modifier like before
		register("get_saturation", "adaqqqddqw", HexDir.WEST, OpGetFoodTypeData { food, _ -> (if (food.nutrition() == 0) 0f else food.saturation() / (food.nutrition() * 2f)).asActionResult })
		register("is_meat", "adaqqqddaed", HexDir.WEST, OpGetFoodTypeData { _, item -> item.defaultInstance.`is`(ItemTags.MEAT).asActionResult })  // 1.21: meat is an item tag, no longer a food flag
		register("is_snack", "adaqqqddaq", HexDir.WEST, OpGetFoodTypeData { food, _ -> (food.eatSeconds() < 1.6f).asActionResult })  // 1.21: 'snack' (fast food) = shorter than the default 1.6s
		register("edible", "adaqqqdd", HexDir.WEST, OpGetItemTypeData { item -> item.components().has(DataComponents.FOOD).asActionResult })

		register("get_stack", "edeedq", HexDir.WEST, OpItemIota)
		register("create_stack", "qaqqae", HexDir.EAST, OpCreateStack)
		register("get_mainhand", "qaqqqq", HexDir.NORTH_EAST, OpGetHeldStack(InteractionHand.MAIN_HAND))
		register("get_offhand", "edeeee", HexDir.NORTH_WEST, OpGetHeldStack(InteractionHand.OFF_HAND))
		register("get_armor", "qaqddqeeeeqd", HexDir.NORTH_EAST, OpGetArmor)
		register("get_ender_chest", "qaqdqaqdeeewedw", HexDir.NORTH_EAST, OpGetEnderInventory)
		register("get_inventory", "edeeeeeqdee", HexDir.WEST, OpGetInventory)
		register("get_block_inventory", "qaqqqqqeaqq", HexDir.EAST, OpGetContainer)
		register("count_stack", "qaqqwqqqw", HexDir.EAST, OpGetItemStackData { stack -> stack.count.asActionResult })
		register("count_max_stack", "edeeweeew", HexDir.WEST, OpGetItemTypeData { item -> item.defaultMaxStackSize.asActionResult })
		register("damage_stack", "eeweeewdeq", HexDir.NORTH_EAST, OpGetItemStackData { stack -> stack.damageValue.asActionResult })
		register("damage_max_stack", "qqwqqqwaqe", HexDir.NORTH_WEST, OpGetItemTypeData { item -> item.components().getOrDefault(DataComponents.MAX_DAMAGE, 0).asActionResult })
		register("item_variant", "dwaawaqwa", HexDir.WEST, OpGetItemStackData { stack ->
			if (stack.item is VariantItem)
				return@OpGetItemStackData (stack.item as VariantItem).getVariant(stack).asActionResult
			return@OpGetItemStackData listOf(NullIota())
		})
		register("item_variant_max", "dwaawaqwawq", HexDir.WEST, OpGetItemStackData { stack ->
			if (stack.item is VariantItem)
				return@OpGetItemStackData (stack.item as VariantItem).numVariants().asActionResult
			return@OpGetItemStackData listOf(NullIota())
		})
		register("item_name", "qwawqwaqea", HexDir.SOUTH_EAST, OpGetItemStackData { stack -> stack.hoverName.asActionResult })
		register("item_lore", "dwewdwedea", HexDir.NORTH_WEST, OpGetItemStackData { stack ->
			stack.get(DataComponents.LORE)?.lines()
				?.map { DisplayIota.createSanitized(it) }?.asActionResult
				?: return@OpGetItemStackData listOf<Iota>().asActionResult
		})
		register("read_book", "awqqwaqd", HexDir.WEST, OpReadBook)
		register("book_sources", "eaedweew", HexDir.EAST, OpBookSources)
		register("item_rarity", "wqqed", HexDir.NORTH_EAST, OpGetItemStackData { stack -> stack.rarity.ordinal.asActionResult })

		// "env_media" (dde, WEST) is now built into Hex Casting 0.12 as hexcasting:get_media with identical
		// behaviour, so it is no longer registered here (it would override Hex Casting's own pattern).
		register("get_media", "ddew", HexDir.WEST, OpGetMedia)
		register("get_max_media", "ddea", HexDir.EAST, OpGetMaxMedia)

		register("cat_variant", "wqwqqwqwawaaw", HexDir.SOUTH_WEST, OpGetCatVariant)
		register("creeper_fuse", "dedwaqwede", HexDir.WEST, OpGetCreeperFuse)
		register("get_item_frame_rotation", "ewdwewdea", HexDir.NORTH_EAST, OpGetItemFrameRotation)
		register("set_item_frame_rotation", "awqwawqaa", HexDir.SOUTH_WEST, OpSetItemFrameRotation)
		register("painting_variant", "wawwwqwwawwwqadaqeda", HexDir.SOUTH_WEST, OpGetPaintingVariant)

		register("get_effects_entity", "wqqq", HexDir.SOUTH_WEST, OpGetLivingEntityData { entity -> entity.activeEffects.map { StatusEffectIota(it.effect) }.asActionResult })
		register("get_effects_item", "wqqqadee", HexDir.SOUTH_WEST, OpGetPrescription)
		register("get_effect_category", "wqqqaawd", HexDir.SOUTH_WEST, OpGetStatusEffectCategory)
		register("get_effect_amplifier", "wqqqaqwa", HexDir.SOUTH_WEST, OpGetStatusEffectInstanceData { it.amplifier.asActionResult })
		register("get_effect_duration", "wqqqaqwdd", HexDir.SOUTH_WEST, OpGetStatusEffectInstanceData { it.duration.asActionResult })

		register("block_tags", "qaqqqqqwqqd", HexDir.EAST, OpBlockTags)
		register("entity_tags", "qaqqqqwqqd", HexDir.NORTH_EAST, OpEntityTags)
		register("item_tags", "aqawawqqqd", HexDir.EAST, OpItemTags)

		register("villager_level", "qeqwqwqwqwqeqawdaeaeaeaeaea", HexDir.EAST, OpGetVillagerData { villager -> villager.villagerData.level.asActionResult })
		register("villager_profession", "qeqwqwqwqwqeqawewawqwawadeeeee", HexDir.EAST, OpGetVillagerData { it.villagerData.profession.name().asActionResult })
		register("villager_type", "qeqwqwqwqwqeqaweqqqqqwded", HexDir.EAST, OpGetVillagerData { it.villagerData.type.toString().asActionResult })
		register("biome_to_villager", "qeqwqwqwqwqeqawewwqqwwqwwqqww", HexDir.EAST, OpVillagerTypeFromBiome)

		register("get_weather", "eweweweweweeeaedqdqde", HexDir.WEST, OpGetWorldData { world -> (if (world.isThundering) 2.0 else if (world.isRaining) 1.0 else 0.0).asActionResult })
		register("get_light", "wqwqwqwqwqwaeqqqqaeqaeaeaeaw", HexDir.SOUTH_WEST, OpGetPositionData { world, position -> world.getMaxLocalRawBrightness(position).asActionResult })
		register("get_power", "qwqwqwqwqwqqwwaadwdaaww", HexDir.EAST, OpGetPositionData { world, position -> world.getBestNeighborSignal(position).asActionResult })
		register("get_comparator", "eweweweweweewwddawaddww", HexDir.WEST, OpGetPositionData { world, position ->
			val state = world.getBlockState(position)
			if (state.hasAnalogOutputSignal())
				return@OpGetPositionData state.getAnalogOutputSignal(world, position).asActionResult
			return@OpGetPositionData listOf(NullIota())
		})
		register("get_day", "wwawwawwqqawwdwwdwwaqwqwqwqwq", HexDir.SOUTH_EAST, OpGetWorldData { world -> (world.dayTime.toDouble() / 24000.0).asActionResult })
		register("get_time", "wddwaqqwqaddaqqwddwaqqwqaddaq", HexDir.SOUTH_EAST, OpGetWorldData { world -> world.gameTime.asActionResult })
		register("get_biome", "qwqwqawdqqaqqdwaqwqwq", HexDir.WEST, OpGetPositionData { world, position -> world.getBiome(position).unwrapKey().get().asActionResult })
		register("get_dimension", "qwqwqwqwqwqqaedwaqd", HexDir.WEST, OpGetWorldData { it.asActionResult })
		register("get_moon", "eweweweweweeweeedadw", HexDir.WEST, OpGetWorldData { it.moonBrightness.asActionResult })
		register("get_slime", "eweweweweweeweeeeewdeee", HexDir.WEST, OpGetPositionData { world, position ->
			val chunk = ChunkPos(position)
			(WorldgenRandom.seedSlimeChunk(chunk.x, chunk.z, world.seed, 987234911L).nextInt(10) == 0).asActionResult
		})
		register("get_chunk_loaded", "eweweweweweeedaawaqd", HexDir.WEST, OpGetChunkLoaded)
		register("get_einstein", "aqwawqwqqwqwqwqwqwq", HexDir.SOUTH_WEST, OpGetWorldData { it.dimensionType().natural().asActionResult })

		register("set_item_name", "qwawqwaadwa", HexDir.SOUTH_EAST, OpItemName)
		register("set_item_lore", "dwewdweedwa", HexDir.NORTH_WEST, OpItemLore)
	}

	private fun unit(direction: Direction) = Vec3.atLowerCornerOf(direction.normal)

	fun register(name: String, signature: String, startDir: HexDir, action: Action): ActionRegistryEntry =
		ActionRegistryEntry(HexPattern.fromAngleString(signature, startDir), action).also { sink(HexposeMain.id(name), it) }
}