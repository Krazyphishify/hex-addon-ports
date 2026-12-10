package miyucomics.hexical.feature.animated_scrolls

import at.petrak.hexcasting.api.addldata.ADIotaHolder
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.iota.PatternIota

class AnimatedScrollChronicler(val scroll: AnimatedScrollEntity) : ADIotaHolder {
	override fun writeable() = true
	override fun readIota(): Iota? = scroll.pattern?.let(::PatternIota)
	override fun writeIota(iota: Iota?, simulate: Boolean): Boolean = when (iota) {
		null -> {
			if (!simulate)
				scroll.setPatternAndUpdate(null)
			true
		}
		is PatternIota -> {
			if (!simulate)
				scroll.setPatternAndUpdate(iota.pattern)
			true
		}
		else -> false
	}
}
