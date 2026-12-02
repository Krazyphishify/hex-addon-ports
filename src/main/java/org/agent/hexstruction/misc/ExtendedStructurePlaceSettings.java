package org.agent.hexstruction.misc;

import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;

public class ExtendedStructurePlaceSettings extends StructurePlaceSettings {
    private boolean verticalMirror = false;
    private Rotation rotationX = Rotation.NONE;
    private Rotation rotationZ = Rotation.NONE;

    public boolean getVerticalMirror() {
        return verticalMirror;
    }

    public Rotation getRotationX() {
        return rotationX;
    }

    public Rotation getRotationZ() {
        return rotationZ;
    }

    public void setVerticalMirror(boolean verticalMirror) {
        this.verticalMirror = verticalMirror;
    }

    public void setRotationX(Rotation rotationX) {
        this.rotationX = rotationX;
    }

    public void setRotationZ(Rotation rotationZ) {
        this.rotationZ = rotationZ;
    }

    /**
     * The transformations a structure iota carries (mirror, rotation and the three added here).
     * Upstream's transformation patterns changed the iota's settings in place, which also changed every
     * copy of that iota on the stack; the port copies them instead.
     */
    public ExtendedStructurePlaceSettings copyTransforms() {
        ExtendedStructurePlaceSettings out = new ExtendedStructurePlaceSettings();
        out.setMirror(this.getMirror());
        out.setRotation(this.getRotation());
        out.setVerticalMirror(this.verticalMirror);
        out.setRotationX(this.rotationX);
        out.setRotationZ(this.rotationZ);
        return out;
    }
}
