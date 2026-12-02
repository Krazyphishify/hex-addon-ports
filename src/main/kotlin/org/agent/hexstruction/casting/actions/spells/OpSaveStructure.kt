package org.agent.hexstruction.patterns

import net.minecraft.core.registries.BuiltInRegistries
import at.petrak.hexcasting.api.casting.ParticleSpray
import at.petrak.hexcasting.api.casting.castables.SpellAction
import at.petrak.hexcasting.api.casting.RenderedSpell
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.eval.vm.CastingImage
import at.petrak.hexcasting.api.casting.getVec3
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.mishaps.MishapBadLocation
import at.petrak.hexcasting.api.misc.MediaConstants
import at.petrak.hexcasting.xplat.IXplatAbstractions
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.Vec3
import org.agent.hexstruction.StructureIota
import org.agent.hexstruction.StructureManager
import org.agent.hexstruction.config.HexstructionConfig
import org.agent.hexstruction.misc.ExtendedStructurePlaceSettings
import org.agent.hexstruction.misc.FilterableStructureTemplate
import org.agent.hexstruction.tags.HexstructionBlockTags
import java.util.UUID
import kotlin.math.floor

// origin of structures is lower north-west
object OpSaveStructure : SpellAction {
    override val argc = 2

    override fun execute(args: List<Iota>, env: CastingEnvironment): SpellAction.Result {
        val LSW_bound = getVec3i((args.getVec3(0, argc)))
        val UNE_bound = getVec3i((args.getVec3(1, argc)))

        val bb = BoundingBox.fromCorners(LSW_bound, UNE_bound)

        assertAmbitFromBoundingBox(bb, env)

        // Upstream priced this with a counter the spell only filled in after casting, so it always cost 0.
        // The blocks that would be taken are counted up front instead (the book: 1/8 dust per block).
        var count = 0L
        for (pos in BlockPos.betweenClosed(bb.minX(), bb.minY(), bb.minZ(), bb.maxX(), bb.maxY(), bb.maxZ()))
            if (blockCheck(env.world.getBlockState(pos), pos, env)) count++

        return SpellAction.Result(
            Spell(bb),
            count * (MediaConstants.DUST_UNIT / 8),
            listOf(ParticleSpray.burst(Vec3.atCenterOf(bb.center), 1.0))
        )
    }

    private fun assertAmbitFromBoundingBox(
        bb: BoundingBox,
        env: CastingEnvironment
    ) {
        for (x in bb.minX()..bb.maxX()) {
            for (y in bb.minY()..bb.maxY()) {
                for (z in bb.minZ()..bb.maxZ()) {
                    env.assertPosInRangeForEditing(BlockPos(x, y, z))
                }
            }
        }
    }

    private data class Spell(val bb: BoundingBox) : RenderedSpell {
        var uuid: UUID? = null

        override fun cast(env: CastingEnvironment) {
            val origin = BlockPos(bb.minX(), bb.minY(), bb.minZ())
            val bounds = BlockPos(bb.xSpan, bb.ySpan, bb.zSpan)

            val structure = FilterableStructureTemplate()

            structure.fillFromWorld(env.world, origin, bounds, false) {
                blockState, pos -> blockCheck(blockState, pos, env)
            }
            for (i in bb.minX()..bb.maxX()) {
                for (j in bb.maxY()downTo bb.minY()) {
                    for (k in bb.minZ()..bb.maxZ()) {
                        val pos = BlockPos(i, j, k)
                        val blockState = env.world.getBlockState(pos)
                        if (blockCheck(blockState, pos, env)) {
                            if (blockState.hasBlockEntity())
                                env.world.removeBlockEntity(pos)
                            if (!blockState.isAir)
                                env.world.setBlock(pos, Blocks.AIR.defaultBlockState(), 18)
                        }
                    }
                }
            }
            this.uuid = StructureManager.SaveStructure(env.world, structure)
        }

        override fun cast(env: CastingEnvironment, image: CastingImage): CastingImage? {
            cast(env)
            return image.copy(stack = image.stack.appended(StructureIota(uuid!!, ExtendedStructurePlaceSettings())))
        }

    }
}

fun getVec3i(vec: Vec3): Vec3i {
    val x = floor(vec.x).toInt()
    val y = floor(vec.y).toInt()
    val z = floor(vec.z).toInt()

    return Vec3i(x, y, z)
}

internal fun blockCheck(blockState: BlockState, pos: BlockPos, env: CastingEnvironment): Boolean {
    if (blockState.isAir) return false
    if (blockState.`is`(HexstructionBlockTags.STRUCTURE_SAVE_BANNED) && !HexstructionConfig.server.structureConsumeWhitelist.contains(BuiltInRegistries.BLOCK.getKey(blockState.block).toString())) return false
    if (blockState.block.defaultDestroyTime() == -1f) return false
    if (blockState.getDestroySpeed(env.world, pos) < 0f) return false
    if (!IXplatAbstractions.INSTANCE.isBreakingAllowed(
            env.world,
            pos,
            env.world.getBlockState(pos),
            env.castingEntity as? ServerPlayer
        )) return false

    return true
}
