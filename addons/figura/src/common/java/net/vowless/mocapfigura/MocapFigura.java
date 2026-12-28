package net.vowless.mocapfigura;

//? if >=1.20.2 {
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
//?} elif <1.20.2 {
/*import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.game.ClientboundCustomPayloadPacket;
import net.minecraft.resources.ResourceLocation;
*///?}
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.mt1006.mocap.api.v1.MocapAPI;
import net.mt1006.mocap.api.v1.extension.MocapExtension;
import net.mt1006.mocap.api.v1.extension.MocapSetting;
import net.vowless.mocapfigura.network.ActorAvatarPayload;
import net.vowless.mocapfigura.network.ActorPingPayload;
//? if <1.20.2 {
/*import net.vowless.mocapfigura.network.Payload;
*///?}
import net.vowless.mocapfigura.network.PingPayload;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.WeakHashMap;
//? if >=1.20.2 {
import java.util.function.BiConsumer;
//?} elif <1.20.2 {
/*import java.util.function.BiPredicate;
*///?}

/** Server side: remembers whose avatar the actors wear and tells it to clients. Figura itself only exists on clients. */
public class MocapFigura
{
	public static final String MOD_ID = "mocap_figura";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
	private static final Map<ServerPlayer, ActorAvatar> ACTORS = new WeakHashMap<>();
	//? if >=1.20.2 {
	private static BiConsumer<ServerPlayer, CustomPacketPayload> sender = (player, payload) -> {};
	//?} elif <1.20.2 {
	/*private static BiPredicate<ServerPlayer, ResourceLocation> canSend = (player, id) -> false;
	*///?}
	private static @Nullable MocapExtension extension = null;
	public static @Nullable MocapSetting<Boolean> showAvatars = null;

	//? if >=1.20.2 {
	/** @param payloadSender sends a packet if the client of the player knows it */
	public static void init(BiConsumer<ServerPlayer, CustomPacketPayload> payloadSender)
	//?} elif <1.20.2 {
	/*/^* @param canSendPredicate checks if the client of a player knows the packet ^/
	public static void init(BiPredicate<ServerPlayer, ResourceLocation> canSendPredicate)
	*///?}
	{
		//? if >=1.20.2 {
		sender = payloadSender;
		//?} elif <1.20.2 {
		/*canSend = canSendPredicate;
		*///?}
		MocapAPI.executeAfterInit(() ->
		{
			extension = MocapAPI.registerExtension(MOD_ID, (short)1);
			if (extension == null)
			{
				LOGGER.error("Failed to register mocap extension!");
				return;
			}
			extension.registerStateAction(0, (reader, data) -> new AvatarOwner(reader), AvatarOwner::fromEntity);
			extension.registerAction(1, (reader, data) -> new PingAction(reader));
			showAvatars = extension.createSettings("figura", "Figura")
					.addBoolean("show_avatars", true, "Actors wear the Figura avatar of the recorded player");
		});
	}

	/** Every ping of a player with this addon arrives here, not only while recording. */
	public static void onPing(ServerPlayer player, PingPayload payload)
	{
		if (extension == null || !extension.isRecordingActive()) { return; }
		//? if >=1.20.6 {
		extension.findRecordingByRecordedPlayer(player).forEach((recording) -> recording.addAction(new PingAction(payload.id(), payload.data())));
		//?} elif <1.20.6 {
		/*extension.findRecordingByRecordedPlayer(player).forEach((recording) -> recording.addAction(new PingAction(payload.pingId(), payload.data())));
		*///?}
	}

	public static void onStartTracking(ServerPlayer viewer, Entity entity)
	{
		if (!(entity instanceof ServerPlayer actor)) { return; }
		ActorAvatar avatar = ACTORS.get(actor);
		//? if >=1.20.2 {
		if (avatar != null) { sender.accept(viewer, new ActorAvatarPayload(actor.getUUID(), Optional.of(avatar.player), false)); }
		//?} elif <1.20.2 {
		/*if (avatar != null) { send(viewer, new ActorAvatarPayload(actor.getUUID(), Optional.of(avatar.player), false)); }
		*///?}
	}

	/** For clients that register their channels after they already see actors. */
	public static void onClientReady(ServerPlayer viewer)
	{
		viewer.serverLevel().players().forEach((player) -> onStartTracking(viewer, player));
	}

	static void setAvatar(ServerPlayer actor, @Nullable UUID player)
	{
		ActorAvatar previous = ACTORS.get(actor);
		boolean samePlayer = (previous != null) ? previous.player.equals(player) : (player == null);
		if (samePlayer && (previous == null || !previous.pinged)) { return; }

		// after pings the avatar isn't in its initial state anymore, a looped recording has to start with a new one
		if (player != null) { ACTORS.put(actor, new ActorAvatar(player)); }
		else { ACTORS.remove(actor); }
		broadcast(actor, new ActorAvatarPayload(actor.getUUID(), Optional.ofNullable(player), true));
	}

	static boolean ping(ServerPlayer actor, int id, byte[] data)
	{
		ActorAvatar avatar = ACTORS.get(actor);
		if (avatar == null) { return false; }
		avatar.pinged = true;
		broadcast(actor, new ActorPingPayload(actor.getUUID(), id, data));
		return true;
	}

	/** Also sent to players far away, so the avatar is in the right state when they come closer. */
	//? if >=1.20.2 {
	private static void broadcast(ServerPlayer actor, CustomPacketPayload payload)
	//?} elif <1.20.2 {
	/*private static void broadcast(ServerPlayer actor, Payload payload)
	*///?}
	{
		//? if >=1.20.2 {
		actor.serverLevel().players().forEach((viewer) -> sender.accept(viewer, payload));
		//?} elif <1.20.2 {
		/*actor.serverLevel().players().forEach((viewer) -> send(viewer, payload));
	}

	private static void send(ServerPlayer viewer, Payload payload)
	{
		if (!canSend.test(viewer, payload.id())) { return; }
		FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
		payload.write(buf);
		viewer.connection.send(new ClientboundCustomPayloadPacket(payload.id(), buf));
		*///?}
	}

	private static class ActorAvatar
	{
		private final UUID player;
		private boolean pinged = false;

		private ActorAvatar(UUID player)
		{
			this.player = player;
		}
	}
}
