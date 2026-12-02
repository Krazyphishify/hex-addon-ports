package miyucomics.efhexs.misc

import at.petrak.hexcasting.api.casting.eval.vm.CastingImage
import at.petrak.hexcasting.api.casting.eval.vm.ImageComponentType
import net.minecraft.core.UUIDUtil
import net.minecraft.core.BlockPos
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.level.ChunkPos
import net.minecraft.world.phys.Vec3
import java.util.UUID

// Upstream kept the Haunt targets in CastingImage.userData under "efhexs_targets"; Hex Casting 0.12
// replaced userData with typed image components, so they live in this component instead.
object Targets {
	@JvmField
	val TYPE: ImageComponentType<List<UUID>> = ImageComponentType(
		UUIDUtil.CODEC.listOf(),
		UUIDUtil.STREAM_CODEC.apply(ByteBufCodecs.list()),
		false
	)

	/** Players that should see an effect at [pos]: those tracking that chunk, narrowed to the Haunt list if one is set. */
	fun receivers(level: ServerLevel, image: CastingImage?, pos: Vec3): List<ServerPlayer> {
		val watching = level.chunkSource.chunkMap.getPlayers(ChunkPos(BlockPos.containing(pos)), false)
		val targets = image?.getComponent(TYPE) ?: return watching
		return watching.filter { it.uuid in targets }
	}
}
