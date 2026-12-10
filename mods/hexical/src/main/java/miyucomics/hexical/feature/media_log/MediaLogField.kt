package miyucomics.hexical.feature.media_log

import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.eval.env.PackagedItemCastEnv
import at.petrak.hexcasting.api.casting.eval.env.StaffCastEnv
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.math.HexPattern
import miyucomics.hexical.HexicalMain
import miyucomics.hexical.feature.player_state.getHexicalPlayerState
import miyucomics.hexical.feature.player_state.types.PlayerField
import miyucomics.hexical.neoforge.Registries
import miyucomics.hexical.neoforge.fabric.PacketByteBufs
import miyucomics.hexical.neoforge.fabric.ServerPlayNetworking
import miyucomics.hexpose.utils.RingBuffer
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.ListTag
import net.minecraft.nbt.NbtOps
import net.minecraft.nbt.StringTag
import net.minecraft.nbt.Tag
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.player.Player

/*
 * NeoForge 1.21.1 port: restored from upstream before 1a6ab8b5b. Components are stored as JSON with the server's
 * registry access (1.21 needs it); patterns use Hex 0.12's HexPattern codec.
 */
class MediaLogField : PlayerField {
	var patterns: RingBuffer<HexPattern> = RingBuffer(32)
	var stack: RingBuffer<Component> = RingBuffer(8)
	var mishap: Component = Component.empty()

	fun saveMishap(text: Component) {
		mishap = text
	}

	fun pushPattern(pattern: HexPattern) {
		patterns.add(pattern)
	}

	fun saveStack(iotas: List<Iota>) {
		stack.clear()
		iotas.forEach { iota -> stack.add(iota.display()) }
	}

	override fun readNbt(compound: CompoundTag) {
		if (!compound.contains("media_log"))
			return
		fromNbt(compound.getCompound("media_log"))
	}

	override fun writeNbt(compound: CompoundTag) {
		compound.put("media_log", toNbt())
	}

	fun fromNbt(log: CompoundTag) {
		log.getList("patterns", Tag.TAG_COMPOUND.toInt()).forEach { tag -> HexPattern.CODEC.parse(NbtOps.INSTANCE, tag).result().ifPresent(patterns::add) }
		log.getList("stack", Tag.TAG_STRING.toInt()).forEach { tag -> Component.Serializer.fromJson(tag.asString, Registries.access())?.let(stack::add) }
		mishap = Component.Serializer.fromJson(log.getString("mishap"), Registries.access()) ?: Component.empty()
	}

	fun toNbt(): CompoundTag = CompoundTag().also { compound ->
		compound.put("patterns", ListTag().also { list -> patterns.buffer.forEach { pattern -> HexPattern.CODEC.encodeStart(NbtOps.INSTANCE, pattern).result().ifPresent(list::add) } })
		compound.put("stack", ListTag().also { list -> stack.buffer.forEach { iota -> list.add(StringTag.valueOf(Component.Serializer.toJson(iota, Registries.access()))) } })
		compound.putString("mishap", Component.Serializer.toJson(mishap, Registries.access()))
	}

	fun toPacket(): FriendlyByteBuf {
		val buf = PacketByteBufs.create()
		buf.writeNbt(this.toNbt())
		return buf
	}

	companion object {
		val MEDIA_LOG_CHANNEL: ResourceLocation = HexicalMain.id("media_log")

		@JvmStatic
		fun isEnvCompatible(env: CastingEnvironment) = env is StaffCastEnv || env is PackagedItemCastEnv
	}
}

fun Player.getMediaLog() = this.getHexicalPlayerState().get(MediaLogField::class)
fun ServerPlayer.syncMediaLog() = ServerPlayNetworking.send(this, MediaLogField.MEDIA_LOG_CHANNEL, this.getMediaLog().toPacket())
