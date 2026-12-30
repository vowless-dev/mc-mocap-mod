//? if >=1.21.1 {
/*package net.vowless.mocapessential;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.SimpleChannel;
import net.vowless.mocapessential.client.ActorOutfits;
import net.vowless.mocapessential.network.ActorOutfitPayload;
import net.vowless.mocapessential.network.OutfitPayload;

@Mod(MocapEssential.MOD_ID)
public class MocapEssentialForge
{
	static final SimpleChannel CHANNEL = ChannelBuilder.named(ResourceLocation.fromNamespaceAndPath(MocapEssential.MOD_ID, "forge"))
			.networkProtocolVersion(1).optional().simpleChannel(); // allows joining without this mod

	public MocapEssentialForge()
	{
		CHANNEL.messageBuilder(OutfitPayload.class, 0)
				.encoder((payload, buf) -> OutfitPayload.CODEC.encode(buf, payload)).decoder(OutfitPayload.CODEC::decode)
				.consumerMainThread((payload, ctx) ->
				{
					if (ctx.getSender() != null) { MocapEssential.onOutfit(ctx.getSender(), payload); }
				}).add();
		CHANNEL.messageBuilder(ActorOutfitPayload.class, 1)
				.encoder((payload, buf) -> ActorOutfitPayload.CODEC.encode(buf, payload)).decoder(ActorOutfitPayload.CODEC::decode)
				.consumerMainThread((payload, ctx) -> ActorOutfits.onActorOutfit(payload)).add();

		MinecraftForge.EVENT_BUS.addListener((PlayerEvent.StartTracking event) ->
		{
			if (event.getEntity() instanceof ServerPlayer player) { MocapEssential.onStartTracking(player, event.getTarget()); }
		});
		MinecraftForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedInEvent event) ->
		{
			if (event.getEntity() instanceof ServerPlayer player) { MocapEssential.onClientReady(player); }
		});
		if (FMLEnvironment.dist.isClient()) { MocapEssentialForgeClient.init(ModList.get().isLoaded("essential")); }

		MocapEssential.init((player, payload) ->
		{
			if (CHANNEL.isRemotePresent(player.connection.getConnection())) { CHANNEL.send(payload, PacketDistributor.PLAYER.with(player)); }
		});
	}
}

*///?}