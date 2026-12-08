package miyucomics.hexical.feature.pattern_manipulation

import at.petrak.hexcasting.api.casting.math.HexAngle
import at.petrak.hexcasting.api.casting.math.HexDir
import at.petrak.hexcasting.api.casting.math.HexPattern
import at.petrak.hexcasting.api.casting.math.HexSignature

/**
 * NeoForge 1.21.1 port: Hex 0.12's HexPattern stores a packed HexSignature instead of a list of angles, and dropped
 * copy(startDir), directions() and finalDir(). These helpers rebuild those from the signature.
 */
object PatternCompat {
	// Same letters Hex uses for angle strings, in HexAngle order: FORWARD, RIGHT, RIGHT_BACK, BACK, LEFT_BACK, LEFT
	private const val ANGLE_CHARS = "wedsaq"

	fun angles(pattern: HexPattern): List<HexAngle> = pattern.signature.toList()

	fun of(orientation: HexDir, angles: List<HexAngle>): HexPattern =
		HexPattern(orientation, HexSignature.fromAnglesStringUnchecked(angles.joinToString("") { ANGLE_CHARS[it.ordinal].toString() }))

	fun withOrientation(pattern: HexPattern, orientation: HexDir) = HexPattern(orientation, pattern.signature)

	/** The direction of every stroke, starting with the pattern's orientation. */
	fun directions(pattern: HexPattern): List<HexDir> = pattern.signature.runningFold(pattern.orientation) { dir, angle -> dir * angle }

	fun finalDir(pattern: HexPattern): HexDir = directions(pattern).last()
}
