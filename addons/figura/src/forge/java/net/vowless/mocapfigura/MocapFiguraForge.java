//? if >=1.20.2 {
package net.vowless.mocapfigura;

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
import net.vowless.mocapfigura.network.ActorAvatarPayload;
import net.vowless.mocapfigura.network.ActorPingPayload;
import net.vowless.mocapfigura.network.PingPayload;

@Mod(MocapFigura.MOD_ID)
public class MocapFiguraForge
{
	//? if >=1.21.1 {
	static final SimpleChannel CHANNEL = ChannelBuilder.named(ResourceLocation.fromNamespaceAndPath(MocapFigura.MOD_ID, "forge"))
	//?} elif >=1.20.2 && <1.21.1 {
	/*static final SimpleChannel CHANNEL = ChannelBuilder.named(new ResourceLocation(MocapFigura.MOD_ID, "forge"))
	*///?}
			.networkProtocolVersion(1).optional().simpleChannel(); // allows joining without this mod

	public MocapFiguraForge()
	{
		boolean hasFigura = FMLEnvironment.dist.isClient() && ModList.get().isLoaded("figura");
		CHANNEL.messageBuilder(PingPayload.class, 0)
				//? if >=1.20.6 {
				.encoder((payload, buf) -> PingPayload.CODEC.encode(buf, payload)).decoder(PingPayload.CODEC::decode)
				//?} elif >=1.20.2 && <1.20.6 {
				/*.encoder(PingPayload::write).decoder(PingPayload::new)
				*///?}
				.consumerMainThread((payload, ctx) ->
				{
					if (ctx.getSender() != null) { MocapFigura.onPing(ctx.getSender(), payload); }
				}).add();
		CHANNEL.messageBuilder(ActorAvatarPayload.class, 1)
				//? if >=1.20.6 {
				.encoder((payload, buf) -> ActorAvatarPayload.CODEC.encode(buf, payload)).decoder(ActorAvatarPayload.CODEC::decode)
				//?} elif >=1.20.2 && <1.20.6 {
				/*.encoder(ActorAvatarPayload::write).decoder(ActorAvatarPayload::new)
				*///?}
				.consumerMainThread((payload, ctx) ->
				{
					if (hasFigura) { MocapFiguraForgeClient.onAvatar(payload); }
				}).add();
		CHANNEL.messageBuilder(ActorPingPayload.class, 2)
				//? if >=1.20.6 {
				.encoder((payload, buf) -> ActorPingPayload.CODEC.encode(buf, payload)).decoder(ActorPingPayload.CODEC::decode)
				//?} elif >=1.20.2 && <1.20.6 {
				/*.encoder(ActorPingPayload::write).decoder(ActorPingPayload::new)
				*///?}
				.consumerMainThread((payload, ctx) ->
				{
					if (hasFigura) { MocapFiguraForgeClient.onPing(payload); }
				}).add();

		MinecraftForge.EVENT_BUS.addListener((PlayerEvent.StartTracking event) ->
		{
			if (event.getEntity() instanceof ServerPlayer player) { MocapFigura.onStartTracking(player, event.getTarget()); }
		});
		if (hasFigura) { MocapFiguraForgeClient.init(); }
		MocapFigura.init((player, payload) ->
		{
			if (CHANNEL.isRemotePresent(player.connection.getConnection())) { CHANNEL.send(payload, PacketDistributor.PLAYER.with(player)); }
		});
	}
}

//?}