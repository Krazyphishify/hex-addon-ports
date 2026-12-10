package miyucomics.hexical.feature.hopper

import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.iota.EntityIota
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.iota.NullIota
import at.petrak.hexcasting.api.casting.iota.Vec3Iota
import miyucomics.hexical.feature.hopper.targets.ArmorStandContainer
import miyucomics.hexical.feature.hopper.targets.DispenseEndpoint
import miyucomics.hexical.feature.hopper.targets.DroppedItemEndpoint
import miyucomics.hexical.feature.hopper.targets.InventoryEndpoint
import miyucomics.hexical.feature.hopper.targets.ItemFrameEndpoint
import miyucomics.hexical.feature.hopper.targets.SidedInventoryEndpoint
import miyucomics.hexical.feature.hopper.targets.SlottedInventoryEndpoint
import miyucomics.hexical.feature.hopper.targets.WristpocketEndpoint
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.Container
import net.minecraft.world.WorldlyContainer
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.decoration.ArmorStand
import net.minecraft.world.entity.decoration.ItemFrame
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.entity.vehicle.ChestBoat
import net.minecraft.world.entity.vehicle.MinecartChest
import net.minecraft.world.entity.vehicle.MinecartHopper
import kotlin.math.abs

/*
 * NeoForge 1.21.1 port: restored from upstream before b8e535362 (the Hopper spell moved to FedHex, which has no
 * NeoForge 1.21.1 build). Resolvers are tried in the same order as upstream. Upstream's InitHook registration is
 * replaced by this object's initializer. Chest boats and chest/hopper minecarts are vanilla Containers on 1.21.1, so
 * upstream's ListBackedInventory wrapper is not needed. Block inventories are still found through the vanilla
 * Container interface, as upstream did, not through NeoForge's item-handler capability.
 */
object HopperEndpointRegistry {
	private val resolvers = mutableListOf<HopperEndpointResolver>()

	init {
		register { iota, env, slot ->
			val caster = env.castingEntity
			if (iota is EntityIota && iota.getEntity(env.world) == caster && caster is ServerPlayer && slot == -1)
				return@register WristpocketEndpoint(caster)
			null
		}

		register { iota, env, slot ->
			val caster = env.castingEntity
			if (iota is EntityIota && iota.getEntity(env.world) == caster && caster is ServerPlayer)
				return@register getSlottedInventory(caster.inventory, slot, iota)
			null
		}

		registerInventoryEntity<ArmorStand> { ArmorStandContainer(it) }
		registerInventoryEntity<ChestBoat> { it }
		registerInventoryEntity<MinecartChest> { it }
		registerInventoryEntity<MinecartHopper> { it }
		registerEntityEndpoint<ItemEntity> { DroppedItemEndpoint(it) }
		registerEntityEndpoint<ItemFrame> { ItemFrameEndpoint(it) }

		register { iota, env, slot ->
			if (iota !is Vec3Iota)
				return@register null
			val vec = iota.vec3
			val blockPos = BlockPos.containing(vec)
			env.assertPosInRange(blockPos)
			val inventory = env.world.getBlockEntity(blockPos)
			if (inventory is WorldlyContainer) {
				if (slot != null)
					return@register SlottedInventoryEndpoint(inventory, slot, iota)
				val dx = vec.x - (blockPos.x + 0.5)
				val dy = vec.y - (blockPos.y + 0.5)
				val dz = vec.z - (blockPos.z + 0.5)
				val ax = abs(dx)
				val ay = abs(dy)
				val az = abs(dz)
				val threshold = 0.05
				val direction = when {
					ax < threshold && ay < threshold && az < threshold -> null
					ax >= ay && ax >= az -> if (dx > 0) Direction.EAST else Direction.WEST
					ay >= ax && ay >= az -> if (dy > 0) Direction.UP else Direction.DOWN
					else -> if (dz > 0) Direction.SOUTH else Direction.NORTH
				}

				return@register if (direction != null)
					SidedInventoryEndpoint(inventory, direction)
				else
					InventoryEndpoint(inventory)
			}
			null
		}

		register { iota, env, slot ->
			if (iota !is Vec3Iota)
				return@register null
			val blockPos = BlockPos.containing(iota.vec3)
			env.assertPosInRange(blockPos)
			val inventory = env.world.getBlockEntity(blockPos)
			if (inventory is Container)
				return@register getSlottedInventory(inventory, slot, iota)
			null
		}

		register { iota, env, _ ->
			if (iota is Vec3Iota) {
				env.assertVecInRange(iota.vec3)
				return@register DispenseEndpoint(iota.vec3, env.world)
			}
			null
		}

		register { iota, env, slot ->
			val caster = env.castingEntity
			if (iota is NullIota && caster is Player)
				return@register getSlottedInventory(caster.enderChestInventory, slot, iota)
			null
		}
	}

	fun register(resolver: HopperEndpointResolver) {
		resolvers += resolver
	}

	fun resolve(iota: Iota, env: CastingEnvironment, slot: Int?): HopperEndpoint? = resolvers.firstNotNullOfOrNull { it.resolve(iota, env, slot) }

	fun getSlottedInventory(inventory: Container, slot: Int?, iota: Iota): HopperEndpoint {
		if (slot == null)
			return InventoryEndpoint(inventory)
		return SlottedInventoryEndpoint(inventory, slot, iota)
	}

	private inline fun <reified T : Entity> registerInventoryEntity(crossinline getInventory: (T) -> Container) {
		register { iota, env, slot ->
			val entity = (iota as? EntityIota)?.getEntity(env.world) as? T ?: return@register null
			if (entity.isRemoved) return@register null
			env.assertEntityInRange(entity)
			getSlottedInventory(getInventory(entity), slot, iota)
		}
	}

	private inline fun <reified T : Entity> registerEntityEndpoint(crossinline endpoint: (T) -> HopperEndpoint) {
		register { iota, env, _ ->
			val entity = (iota as? EntityIota)?.getEntity(env.world) as? T ?: return@register null
			if (entity.isRemoved) return@register null
			env.assertEntityInRange(entity)
			endpoint(entity)
		}
	}
}
