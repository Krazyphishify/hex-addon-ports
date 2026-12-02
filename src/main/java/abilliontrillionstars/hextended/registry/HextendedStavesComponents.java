package abilliontrillionstars.hextended.registry;

import com.mojang.serialization.Codec;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceLocation;

import java.util.function.BiConsumer;

import static abilliontrillionstars.hextended.HextendedStaves.resloc;

/** Item data that upstream kept in NBT tags (1.21 uses data components). */
public class HextendedStavesComponents {
    /** Bound spellbook: number of pages it was crafted with (upstream tag "max_pages"). */
    public static final DataComponentType<Integer> MAX_PAGES = DataComponentType.<Integer>builder()
            .persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT).build();
    /** Bound spellbook: what using it does (upstream tag "book_use_action"; "hexbook" opens the Hex book). */
    public static final DataComponentType<String> BOOK_USE_ACTION = DataComponentType.<String>builder()
            .persistent(Codec.STRING).networkSynchronized(ByteBufCodecs.STRING_UTF8).build();

    public static void register(BiConsumer<ResourceLocation, DataComponentType<?>> r) {
        r.accept(resloc("max_pages"), MAX_PAGES);
        r.accept(resloc("book_use_action"), BOOK_USE_ACTION);
    }
}
