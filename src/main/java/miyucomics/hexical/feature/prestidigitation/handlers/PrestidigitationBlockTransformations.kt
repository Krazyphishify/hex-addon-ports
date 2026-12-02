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
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.server.packs.resources.ResourceManager
import net.minecraft.server.packs.PackType
import net.minecraft.resources.ResourceLocation
import net.minecraft.core.BlockPos
import java.io.InputStreamReader

object PrestidigitationBlockTransformations {
	private val map: MutableMap<Block, BlockState> = mutableMapOf()

	fun init(register: (PrestidigitationHandler) -> Unit) {
		ResourceManagerHelper.get(PackType.SERVER_DATA).registerReloadListener(object : SimpleSynchronousResourceReloadListener {
			override fun getFabricId() = HexicalMain.id("prestidigitation_block_transformations")
			override fun reload(manager: ResourceManager) {
				map.clear()
				manager.listResources("prestidigitation") { it.path.endsWith("block_transformations.json") }.keys.forEach { path ->
					(JsonParser.parseReader(InputStreamReader(manager.getResource(path).get().open(), "UTF-8")) as JsonObject).entrySet().forEach {
						val from = ResourceLocation.parse(it.key)
						val to = ResourceLocation.parse(it.value.asString)
						if (BuiltInRegistries.BLOCK.containsKey(from) || BuiltInRegistries.BLOCK.containsKey(to))
							map[BuiltInRegistries.BLOCK.get(from)] = BuiltInRegistries.BLOCK.get(to).defaultBlockState()
					}
				}
			}
		})

		register(object : PrestidigitationHandlerBlock() {
			override fun canAffectBlock(env: CastingEnvironment, pos: BlockPos) = map.containsKey(getBlock(env, pos))
			override fun affect(env: CastingEnvironment, pos: BlockPos) {
				setBlockState(env, pos, map[getBlock(env, pos)]!!)
			}
		})
	}
}