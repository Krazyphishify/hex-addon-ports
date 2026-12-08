package miyucomics.hexical.feature.colors

import net.minecraft.util.FastColor
import at.petrak.hexcasting.api.casting.asActionResult
import at.petrak.hexcasting.api.casting.castables.ConstMediaAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.iota.Iota
import miyucomics.hexical.feature.dyeing.getColoredDye
import net.minecraft.world.phys.Vec3

object OpDyeIntoColor : ConstMediaAction {
	override val argc = 1
	override fun execute(args: List<Iota>, env: CastingEnvironment): List<Iota> {
		// NeoForge 1.21.1 port: DyeColor's float components became one packed ARGB int
		val dye = args.getColoredDye(0, argc).textureDiffuseColor
		return Vec3(FastColor.ARGB32.red(dye) / 255.0, FastColor.ARGB32.green(dye) / 255.0, FastColor.ARGB32.blue(dye) / 255.0).asActionResult
	}
}