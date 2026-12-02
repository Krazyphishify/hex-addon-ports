package com.bluup.manifestation.client.compat;

import com.bluup.manifestation.compat.Net;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

/** NeoForge 1.21.1 port of Fabric's ClientPlayNetworking, on top of {@link Net}. */
public final class ClientNet {
    private ClientNet() {
    }

    /** Same shape as Fabric's PlayChannelHandler; handler and responseSender are always null. */
    @FunctionalInterface
    public interface Handler {
        void receive(Minecraft client, Object handler, FriendlyByteBuf buf, Object responseSender);
    }

    public static void registerGlobalReceiver(ResourceLocation id, Handler handler) {
        Net.registerClientReceiver(id, buf -> handler.receive(Minecraft.getInstance(), null, buf, null));
    }

    public static void send(ResourceLocation id, FriendlyByteBuf buf) {
        Net.sendToServer(id, buf);
    }
}
