package com.bluup.manifestation.client.compat;

import com.mojang.blaze3d.vertex.VertexConsumer;
import org.joml.Matrix3f;
import org.joml.Vector3f;

/**
 * NeoForge 1.21.1 port helper: 1.20's {@code VertexConsumer.normal(Matrix3f, x, y, z)} is gone (1.21 takes a
 * PoseStack.Pose). This applies the same normal matrix to the vertex being built.
 */
public final class VertexCompat {
    private VertexCompat() {
    }

    public static void normal(VertexConsumer vc, Matrix3f normalMatrix, float x, float y, float z) {
        Vector3f n = normalMatrix.transform(new Vector3f(x, y, z));
        vc.setNormal(n.x(), n.y(), n.z());
    }
}
