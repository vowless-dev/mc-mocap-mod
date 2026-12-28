//? if =1.20.2 {
/*package net.vowless.mocapbettercombat.test.mixin;

import net.bettercombat.network.Packets;
import net.bettercombat.network.ServerNetwork;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.vowless.mocapbettercombat.test.BetterCombatTest;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/^* In this version Better Combat doesn't send animations back to the attacking player, so they're taken from what the server receives. ^/
@Mixin(value = ServerNetwork.class, remap = false)
public class ServerReceiverMixin
{
	@Inject(method = "lambda$initializeHandlers$3", at = @At("HEAD"))
	private static void atReceive(MinecraftServer server, ServerPlayer player, ServerGamePacketListenerImpl listener,
								  FriendlyByteBuf buffer, @Coerce Object sender, CallbackInfo ci)
	{
		Packets.AttackAnimation packet = Packets.AttackAnimation.read(new FriendlyByteBuf(buffer.copy()));
		BetterCombatTest.received.add(new BetterCombatTest.Played(player.getId(), packet.animationName(), packet.animatedHand().name(), packet.length()));
	}
}

*///?}