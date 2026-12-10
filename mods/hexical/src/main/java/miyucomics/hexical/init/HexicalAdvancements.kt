package miyucomics.hexical.init

import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import miyucomics.hexical.HexicalMain
import miyucomics.hexical.neoforge.HexicalRegistrar
import net.minecraft.advancements.critereon.ContextAwarePredicate
import net.minecraft.advancements.critereon.EntityPredicate
import net.minecraft.advancements.critereon.SimpleCriterionTrigger
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerPlayer
import java.util.Optional

object HexicalAdvancements {
	val AR = trigger("specklike")
	val CONJURE_CAKE = trigger("conjure_cake")
	val HALLUCINATE = trigger("hallucinate") // restored (removed upstream in bcb199f72)
	val DIY = trigger("diy_conjuring") // restored (removed upstream in 6975c3afa)
	val HEXTITO_QUINE = trigger("hextito_quine")
	val TRANSITION_SHEEP = trigger("transition_sheep")
	val WISH = trigger("wish")

	val EVOCATION_STATISTIC: ResourceLocation = HexicalMain.id("evocation")

	// NeoForge 1.21.1 port: triggers are registered through the trigger_type registry (via RegisterEvent).
	private fun trigger(name: String) = HexicalRegistrar.register(BuiltInRegistries.TRIGGER_TYPES, HexicalMain.id(name), HexicalTrigger())

	fun init() {
		HexicalRegistrar.register(BuiltInRegistries.CUSTOM_STAT, EVOCATION_STATISTIC, EVOCATION_STATISTIC)
	}
}

/** A trigger with no conditions besides the optional player predicate (1.21 replacement for upstream's BaseCriterion). */
class HexicalTrigger : SimpleCriterionTrigger<HexicalTrigger.Instance>() {
	override fun codec(): Codec<Instance> = Instance.CODEC
	fun trigger(player: ServerPlayer) = trigger(player) { true }

	data class Instance(private val playerPredicate: Optional<ContextAwarePredicate>) : SimpleCriterionTrigger.SimpleInstance {
		override fun player() = playerPredicate

		companion object {
			val CODEC: Codec<Instance> = RecordCodecBuilder.create { inst ->
				inst.group(EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(Instance::player)).apply(inst, ::Instance)
			}
		}
	}
}
