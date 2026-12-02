package com.bluup.manifestation.client.compat;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.common.NeoForge;

import java.util.function.Consumer;

/**
 * NeoForge 1.21.1 replacements for the Fabric client events upstream used
 * (ClientTickEvents.END_CLIENT_TICK, WorldRenderEvents.AFTER_TRANSLUCENT).
 * <p>
 * 1.21 keeps the camera rotation in RenderSystem's model-view matrix, and the pose stack NeoForge passes for the
 * translucent stage starts at identity, which matches what Fabric's 1.20 {@code context.matrixStack()} meant for
 * camera-relative drawing.
 */
public final class ClientEvents {
    private ClientEvents() {
    }

    public static void endClientTick(Consumer<Minecraft> listener) {
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e) -> listener.accept(Minecraft.getInstance()));
    }

    public static void afterTranslucent(Consumer<PoseStack> listener) {
        NeoForge.EVENT_BUS.addListener((RenderLevelStageEvent e) -> {
            if (e.getStage() == RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
                listener.accept(e.getPoseStack());
            }
        });
    }
}
