@file:JvmName("HexDebugAbstractions")

package gay.`object`.hexdebug

import gay.`object`.hexdebug.neoforge.HexDebugNeoForge
import gay.`object`.hexdebug.registry.HexDebugRegistrar
import net.neoforged.neoforge.registries.RegisterEvent

fun initRegistries(vararg registries: HexDebugRegistrar<*>) {
    for (registry in registries) {
        initRegistry(registry)
    }
}

// upstream: @ExpectPlatform, implemented in the Forge module the same way
fun <T : Any> initRegistry(registrar: HexDebugRegistrar<T>) {
    HexDebugNeoForge.modBus.addListener { event: RegisterEvent ->
        event.register(registrar.registryKey) { helper ->
            registrar.init(helper::register)
        }
    }
}
