package com.bluup.manifestation.server.iota;

import at.petrak.hexcasting.api.casting.iota.Iota;
import at.petrak.hexcasting.api.casting.iota.IotaType;
import at.petrak.hexcasting.api.utils.NBTHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public final class UiCheckboxIota extends Iota implements com.bluup.manifestation.compat.NbtIota {
    private final Iota label;
    private final boolean checked;
    private final int depth;
    private final int size;

    public UiCheckboxIota(Iota label, boolean checked) {
        super(() -> ManifestationUiIotaTypes.UI_CHECKBOX);
        this.label = label;
        this.checked = checked;
        this.depth = label.depth() + 1;
        this.size = 1 + label.size();
    }

    public Iota getLabel() {
        return label;
    }

    public boolean isChecked() {
        return checked;
    }

    @Override
    public boolean isTruthy(@org.jetbrains.annotations.Nullable at.petrak.hexcasting.api.casting.eval.CastingEnvironment env) {
        return true;
    }

    @Override
    protected boolean toleratesOther(Iota that) {
        if (!(that instanceof UiCheckboxIota other)) {
            return false;
        }
        return Iota.tolerates(this.label, other.label) && this.checked == other.checked;
    }

    @Override
    public @NotNull Tag serialize() {
        CompoundTag out = new CompoundTag();
        NBTHelper.put(out, "label", com.bluup.manifestation.compat.IotaNbt.serialize(label));
        NBTHelper.putBoolean(out, "checked", checked);
        return out;
    }

    @Override
    public @Nullable Iterable<Iota> subIotas() {
        return List.of(label);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public int depth() {
        return depth;
    }

    // NeoForge port: Hex 0.12 moved display and hashing onto the iota
    @Override
    public net.minecraft.network.chat.Component display() {
        return ManifestationUiIotaTypes.UI_CHECKBOX.display(serialize());
    }

    @Override
    public int hashCode() {
        return serialize().hashCode();
    }
}
