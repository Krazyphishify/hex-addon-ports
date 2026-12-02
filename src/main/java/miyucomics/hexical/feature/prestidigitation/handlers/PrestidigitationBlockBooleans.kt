package miyucomics.hexical.feature.prestidigitation.handlers

import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import miyucomics.hexical.HexicalMain
import miyucomics.hexical.feature.prestidigitation.interfaces.PrestidigitationHandler
import miyucomics.hexical.feature.prestidigitation.interfaces.PrestidigitationHandlerBlock
import miyucomics.hexical.neoforge.fabric.ResourceManagerHelper
import miyucomics.hexical.neoforge.fabric.SimpleSynchronousResourceReloadListener
import net.minecraft.world.level.block.Block
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.server.packs.resources.ResourceManager
import net.minecraft.server.packs.PackType
import net.minecraft.world.level.block.state.properties.BooleanProperty
import net.minecraft.resources.ResourceLocation
import net.minecraft.core.BlockPos
import java.io.InputStreamReader

object PrestidigitationBlockBooleans {
	private val map: MutableMap<Block, BooleanProperty> = mutableMapOf()

	fun init(register: (PrestidigitationHandler) -> Unit) {
		ResourceManagerHelper.get(PackType.SERVER_DATA).registerReloadListener(object : SimpleSynchronousResourceReloadListener {
			override fun getFabricId() = HexicalMain.id("prestidigitation_block_boolean")
			override fun reload(manager: ResourceManager) {
				map.clear()
				manager.listResources("prestidigitation") { it.path.endsWith("block_booleans.json") }.keys.forEach { path ->
					(JsonParser.parseReader(InputStreamReader(manager.getResource(path).get().open(), "UTF-8")) as JsonObject).entrySet().forEach {
						val id = ResourceLocation.parse(it.key)
						if (BuiltInRegistries.BLOCK.containsKey(id))
							map[BuiltInRegistries.BLOCK.get(id)] = BooleanProperty.create(it.value.asString)
					}
				}
			}
		})

		register(object : PrestidigitationHandlerBlock() {
			override fun canAffectBlock(env: CastingEnvironment, pos: BlockPos) = map.containsKey(getBlock(env, pos))
			override fun affect(env: CastingEnvironment, pos: BlockPos) {
				val state = getBlockState(env, pos)
				setBlockState(env, pos, state.setValue(map[state.block]!!, !state.getValue(map[state.block]!!)))
			}
		})
	}
}