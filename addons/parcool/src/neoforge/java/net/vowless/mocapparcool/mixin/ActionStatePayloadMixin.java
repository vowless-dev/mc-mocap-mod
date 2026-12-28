//? if >=1.21.3 {
package net.vowless.mocapparcool.mixin;

import com.alrex.parcool.common.network.payload.ActionStatePayload;
import net.minecraft.world.entity.player.Player;
import net.vowless.mocapparcool.ReceivedData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(value = ActionStatePayload.class, remap = false)
public abstract class ActionStatePayloadMixin
{
	@Shadow public abstract List<ActionStatePayload.Entry> states();

	@Inject(method = "processPlayer", at = @At("HEAD"))
	private void atProcessPlayer(Player player, CallbackInfo ci)
	{
		if (!player.level().isClientSide()) { ReceivedData.add(player, states()); }
	}
}

//?}