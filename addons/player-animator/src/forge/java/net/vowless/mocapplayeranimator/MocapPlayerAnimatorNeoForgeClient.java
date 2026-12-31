//? if <1.21.1 {
/*package net.vowless.mocapplayeranimator;

import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.vowless.mocapplayeranimator.client.ActorAnimations;
import net.vowless.mocapplayeranimator.client.LocalAnimations;
import net.vowless.mocapplayeranimator.network.AnimationsPayload;

/^* Separate class, because servers can't load classes of the client. ^/
class MocapPlayerAnimatorNeoForgeClient
{
	static void init(boolean hasPlayerAnimator)
	{
		MinecraftForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut event) -> ActorAnimations.clear());
		if (!hasPlayerAnimator) { return; }

		MinecraftForge.EVENT_BUS.addListener((TickEvent.ClientTickEvent event) ->
		{
			if (event.phase == TickEvent.Phase.END) { LocalAnimations.tick(Minecraft.getInstance()); }
		});
		LocalAnimations.init(() -> MocapPlayerAnimatorNeoForge.isPresent(AnimationsPayload.ID, Minecraft.getInstance().getConnection().getConnection()));
	}
}

*///?}