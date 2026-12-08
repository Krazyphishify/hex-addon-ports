package miyucomics.overevaluate.mishaps

import at.petrak.hexcasting.api.utils.TreeList
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.mishaps.Mishap
import at.petrak.hexcasting.api.pigment.FrozenPigment
import miyucomics.overevaluate.OverevaluateMain
import net.minecraft.network.chat.Component
import net.minecraft.world.item.DyeColor

class NeedsSkippableMishap : Mishap() {
    override fun accentColor(env: CastingEnvironment, errorCtx: Context): FrozenPigment = dyeColor(DyeColor.BLUE)
    override fun errorMessage(env: CastingEnvironment, errorCtx: Context): Component = error(OverevaluateMain.MOD_ID + ":needs_skippable")
    override fun execute(env: CastingEnvironment, errorCtx: Context, stack: TreeList<Iota>): TreeList<Iota> = stack
}