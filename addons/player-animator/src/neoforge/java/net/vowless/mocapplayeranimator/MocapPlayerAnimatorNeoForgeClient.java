package net.vowless.mocapplayeranimator;

import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;
//? if >=1.21.8 {
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
//?} elif <1.21.8 {
/*import net.neoforged.neoforge.network.PacketDistributor;
*///?}
import net.vowless.mocapplayeranimator.client.ActorAnimations;
import net.vowless.mocapplayeranimator.client.LocalAnimations;
import net.vowless.mocapplayeranimator.network.AnimationsPayload;

/** Separate class, because servers can't load classes of the client. */
class MocapPlayerAnimatorNeoForgeClient
{
	static void init(boolean hasPlayerAnimator)
	{
		NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut event) -> ActorAnimations.clear());
		if (!hasPlayerAnimator) { return; }

		NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post event) -> LocalAnimations.tick(Minecraft.getInstance()));
		LocalAnimations.init((payload) ->
		{
			//? if >=1.21.8 {
			if (Minecraft.getInstance().getConnection().hasChannel(AnimationsPayload.TYPE)) { ClientPacketDistributor.sendToServer(payload); }
			//?} elif <1.21.8 {
			/*if (Minecraft.getInstance().getConnection().hasChannel(AnimationsPayload.TYPE)) { PacketDistributor.sendToServer(payload); }
			*///?}
		});
	}
}
