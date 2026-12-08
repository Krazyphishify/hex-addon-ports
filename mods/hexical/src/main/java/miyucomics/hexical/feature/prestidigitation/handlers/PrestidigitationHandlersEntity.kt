package miyucomics.hexical.feature.prestidigitation.handlers

import net.minecraft.world.entity.animal.Cat
import net.minecraft.world.entity.animal.Fox
import net.minecraft.world.entity.animal.Panda
import net.minecraft.world.entity.animal.Pufferfish
import net.minecraft.world.entity.animal.Squid
import net.minecraft.world.entity.animal.Wolf
import net.minecraft.world.entity.animal.horse.Llama
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import miyucomics.hexical.feature.prestidigitation.interfaces.PrestidigitationHandler
import miyucomics.hexical.feature.prestidigitation.interfaces.PrestidigitationHandlerEntity
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.Shearable
import net.minecraft.world.entity.item.PrimedTnt
import net.minecraft.world.entity.decoration.ArmorStand
import net.minecraft.world.entity.decoration.LeashFenceKnotEntity
import net.minecraft.world.entity.monster.Creeper
import net.minecraft.world.entity.monster.EnderMan
import net.minecraft.world.item.ItemStack
import net.minecraft.sounds.SoundSource
import net.minecraft.sounds.SoundEvents

object PrestidigitationHandlersEntity {
	fun init(register: (PrestidigitationHandler) -> Unit) {
		register(PrestidigitationHandlerEntity.simple(ArmorStand::class.java) { stand ->
			stand.setShowArms(!stand.isShowArms())
			stand.playSound(SoundEvents.ARMOR_STAND_PLACE, 1f, 1f)
		})

		register(PrestidigitationHandlerEntity.simple(PrimedTnt::class.java) { tnt ->
			if (tnt.level().getBlockState(tnt.blockPosition()).canBeReplaced()) {
				tnt.level().setBlockAndUpdate(tnt.blockPosition(), Blocks.TNT.defaultBlockState())
				tnt.level().updateNeighborsAt(tnt.blockPosition(), Blocks.TNT)
			}
			tnt.discard()
		})

		register(PrestidigitationHandlerEntity.simple(Creeper::class.java) { creeper ->
			if (creeper.isIgnited) creeper.entityData.set(Creeper.DATA_IS_IGNITED, false)
			else creeper.ignite()
		})

		register(PrestidigitationHandlerEntity.simple(Pufferfish::class.java) { pufferfish ->
			if (pufferfish.puffState != 2) {
				pufferfish.playSound(SoundEvents.PUFFER_FISH_BLOW_UP, 1f, 1f)
				pufferfish.inflateCounter = 0
				pufferfish.deflateTimer = 0
				pufferfish.puffState = 2
			}
		})

		register(PrestidigitationHandlerEntity.simple(Panda::class.java) { it.sneeze(true) })
		register(PrestidigitationHandlerEntity.simple(Wolf::class.java) { it.isWet = true })
		register(PrestidigitationHandlerEntity.simple(Cat::class.java, Cat::hiss))
		register(PrestidigitationHandlerEntity.simple(Squid::class.java, Squid::spawnInk))
		register(PrestidigitationHandlerEntity.simple(EnderMan::class.java) { env, enderman -> enderman.target = env.castingEntity })
		register(PrestidigitationHandlerEntity.simple(Fox::class.java) { fox ->
			fox.spitOutItem(fox.getItemBySlot(EquipmentSlot.MAINHAND))
			fox.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY)
		})

		register(PrestidigitationHandlerEntity.simple(Llama::class.java) { env, llama ->
			if (env.castingEntity != null)
				llama.spit(env.castingEntity)
		})

		register(PrestidigitationHandlerEntity.simple(LeashFenceKnotEntity::class.java) { env, knot ->
			knot.dropItem(env.castingEntity)
			knot.kill()
		})

		register(object : PrestidigitationHandlerEntity<Shearable>(Shearable::class.java) {
			override fun canAffectEntity(env: CastingEnvironment, entity: Entity) = super.canAffectEntity(env, entity) && (entity as Shearable).readyForShearing()
			override fun affect(env: CastingEnvironment, entity: Shearable) {
				entity.shear(SoundSource.MASTER)
			}
		})
	}
}