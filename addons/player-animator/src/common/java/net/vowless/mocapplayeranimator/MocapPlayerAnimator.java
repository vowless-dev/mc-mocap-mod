package net.vowless.mocapplayeranimator;

//? if >=1.21.1 {
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
//?} elif <1.21.1 {
/*import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.game.ClientboundCustomPayloadPacket;
import net.minecraft.resources.ResourceLocation;
*///?}
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.mt1006.mocap.api.v1.MocapAPI;
import net.mt1006.mocap.api.v1.extension.MocapExtension;
import net.vowless.mocapplayeranimator.network.ActorAnimationsPayload;
import net.vowless.mocapplayeranimator.network.AnimationsPayload;
//? if <1.21.1 {
/*import net.vowless.mocapplayeranimator.network.Payload;
*///?}
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.WeakHashMap;
//? if >=1.21.1 {
import java.util.function.BiConsumer;
//?} elif <1.21.1 {
/*import java.util.function.BiPredicate;
*///?}

/**
 * Server side. The client of every player with playerAnimator sends which animations of its registry the player plays,
 * that is recorded and sent to everyone who sees the actor. The server itself doesn't need playerAnimator.
 */
public class MocapPlayerAnimator
{
	public static final String MOD_ID = "mocap_player_animator";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
	public static final int MAX_LENGTH = 4096;

	private static final Map<ServerPlayer, String> PLAYER_ANIMATIONS = new WeakHashMap<>();
	private static final Map<ServerPlayer, String> ACTORS = new WeakHashMap<>();
	//? if >=1.21.1 {
	private static BiConsumer<ServerPlayer, CustomPacketPayload> sender = (player, payload) -> {};
	//?} elif <1.21.1 {
	/*private static BiPredicate<ServerPlayer, ResourceLocation> canSend = (player, id) -> false;
	*///?}
	private static @Nullable MocapExtension extension = null;

	//? if >=1.21.1 {
	public static void init(BiConsumer<ServerPlayer, CustomPacketPayload> payloadSender)
	//?} elif <1.21.1 {
	/*/^* @param canSendPredicate checks if the client of a player knows the packet ^/
	public static void init(BiPredicate<ServerPlayer, ResourceLocation> canSendPredicate)
	*///?}
	{
		//? if >=1.21.1 {
		sender = payloadSender;
		//?} elif <1.21.1 {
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
			extension.registerStateAction(0, (reader, data) -> new AnimationState(reader), AnimationState::fromEntity);
		});
	}

	public static void onAnimations(ServerPlayer player, AnimationsPayload payload)
	{
		if (payload.animations().length() > MAX_LENGTH) { return; }
		if (payload.animations().isEmpty()) { PLAYER_ANIMATIONS.remove(player); }
		else { PLAYER_ANIMATIONS.put(player, payload.animations()); }
	}

	/** @return what the client of the player sent last, empty if it has no playerAnimator or plays nothing */
	static String animationsOf(ServerPlayer player)
	{
		return PLAYER_ANIMATIONS.getOrDefault(player, "");
	}

	public static void onStartTracking(ServerPlayer viewer, Entity entity)
	{
		if (!(entity instanceof ServerPlayer actor)) { return; }
		String animations = ACTORS.get(actor);
		//? if >=1.21.1 {
		if (animations != null) { sender.accept(viewer, new ActorAnimationsPayload(actor.getUUID(), animations)); }
		//?} elif <1.21.1 {
		/*if (animations != null) { send(viewer, new ActorAnimationsPayload(actor.getUUID(), animations)); }
		*///?}
	}

	public static void onClientReady(ServerPlayer viewer)
	{
		//? if >=1.21.1 {
		((ServerLevel)viewer.level()).players().forEach((player) -> onStartTracking(viewer, player));
		//?} elif <1.21.1 {
		/*viewer.serverLevel().players().forEach((player) -> onStartTracking(viewer, player));
		*///?}
	}

	static void setAnimations(ServerPlayer actor, String animations)
	{
		String previous = ACTORS.get(actor);
		if (animations.equals(previous == null ? "" : previous)) { return; }

		if (animations.isEmpty()) { ACTORS.remove(actor); }
		else { ACTORS.put(actor, animations); }
		//? if >=1.21.1 {
		((ServerLevel)actor.level()).players().forEach((viewer) -> sender.accept(viewer, new ActorAnimationsPayload(actor.getUUID(), animations)));
		//?} elif <1.21.1 {
		/*actor.serverLevel().players().forEach((viewer) -> send(viewer, new ActorAnimationsPayload(actor.getUUID(), animations)));
	}

	private static void send(ServerPlayer viewer, Payload payload)
	{
		if (!canSend.test(viewer, payload.id())) { return; }
		FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
		payload.write(buf);
		viewer.connection.send(new ClientboundCustomPayloadPacket(payload.id(), buf));
		*///?}
	}
}
