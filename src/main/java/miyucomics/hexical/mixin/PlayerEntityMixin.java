package miyucomics.hexical.mixin;

import miyucomics.hexical.feature.player_state.HexicalPlayerState;
import miyucomics.hexical.feature.player_state.PlayerEntityMinterface;
import net.minecraft.world.entity.player.Player;
import net.minecraft.nbt.CompoundTag;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
@SuppressWarnings("AddedMixinMembersNamePattern")
public class PlayerEntityMixin implements PlayerEntityMinterface {
	@Unique
	private final HexicalPlayerState hexicalPlayerState = new HexicalPlayerState();

	@Inject(method = "tick", at = @At("TAIL"))
	void tick(CallbackInfo ci) {
		hexicalPlayerState.tick((Player) (Object) this);
	}

	@Inject(method = "readAdditionalSaveData", at = @At("HEAD"))
	void reaadPlayerData(CompoundTag nbt, CallbackInfo ci) {
		hexicalPlayerState.readNbt(nbt);
	}

	@Inject(method = "addAdditionalSaveData", at = @At("HEAD"))
	void writePlayerData(CompoundTag nbt, CallbackInfo ci) {
		hexicalPlayerState.writeNbt(nbt);
	}

	@Override
	public @NotNull HexicalPlayerState getHexicalPlayerState() {
		return hexicalPlayerState;
	}
}