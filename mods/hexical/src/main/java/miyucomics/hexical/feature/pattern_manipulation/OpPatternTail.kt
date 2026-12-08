package miyucomics.hexical.feature.pattern_manipulation

import at.petrak.hexcasting.api.casting.arithmetic.operator.OperatorBasic
import at.petrak.hexcasting.api.casting.arithmetic.predicates.IotaMultiPredicate
import at.petrak.hexcasting.api.casting.arithmetic.predicates.IotaPredicate
import at.petrak.hexcasting.api.casting.asActionResult
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.math.HexPattern
import at.petrak.hexcasting.common.casting.arithmetic.operator.nextPositiveIntUnderInclusive
import at.petrak.hexcasting.api.casting.iota.DoubleIota
import at.petrak.hexcasting.api.casting.iota.PatternIota

object OpPatternTail : OperatorBasic(2, IotaMultiPredicate.pair(IotaPredicate.ofType(PatternIota.TYPE), IotaPredicate.ofType(DoubleIota.TYPE))) {
	override fun apply(iotas: Iterable<Iota>, env: CastingEnvironment): Iterable<Iota> {
		val it = iotas.iterator().withIndex()
		val pattern = it.nextPattern(arity)
		val length = pattern.signature.toList().size
		val count = it.nextPositiveIntUnderInclusive(length, arity)

		return PatternCompat.of(
			pattern.signature.toList().dropLast(count).fold(pattern.orientation) { dir, angle -> dir * angle },
			pattern.signature.toList().takeLast(count)
		).asActionResult
	}
}