package miyucomics.hexical.misc

import net.minecraft.world.phys.Vec3

object ClientStorage {
	@JvmField
	var ticks: Int = 0
	var lesserSentinels: MutableList<Vec3> = mutableListOf()
	var mediaLog: miyucomics.hexical.feature.media_log.MediaLogField = miyucomics.hexical.feature.media_log.MediaLogField()
}