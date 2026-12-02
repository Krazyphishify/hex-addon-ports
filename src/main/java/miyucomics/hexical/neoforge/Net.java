package miyucomics.hexical.neoforge;

import miyucomics.hexical.HexicalMain;
import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * NeoForge 1.21.1 port of the Fabric networking calls upstream used
 * ({@code PacketByteBufs}, {@code ServerPlayNetworking}, {@code ClientPlayNetworking}).
 * Each channel id becomes its own NeoForge payload type that carries the raw bytes upstream wrote, so the
 * original write/read code is kept. Handlers run on the main thread (NeoForge's default).
 */
public final class Net {
    public record Raw(CustomPacketPayload.Type<Raw> type, byte[] data) implements CustomPacketPayload {
    }

    private static final Map<ResourceLocation, Channel> TYPES = new LinkedHashMap<>();
    private static final Map<ResourceLocation, BiConsumer<ServerPlayer, FriendlyByteBuf>> SERVER = new LinkedHashMap<>();
    private static final Map<ResourceLocation, Consumer<FriendlyByteBuf>> CLIENT = new LinkedHashMap<>();

    private record Channel(CustomPacketPayload.Type<Raw> type, boolean toServer) {
    }

    private Net() {
    }

    public static void declareS2C(ResourceLocation id) {
        TYPES.put(id, new Channel(new CustomPacketPayload.Type<>(id), false));
    }

    public static void declareC2S(ResourceLocation id) {
        TYPES.put(id, new Channel(new CustomPacketPayload.Type<>(id), true));
    }

    public static void registerServerReceiver(ResourceLocation id, BiConsumer<ServerPlayer, FriendlyByteBuf> handler) {
        SERVER.put(id, handler);
    }

    public static void registerClientReceiver(ResourceLocation id, Consumer<FriendlyByteBuf> handler) {
        CLIENT.put(id, handler);
    }

    /** Same shape as Fabric's ServerPlayNetworking.PlayChannelHandler; the two unused slots are always null. */
    @FunctionalInterface
    public interface ServerHandler {
        void receive(net.minecraft.server.MinecraftServer server, ServerPlayer player, Object handler, FriendlyByteBuf buf, Object responseSender);
    }

    public static void registerGlobalReceiver(ResourceLocation id, ServerHandler handler) {
        registerServerReceiver(id, (player, buf) -> handler.receive(player.server, player, null, buf, null));
    }

    public static void send(ServerPlayer player, ResourceLocation id, FriendlyByteBuf buf) {
        sendToPlayer(player, id, buf);
    }

    /** A vanilla packet carrying this channel's payload, for code that sends packets directly. */
    public static net.minecraft.network.protocol.Packet<?> createS2CPacket(ResourceLocation id, FriendlyByteBuf buf) {
        return new net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket(wrap(id, buf));
    }

    public static FriendlyByteBuf create() {
        return new RegistryFriendlyByteBuf(Unpooled.buffer(), Registries.access());
    }

    /** 1.21 removed FriendlyByteBuf.writeComponent/readComponent; buffers from {@link #create()} support this. */
    public static void writeComponent(FriendlyByteBuf buf, net.minecraft.network.chat.Component component) {
        net.minecraft.network.chat.ComponentSerialization.TRUSTED_STREAM_CODEC.encode(asRegistryBuf(buf), component);
    }

    public static net.minecraft.network.chat.Component readComponent(FriendlyByteBuf buf) {
        return net.minecraft.network.chat.ComponentSerialization.TRUSTED_STREAM_CODEC.decode(asRegistryBuf(buf));
    }

    /** 1.21 removed FriendlyByteBuf.writeItem/readItem; item stacks now need a registry-aware buffer. */
    public static void writeItemStack(FriendlyByteBuf buf, net.minecraft.world.item.ItemStack stack) {
        net.minecraft.world.item.ItemStack.OPTIONAL_STREAM_CODEC.encode(asRegistryBuf(buf), stack);
    }

    public static net.minecraft.world.item.ItemStack readItemStack(FriendlyByteBuf buf) {
        return net.minecraft.world.item.ItemStack.OPTIONAL_STREAM_CODEC.decode(asRegistryBuf(buf));
    }

    private static RegistryFriendlyByteBuf asRegistryBuf(FriendlyByteBuf buf) {
        return buf instanceof RegistryFriendlyByteBuf r ? r : new RegistryFriendlyByteBuf(buf, Registries.access());
    }

    private static Raw wrap(ResourceLocation id, FriendlyByteBuf buf) {
        var type = TYPES.get(id);
        if (type == null) throw new IllegalStateException("Undeclared Hexical channel " + id);
        byte[] data = new byte[buf.readableBytes()];
        buf.getBytes(buf.readerIndex(), data);
        return new Raw(type.type(), data);
    }

    public static void sendToPlayer(ServerPlayer player, ResourceLocation id, FriendlyByteBuf buf) {
        PacketDistributor.sendToPlayer(player, wrap(id, buf));
    }

    public static void sendToServer(ResourceLocation id, FriendlyByteBuf buf) {
        PacketDistributor.sendToServer(wrap(id, buf));
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("1");
        for (var entry : TYPES.entrySet()) {
            var id = entry.getKey();
            var type = entry.getValue();
            StreamCodec<RegistryFriendlyByteBuf, Raw> codec = StreamCodec.of(
                (out, raw) -> {
                    out.writeVarInt(raw.data().length);
                    out.writeBytes(raw.data());
                },
                in -> {
                    int len = in.readVarInt();
                    byte[] data = new byte[len];
                    in.readBytes(data);
                    return new Raw(type.type(), data);
                }
            );
            if (type.toServer()) {
                registrar.playToServer(type.type(), codec, (raw, ctx) -> handleServer(id, raw, ctx));
            } else {
                registrar.playToClient(type.type(), codec, (raw, ctx) -> handleClient(id, raw, ctx));
            }
        }
    }

    private static FriendlyByteBuf unwrap(Raw raw, IPayloadContext ctx) {
        return new RegistryFriendlyByteBuf(Unpooled.wrappedBuffer(raw.data()), ctx.player().registryAccess());
    }

    private static void handleServer(ResourceLocation id, Raw raw, IPayloadContext ctx) {
        var handler = SERVER.get(id);
        Player player = ctx.player();
        if (handler == null || !(player instanceof ServerPlayer sp)) return;
        try {
            handler.accept(sp, unwrap(raw, ctx));
        } catch (RuntimeException e) {
            HexicalMain.LOGGER.warn("Hexical: failed to handle {} from {}", id, sp.getName().getString(), e);
        }
    }

    private static void handleClient(ResourceLocation id, Raw raw, IPayloadContext ctx) {
        var handler = CLIENT.get(id);
        if (handler == null) return;
        try {
            handler.accept(unwrap(raw, ctx));
        } catch (RuntimeException e) {
            HexicalMain.LOGGER.warn("Hexical: failed to handle {}", id, e);
        }
    }
}
