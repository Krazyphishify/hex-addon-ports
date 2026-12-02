package miyucomics.hexical.init

import miyucomics.hexical.HexicalMain
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.Registry
import net.minecraft.sounds.SoundEvent

object HexicalSounds {
	val AMETHYST_MELT: SoundEvent = register("amethyst_melt")
	val ITEM_DUNKS: SoundEvent = register("item_dunks")
	val EVOKING_MURMUR: SoundEvent = register("evoking_murmur")
	val LAMP_ACTIVATE: SoundEvent = register("lamp_activate")
	val LAMP_DEACTIVATE: SoundEvent = register("lamp_deactivate")
	val MAGIC_WOOSHES: SoundEvent = register("magic_wooshes")
	@JvmField
	val SUDDEN_REALIZATION: SoundEvent = register("sudden_realization")
	val REPLENISH_AIR: SoundEvent = register("replenish_air")
	val BABELBUG_CHIRPS: SoundEvent = register("babelbug_chirps")
	val HANDBELL_CHIMES: SoundEvent = register("handbell_chimes")

	@Suppress("EmptyMethod")
	fun init() {}

	private fun register(name: String): SoundEvent {
		val id = HexicalMain.id(name)
		val event = SoundEvent.createVariableRangeEvent(id)
		miyucomics.hexical.neoforge.HexicalRegistrar.register(BuiltInRegistries.SOUND_EVENT, id, event)
		return event
	}
}