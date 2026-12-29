//? if >=1.21.11 {
package net.vowless.mocapcreate;

import com.zurrtum.create.content.contraptions.AbstractContraptionEntity;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.world.phys.Vec3;

public class MocapCreateFabricClient implements ClientModInitializer
{
	@Override public void onInitializeClient()
	{
		if (!net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("create")) { return; }
		ClientTickEvents.END_CLIENT_TICK.register((minecraft) ->
		{
			var player = minecraft.player;
			if (player == null || player.isPassenger() || !ClientPlayNetworking.canSend(StandingPayload.TYPE)) { return; }
			AbstractContraptionEntity contraption = ContraptionPosition.getContraptionBelow(player);
			if (contraption == null) { return; }
			Vec3 local = contraption.toLocalVector(player.position(), 1.0f);
			ClientPlayNetworking.send(new StandingPayload(contraption.getId(), local.x, local.y, local.z));
		});
	}
}
//?}
