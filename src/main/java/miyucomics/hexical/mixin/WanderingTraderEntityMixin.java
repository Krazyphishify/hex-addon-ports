package miyucomics.hexical.mixin;

import miyucomics.hexical.neoforge.StackNbt;
import net.minecraft.world.item.trading.ItemCost;

import at.petrak.hexcasting.api.misc.MediaConstants;
import miyucomics.hexical.HexicalMain;
import miyucomics.hexical.init.HexicalItems;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.npc.WanderingTrader;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WanderingTrader.class)
public abstract class WanderingTraderEntityMixin extends AbstractVillager {
	@SuppressWarnings("unused")
	public WanderingTraderEntityMixin(EntityType<? extends AbstractVillager> entityType, Level world) {
		super(entityType, world);
	}

	@Inject(method = "updateTrades", at = @At("RETURN"))
	public void addNewTrades(CallbackInfo info) {
		MerchantOffers tradeOfferList = getOffers();
		if (tradeOfferList == null)
			return;

		if (random.nextFloat() < 0.5) {
			ItemStack trade = HexicalItems.randomPlush();
			tradeOfferList.add(new MerchantOffer(new ItemCost(Items.EMERALD, 3), trade, 1, 1, 1f));
		}

		if (random.nextFloat() < 0.4) {
			ItemStack trade = new ItemStack(HexicalItems.HAND_LAMP_ITEM);
			long media = (long) (HexicalMain.RANDOM.nextFloat() * MediaConstants.DUST_UNIT * 160);
			StackNbt.edit(trade, tag -> {
				tag.putLong("media", media);
				tag.putLong("max_media", MediaConstants.DUST_UNIT * 320);
			});
			tradeOfferList.add(new MerchantOffer(new ItemCost(Items.EMERALD, 32), trade, 1, 1, 1f));
		}

		if (random.nextFloat() < 0.1) {
			ItemStack trade = new ItemStack(HexicalItems.ARCH_LAMP_ITEM);
			long media = (long) (HexicalMain.RANDOM.nextFloat() * MediaConstants.DUST_UNIT * 160);
			StackNbt.edit(trade, tag -> {
				tag.putLong("media", media);
				tag.putLong("max_media", MediaConstants.DUST_UNIT * 320);
			});
			tradeOfferList.add(new MerchantOffer(new ItemCost(Items.EMERALD, 64), trade, 1, 1, 1f));
		}
	}
}