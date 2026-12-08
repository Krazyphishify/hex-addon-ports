package miyucomics.scryglass

import at.petrak.hexcasting.common.lib.HexRegistries
import miyucomics.scryglass.misc.PlayerEntityMinterface
import miyucomics.scryglass.misc.ScryglassActions
import miyucomics.scryglass.network.ScryglassNetworking
import miyucomics.scryglass.visions.LineVision
import miyucomics.scryglass.visions.RectVision
import miyucomics.scryglass.visions.TextVision
import miyucomics.scryglass.visions.Visions
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerPlayer
import net.minecraft.util.FastColor
import net.minecraft.world.phys.Vec3
import net.neoforged.fml.ModContainer
import net.neoforged.fml.common.Mod
import net.neoforged.neoforge.common.NeoForge
import net.neoforged.neoforge.event.entity.player.PlayerEvent
import net.neoforged.neoforge.registries.RegisterEvent
import org.joml.Vector3f

@Mod(ScryglassMain.MOD_ID)
class ScryglassMain(container: ModContainer) {
	init {
		Visions.register(LineVision.TYPE)
		Visions.register(TextVision.TYPE)
		Visions.register(RectVision.TYPE)

		val bus = container.eventBus!!
		bus.addListener { event: RegisterEvent ->
			event.register(HexRegistries.ACTION) { helper ->
				ScryglassActions.init { id, entry -> helper.register(id, entry) }
			}
		}
		bus.addListener(ScryglassNetworking::register)

		NeoForge.EVENT_BUS.addListener { event: PlayerEvent.PlayerLoggedInEvent ->
			val player = event.entity as? ServerPlayer ?: return@addListener
			(player as PlayerEntityMinterface).getScryglassState().prime(player)
		}

		// Respawn / return from the End: keep window size and visions on the new player object.
		// (The Fabric original copied the window size from the new player to the old one, and
		// dropped the visions, so the server forgot them while the client still showed them.)
		NeoForge.EVENT_BUS.addListener { event: PlayerEvent.Clone ->
			val old = event.original as PlayerEntityMinterface
			val new = event.entity as PlayerEntityMinterface
			new.setWindowSize(old.getWindowSize())
			new.setScryglassState(old.getScryglassState())
		}
	}

	companion object {
		const val MOD_ID = "scryglass"
		fun id(string: String): ResourceLocation = ResourceLocation.fromNamespaceAndPath(MOD_ID, string)

		fun floatVector(vec: Vec3) = Vector3f(vec.x.toFloat(), vec.y.toFloat(), vec.z.toFloat())
		fun interpretColor(vec: Vec3) = FastColor.ARGB32.color(255, (vec.x * 255).toInt(), (vec.y * 255).toInt(), (vec.z * 255).toInt())
	}
}
