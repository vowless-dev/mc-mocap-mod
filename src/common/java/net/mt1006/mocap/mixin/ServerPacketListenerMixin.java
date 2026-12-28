package net.mt1006.mocap.mixin;

import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.mt1006.mocap.mocap.recording.BlockUseTracker;
import net.mt1006.mocap.mocap.recording.RecordingContext;
import net.mt1006.mocap.mocap.recording.RecordingManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerGamePacketListenerImpl.class)
public abstract class ServerPacketListenerMixin
{
	@Shadow public ServerPlayer player;

	// "RETURN" is only reached on the server thread
	@Inject(method = "handlePlayerAction", at = @At("RETURN"))
	private void atHandlePlayerAction(ServerboundPlayerActionPacket packet, CallbackInfo ci)
	{
		if (!RecordingManager.isActive()) { return; }
		boolean startedMining = packet.getAction() == ServerboundPlayerActionPacket.Action.START_DESTROY_BLOCK
				//? if >=1.20.6 {
				&& !player.hasInfiniteMaterials();
				//?} elif <1.20.6 {
				/*&& !player.getAbilities().instabuild;
				*///?}
		RecordingManager.byRecordedPlayer(player).forEach((ctx) -> ctx.onHandUsed(startedMining));
	}

	// normally it's already ended, but not if it was cancelled by another mod
	@Inject(method = "handleUseItemOn", at = @At("RETURN"))
	private void atHandleUseItemOn(ServerboundUseItemOnPacket packet, CallbackInfo ci)
	{
		BlockUseTracker.onUseEnd();
	}

	@Inject(method = "handleUseItem", at = @At("RETURN"))
	private void atHandleUseItem(ServerboundUseItemPacket packet, CallbackInfo ci)
	{
		BlockUseTracker.onUseEnd();
	}

	@Inject(method = "handleInteract", at = @At("RETURN"))
	private void atHandleInteract(ServerboundInteractPacket packet, CallbackInfo ci)
	{
		if (RecordingManager.isActive()) { RecordingManager.byRecordedPlayer(player).forEach(RecordingContext::onEntityUsed); }
	}
}
