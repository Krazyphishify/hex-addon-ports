package gay.`object`.hexdebug.registry

import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.network.chat.Component
import net.minecraft.world.item.CreativeModeTab

object HexDebugCreativeTabs : HexDebugRegistrar<CreativeModeTab>(
    Registries.CREATIVE_MODE_TAB,
    { BuiltInRegistries.CREATIVE_MODE_TAB },
) {
    val HEX_DEBUG = make("hexdebug") {
        icon { HexDebugItems.DEBUGGER.value.noIconsInstance }
        displayItems { _, output ->
            output.accept(HexDebugItems.DEBUGGER.value.defaultInstance)
            output.accept(HexDebugItems.QUENCHED_DEBUGGER.value.defaultInstance)
            // replaces Architectury's arch${'$'}tab item property, which isn't available without interface injection
            for (entry in HexDebugItems.entries) {
                if (entry == HexDebugItems.DEBUGGER || entry == HexDebugItems.QUENCHED_DEBUGGER) continue
                output.accept(entry.value)
            }
        }
    }

    @Suppress("SameParameterValue")
    private fun make(name: String, action: CreativeModeTab.Builder.() -> Unit) = register(name) {
        CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.$name"))
            .apply(action)
            .build()
    }
}
