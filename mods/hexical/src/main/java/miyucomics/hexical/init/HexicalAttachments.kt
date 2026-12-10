package miyucomics.hexical.init

import at.petrak.hexcasting.api.addldata.ADMediaHolder
import at.petrak.hexcasting.api.misc.MediaConstants
import at.petrak.hexcasting.forge.cap.HexCapabilities
import at.petrak.hexcasting.forge.cap.adimpl.CapStaticMediaHolder
import com.mojang.serialization.Codec
import miyucomics.hexical.HexicalMain
import miyucomics.hexical.feature.confection.HexburstIotaHolder
import miyucomics.hexical.feature.specklike.mesh.MeshChronicler
import miyucomics.hexical.feature.specklike.speck.SpeckChronicler
import miyucomics.hexical.feature.specklike.strand.StrandChronicler
import miyucomics.hexical.neoforge.HexicalRegistrar
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.world.entity.Entity
import net.neoforged.bus.api.IEventBus
import net.neoforged.neoforge.attachment.AttachmentType
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent
import net.neoforged.neoforge.registries.NeoForgeRegistries

/**
 * NeoForge 1.21.1 port: replaces upstream's Cardinal Components setup (HexicalCardinalComponents).
 * - The "muted" entity component is now a synced NeoForge data attachment.
 * - The iota holders on specks/strands/meshes and the hexburst, and the gummy's media holder, are now
 *   registered as Hex Casting's NeoForge capabilities.
 */
object HexicalAttachments {
	@JvmField
	val MUTED: AttachmentType<Boolean> = HexicalRegistrar.register(
		NeoForgeRegistries.ATTACHMENT_TYPES, HexicalMain.id("muted"),
		AttachmentType.builder { -> false }.serialize(Codec.BOOL).sync(ByteBufCodecs.BOOL).build()
	)

	@JvmStatic
	fun isMuted(entity: Entity): Boolean = entity.getExistingData(MUTED).orElse(false) // does not attach a default to every entity it checks

	@JvmStatic
	fun toggleMute(entity: Entity) {
		entity.setData(MUTED, !isMuted(entity))
		entity.syncData(MUTED)
	}

	fun init(modBus: IEventBus) {
		modBus.addListener(::registerCapabilities)
	}

	private fun registerCapabilities(event: RegisterCapabilitiesEvent) {
		event.registerEntity(HexCapabilities.Entity.IOTA, HexicalEntities.SPECK_ENTITY) { e, _ -> SpeckChronicler(e) }
		event.registerEntity(HexCapabilities.Entity.IOTA, HexicalEntities.STRAND_ENTITY) { e, _ -> StrandChronicler(e) }
		event.registerEntity(HexCapabilities.Entity.IOTA, HexicalEntities.MESH_ENTITY) { e, _ -> MeshChronicler(e) }
		event.registerEntity(HexCapabilities.Entity.IOTA, HexicalEntities.ANIMATED_SCROLL_ENTITY) { e, _ -> miyucomics.hexical.feature.animated_scrolls.AnimatedScrollChronicler(e) }
		event.registerItem(HexCapabilities.Item.MEDIA, { stack, _ -> CapStaticMediaHolder({ MediaConstants.DUST_UNIT / 10 }, ADMediaHolder.AMETHYST_DUST_PRIORITY, stack) }, HexicalItems.HEX_GUMMY)
		event.registerItem(HexCapabilities.Item.IOTA, { stack, _ -> HexburstIotaHolder(stack) }, HexicalItems.HEXBURST_ITEM)
	}
}
