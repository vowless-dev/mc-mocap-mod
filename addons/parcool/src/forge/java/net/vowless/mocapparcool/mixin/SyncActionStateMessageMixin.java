//? if >=1.20.2 {
/*package net.vowless.mocapparcool.mixin;

import com.alrex.parcool.common.network.SyncActionStateMessage;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.network.CustomPayloadEvent;
import net.vowless.mocapparcool.ReceivedData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = SyncActionStateMessage.class, remap = false)
public abstract class SyncActionStateMessageMixin
{
	@Shadow private byte[] buffer;

	/^* The first one only exists on dedicated servers, in singleplayer the second one is used for both sides. ^/
	@Inject(method = {"handleServer", "handleClient"}, at = @At("HEAD"))
	private void atHandle(CustomPayloadEvent.Context context, CallbackInfo ci)
	{
		ServerPlayer player = context.getSender();
		if (player != null) { context.enqueueWork(() -> ReceivedData.add(player, buffer)); }
	}
}

*///?}