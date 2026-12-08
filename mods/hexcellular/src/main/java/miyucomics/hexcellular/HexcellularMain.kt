package miyucomics.hexcellular

import at.petrak.hexcasting.api.casting.iota.NullIota
import at.petrak.hexcasting.common.items.storage.ItemThoughtKnot
import at.petrak.hexcasting.common.lib.HexItems
import at.petrak.hexcasting.common.lib.HexRegistries
import com.mojang.brigadier.arguments.StringArgumentType
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.Commands
import net.minecraft.commands.SharedSuggestionProvider
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.item.ItemStack
import net.neoforged.fml.ModContainer
import net.neoforged.fml.common.Mod
import net.neoforged.neoforge.common.NeoForge
import net.neoforged.neoforge.event.RegisterCommandsEvent
import net.neoforged.neoforge.registries.RegisterEvent

@Mod(HexcellularMain.MOD_ID)
class HexcellularMain(container: ModContainer) {
	init {
		container.eventBus!!.addListener { event: RegisterEvent ->
			event.register(HexRegistries.ACTION) { helper ->
				HexcellularActions.init()
				HexcellularActions.actions.forEach { (id, entry) -> helper.register(id, entry) }
			}
			event.register(HexRegistries.IOTA_TYPE) { helper ->
				helper.register(id("property"), PropertyIota.TYPE)
			}
		}

		NeoForge.EVENT_BUS.addListener { event: RegisterCommandsEvent ->
			event.dispatcher.register(Commands.literal("hexcellular")
				.requires { source -> source.hasPermission(2) }
				.then(createPropertySubcommand("giveProperty") { context, world, property ->
					val player = context.source.playerOrException
					val stack = ItemStack(HexItems.THOUGHT_KNOT.get())
					(stack.item as ItemThoughtKnot).writeDatum(stack, PropertyIota(property, false))
					player.inventory.add(stack)
					context.source.sendSuccess({ Component.translatable("hexcellular.property.given", property, player.name) }, false)
					if (!StateStorage.listProperties(world).contains(property))
						StateStorage.setProperty(world, property, NullIota())
					return@createPropertySubcommand 1
				})
				.then(createPropertySubcommand("removeProperty") { context, world, property ->
					StateStorage.removeProperty(world, property)
					context.source.sendSuccess({ Component.translatable("hexcellular.property.removed", property) }, false)
					return@createPropertySubcommand 1
				})
			)
		}
	}

	fun createPropertySubcommand(name: String, method: (CommandContext<CommandSourceStack>, ServerLevel, String) -> Int): LiteralArgumentBuilder<CommandSourceStack> {
		return Commands.literal(name)
			.then(Commands.argument("property", StringArgumentType.word()).suggests { context, builder ->
				StateStorage.listProperties(context.source.level).filter { SharedSuggestionProvider.matchesSubStr(builder.remaining, it) }.forEach(builder::suggest)
				builder.buildFuture()
			}.executes { method(it, it.source.level, StringArgumentType.getString(it, "property")) }
		)
	}

	companion object {
		const val MOD_ID: String = "hexcellular"
		fun id(string: String): ResourceLocation = ResourceLocation.fromNamespaceAndPath(MOD_ID, string)
	}
}
