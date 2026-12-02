package org.agent.hexstruction

import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.iota.IotaType
import at.petrak.hexcasting.api.utils.asTranslatedComponent
import at.petrak.hexcasting.api.utils.darkGreen
import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.UUIDUtil
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.Style
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.level.block.Mirror
import net.minecraft.world.level.block.Rotation
import net.neoforged.neoforge.server.ServerLifecycleHooks
import org.agent.hexstruction.misc.ExtendedStructurePlaceSettings
import java.util.UUID

/**
 * A reference to a saved structure plus its transformations.
 *
 * Upstream kept the Level in the iota to check whether the structure still exists, and wrote that check
 * into the saved tag for the client-side display. In Hex 0.12 iotas are saved with codecs (no level), so
 * truthiness uses the casting environment's server, and the "still exists" flag is worked out when the
 * iota is sent to a client.
 */
class StructureIota @JvmOverloads constructor(
    val uuid: UUID,
    val settings: ExtendedStructurePlaceSettings,
    /** Only meaningful on the client: whether the server still had the structure when this was sent. */
    private val syncedExists: Boolean? = null
) : Iota({ TYPE }) {
    override fun isTruthy(env: CastingEnvironment?): Boolean =
        StructureManager.CheckStructureSaved(env?.world?.server ?: ServerLifecycleHooks.getCurrentServer(), uuid)

    override fun toleratesOther(that: Iota) = typesMatch(this, that) && that is StructureIota && this.uuid == that.uuid

    override fun hashCode() = uuid.hashCode()

    /** A copy with changed transformations (upstream mutated this iota's settings in place). */
    fun withSettings(edit: ExtendedStructurePlaceSettings.() -> Unit) = StructureIota(uuid, settings.copyTransforms().apply(edit))

    private fun referenceExists(): Boolean =
        syncedExists ?: StructureManager.CheckStructureSaved(ServerLifecycleHooks.getCurrentServer(), uuid)

    override fun display(): Component {
        if (referenceExists()) {
            val text1 = "hexstruction.iota.structure.identifier".asTranslatedComponent(uuid.toString().substring(0, 8))
                .withStyle(Style.EMPTY.withFont(ResourceLocation.withDefaultNamespace("illageralt")))
            val text2 = "hexstruction.iota.structure.display"
                .asTranslatedComponent(settings.mirror.toString(), settings.verticalMirror, settings.rotationX.toString(), settings.rotation.toString(), settings.rotationZ.toString())
                .withStyle(Style.EMPTY.withFont(Style.DEFAULT_FONT)).darkGreen
            return text1.append(text2)
        }
        return "hexstruction.iota.structure.empty".asTranslatedComponent.darkGreen
    }

    companion object {
        private val MIRROR: Codec<Mirror> = Codec.STRING.xmap(Mirror::valueOf, Mirror::name)
        private val ROTATION: Codec<Rotation> = Codec.STRING.xmap(Rotation::valueOf, Rotation::name)

        private data class Transforms(val mirror: Mirror, val rotation: Rotation, val verticalMirror: Boolean, val rotationX: Rotation, val rotationZ: Rotation) {
            fun toSettings() = ExtendedStructurePlaceSettings().also {
                it.mirror = mirror; it.rotation = rotation; it.verticalMirror = verticalMirror; it.rotationX = rotationX; it.rotationZ = rotationZ
            }
            companion object {
                fun of(s: ExtendedStructurePlaceSettings) = Transforms(s.mirror, s.rotation, s.verticalMirror, s.rotationX, s.rotationZ)
                // same field names as upstream's "settings" tag
                val CODEC: Codec<Transforms> = RecordCodecBuilder.create { inst ->
                    inst.group(
                        MIRROR.fieldOf("mirror").forGetter(Transforms::mirror),
                        ROTATION.fieldOf("rotation").forGetter(Transforms::rotation),
                        Codec.BOOL.fieldOf("vertical_mirror").forGetter(Transforms::verticalMirror),
                        ROTATION.fieldOf("rotationX").forGetter(Transforms::rotationX),
                        ROTATION.fieldOf("rotationZ").forGetter(Transforms::rotationZ)
                    ).apply(inst, ::Transforms)
                }
                val STREAM_CODEC: StreamCodec<io.netty.buffer.ByteBuf, Transforms> = StreamCodec.composite(
                    ByteBufCodecs.VAR_INT.map({ Mirror.entries[it] }, Mirror::ordinal), Transforms::mirror,
                    ByteBufCodecs.VAR_INT.map({ Rotation.entries[it] }, Rotation::ordinal), Transforms::rotation,
                    ByteBufCodecs.BOOL, Transforms::verticalMirror,
                    ByteBufCodecs.VAR_INT.map({ Rotation.entries[it] }, Rotation::ordinal), Transforms::rotationX,
                    ByteBufCodecs.VAR_INT.map({ Rotation.entries[it] }, Rotation::ordinal), Transforms::rotationZ,
                    ::Transforms
                )
            }
        }

        private val CODEC: MapCodec<StructureIota> = RecordCodecBuilder.mapCodec { inst ->
            inst.group(
                UUIDUtil.CODEC.fieldOf("uuid").forGetter(StructureIota::uuid),
                Transforms.CODEC.fieldOf("settings").forGetter { Transforms.of(it.settings) }
            ).apply(inst) { uuid, t -> StructureIota(uuid, t.toSettings()) }
        }

        private val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, StructureIota> = StreamCodec.of(
            { buf, iota ->
                UUIDUtil.STREAM_CODEC.encode(buf, iota.uuid)
                Transforms.STREAM_CODEC.encode(buf, Transforms.of(iota.settings))
                buf.writeBoolean(iota.referenceExists())
            },
            { buf -> StructureIota(UUIDUtil.STREAM_CODEC.decode(buf), Transforms.STREAM_CODEC.decode(buf).toSettings(), buf.readBoolean()) }
        )

        @JvmField
        val TYPE: IotaType<StructureIota> = object : IotaType<StructureIota>() {
            override fun codec() = CODEC
            override fun streamCodec() = STREAM_CODEC
            override fun color() = 0x118840
        }
    }
}
