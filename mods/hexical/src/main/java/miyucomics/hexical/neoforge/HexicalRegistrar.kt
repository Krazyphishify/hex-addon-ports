package miyucomics.hexical.neoforge

import net.minecraft.core.Holder
import net.minecraft.core.Registry
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.neoforged.neoforge.registries.RegisterEvent

/**
 * NeoForge 1.21.1 port: upstream called Registry.register directly during Fabric's onInitialize. NeoForge only
 * accepts registrations inside each registry's RegisterEvent, so calls are queued here and flushed from that event.
 * The value is returned right away, like Registry.register did.
 */
object HexicalRegistrar {
	private val queued = LinkedHashMap<ResourceKey<out Registry<*>>, MutableList<(RegisterEvent) -> Unit>>()
	private val holders = HashMap<Any, Holder<*>>()

	@JvmStatic
	fun <V : Any, T : V> register(registry: Registry<V>, id: ResourceLocation, value: T): T {
		@Suppress("UNCHECKED_CAST")
		val key = registry.key() as ResourceKey<Registry<V>>
		queued.getOrPut(key) { mutableListOf() }.add { event ->
			event.register(key, id) { value }
			holders[value] = registry.getHolderOrThrow(ResourceKey.create(key, id))
		}
		return value
	}

	/**
	 * Like [register], but builds the value inside the registry's RegisterEvent, for values that need something
	 * registered earlier (a potion needs its effect's holder bound). Returns the value's holder.
	 */
	@JvmStatic
	fun <V : Any> registerLater(registry: Registry<V>, id: ResourceLocation, factory: () -> V): Holder<V> {
		@Suppress("UNCHECKED_CAST")
		val key = registry.key() as ResourceKey<Registry<V>>
		queued.getOrPut(key) { mutableListOf() }.add { event -> event.register(key, id) { factory() } }
		return net.neoforged.neoforge.registries.DeferredHolder.create(key, id)
	}

	@JvmStatic
	fun <V : Any, T : V> register(registry: Registry<V>, key: ResourceKey<V>, value: T): T = register(registry, key.location(), value)

	/** The registry holder for a value queued here, available once its registry has been registered. */
	@Suppress("UNCHECKED_CAST")
	@JvmStatic
	fun <T> holder(value: Any): Holder<T> = holders[value] as? Holder<T>
		?: throw IllegalStateException("$value has not been registered yet")

	private val beforeFirstFlush = mutableListOf<() -> Unit>()

	/**
	 * Runs work the first time any RegisterEvent fires. Blocks, items and entity types take an intrusive registry
	 * holder when constructed, which NeoForge only allows while registries are unfrozen for RegisterEvent, so Hexical's
	 * content objects are first touched from here instead of from the mod constructor.
	 */
	fun beforeFirstRegister(action: () -> Unit) = beforeFirstFlush.add(action)

	fun onRegister(event: RegisterEvent) {
		if (beforeFirstFlush.isNotEmpty()) {
			val actions = beforeFirstFlush.toList()
			beforeFirstFlush.clear()
			actions.forEach { it() }
		}
		val actions = queued.remove(event.registryKey) ?: return
		for (action in actions) action(event)
	}
}
