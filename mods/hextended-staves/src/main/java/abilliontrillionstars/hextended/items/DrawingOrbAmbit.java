package abilliontrillionstars.hextended.items;

import at.petrak.hexcasting.api.addldata.ADIotaHolder;
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment;
import at.petrak.hexcasting.api.casting.eval.CastingEnvironmentComponent;
import at.petrak.hexcasting.api.casting.iota.EntityIota;
import at.petrak.hexcasting.api.casting.iota.Iota;
import at.petrak.hexcasting.xplat.IXplatAbstractions;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/**
 * Upstream's (unfinished) drawing orb ambit hook. It compared the vector with the bound entity's position
 * using ==, so it never matched; this compares the values, which only matches that exact position.
 */
public class DrawingOrbAmbit implements CastingEnvironmentComponent.IsVecInRange
{
    private final CastingEnvironment env;
    public static class DrawingOrbKey implements Key<IsVecInRange> {}
    private static final DrawingOrbKey KEY = new DrawingOrbKey();

    public DrawingOrbAmbit(CastingEnvironment env) { this.env = env; }

    // upstream returned a new key each time, so the extension could be added more than once
    @Override
    public Key<IsVecInRange> getKey()  { return KEY; }

    @Override
    public boolean onIsVecInRange(Vec3 vec, boolean current)
    {
        LivingEntity caster = env.getCastingEntity();
        if (caster == null) return current;
        ItemStack orb = null;
        if (caster.getOffhandItem().getItem().getClass() == ItemDrawingOrb.class)
            orb = caster.getOffhandItem();
        if (caster.getMainHandItem().getItem().getClass() == ItemDrawingOrb.class)
            orb = caster.getMainHandItem();
        if (orb == null) return current;
        ADIotaHolder holder = IXplatAbstractions.INSTANCE.findDataHolder(orb);
        if (holder == null) return current;
        Iota datum = holder.readIota();
        if (!(datum instanceof EntityIota entityIota)) return current;
        Entity target = entityIota.getEntity(env.getWorld());
        if (target == null) return current;
        return current || vec.equals(target.position());
    }
}
