package net.vowless.mocapbettercombat.test.mixin;

import net.bettercombat.client.ClientNetwork;
import net.bettercombat.network.Packets;
import net.vowless.mocapbettercombat.test.BetterCombatTest;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ClientNetwork.class, remap = false)
public class ClientNetworkMixin
{
	//? if >=1.20.4 {
	@Inject(method = "handleAttackAnimation", at = @At("HEAD"))
	private static void atHandleAttackAnimation(Packets.AttackAnimation packet, CallbackInfo ci)
	//?} elif <1.20.4 {
	/*@Inject(method = "lambda$initializeHandlers$0", at = @At("HEAD"))
	private static void atHandleAttackAnimation(net.minecraft.client.Minecraft minecraft, Packets.AttackAnimation packet, CallbackInfo ci)
	*///?}
	{
		BetterCombatTest.played.add(new BetterCombatTest.Played(packet.playerId(), packet.animationName(), packet.animatedHand().name(), packet.length()));
	}
}
