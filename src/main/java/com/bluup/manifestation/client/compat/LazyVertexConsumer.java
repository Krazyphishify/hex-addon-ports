package com.bluup.manifestation.client.compat;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;

/**
 * NeoForge 1.21.1 port helper. Upstream fetched several consumers from one MultiBufferSource up front and then
 * wrote to them interleaved. In 1.21, asking a buffer source for a different (non-fixed) render type finishes the
 * previous builder, and writing to it afterwards throws "Not building!". This resolves the consumer each time a
 * vertex starts, so interleaved use keeps working.
 */
public final class LazyVertexConsumer implements VertexConsumer {
    private final MultiBufferSource source;
    private final RenderType type;
    private VertexConsumer current;

    public LazyVertexConsumer(MultiBufferSource source, RenderType type) {
        this.source = source;
        this.type = type;
    }

    public static VertexConsumer of(MultiBufferSource source, RenderType type) {
        return new LazyVertexConsumer(source, type);
    }

    private VertexConsumer cur() {
        if (current == null) {
            current = source.getBuffer(type);
        }
        return current;
    }

    @Override
    public VertexConsumer addVertex(float x, float y, float z) {
        current = source.getBuffer(type);
        current.addVertex(x, y, z);
        return this;
    }

    @Override
    public VertexConsumer setColor(int r, int g, int b, int a) {
        cur().setColor(r, g, b, a);
        return this;
    }

    @Override
    public VertexConsumer setUv(float u, float v) {
        cur().setUv(u, v);
        return this;
    }

    @Override
    public VertexConsumer setUv1(int u, int v) {
        cur().setUv1(u, v);
        return this;
    }

    @Override
    public VertexConsumer setUv2(int u, int v) {
        cur().setUv2(u, v);
        return this;
    }

    @Override
    public VertexConsumer setNormal(float x, float y, float z) {
        cur().setNormal(x, y, z);
        return this;
    }
}
