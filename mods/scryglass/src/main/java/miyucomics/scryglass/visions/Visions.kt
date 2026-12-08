package miyucomics.scryglass.visions

import net.minecraft.resources.ResourceLocation

// Replaces the Fabric-only "scryglass:visions" registry. Only Scryglass registers vision types,
// so a plain lookup by id does the same job (same ids on the network and in saves).
object Visions {
	private val types = linkedMapOf<ResourceLocation, VisionType<out AbstractVision>>()

	fun register(type: VisionType<out AbstractVision>) {
		types[type.identifier] = type
	}

	fun get(id: ResourceLocation): VisionType<out AbstractVision>? = types[id]
}
