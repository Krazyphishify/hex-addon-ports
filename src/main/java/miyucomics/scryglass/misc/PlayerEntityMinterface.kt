package miyucomics.scryglass.misc

import net.minecraft.world.phys.Vec3

interface PlayerEntityMinterface {
	fun getWindowSize(): Vec3
	fun setWindowSize(size: Vec3)
	fun getScryglassState(): ScryglassState
	fun setScryglassState(state: ScryglassState)
}
