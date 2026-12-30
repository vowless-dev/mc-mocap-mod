package net.vowless.mocapessential;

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
import net.mt1006.mocap.api.v1.extension.MocapSetting;
import net.vowless.mocapessential.network.ActorOutfitPayload;
import net.vowless.mocapessential.network.OutfitPayload;
//? if <1.21.1 {
/*import net.vowless.mocapessential.network.Payload;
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
 * Server side. The client of every player with Essential sends what the player wears (cosmetics and the emote that is playing),
 * that is recorded and sent to everyone who sees the actor.
 */
public class MocapEssential
{
	public static final String MOD_ID = "mocap_essential";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
	public static final int MAX_OUTFIT_LENGTH = 65536;

	private static final Map<ServerPlayer, String> PLAYER_OUTFITS = new WeakHashMap<>();
	private static final Map<ServerPlayer, String> ACTORS = new WeakHashMap<>();
	//? if >=1.21.1 {
	private static BiConsumer<ServerPlayer, CustomPacketPayload> sender = (player, payload) -> {};
	//?} elif <1.21.1 {
	/*private static BiPredicate<ServerPlayer, ResourceLocation> canSend = (player, id) -> false;
	*///?}
	private static @Nullable MocapExtension extension = null;
	public static @Nullable MocapSetting<Boolean> showCosmetics = null;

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
			extension.registerStateAction(0, (reader, data) -> new Outfit(reader), Outfit::fromEntity);
			showCosmetics = extension.createSettings("essential", "Essential")
					.addBoolean("show_cosmetics", true, "Actors wear the recorded Essential cosmetics and play the recorded emotes");
		});
	}

	public static void onOutfit(ServerPlayer player, OutfitPayload payload)
	{
		if (payload.outfit().length() > MAX_OUTFIT_LENGTH) { return; }
		if (payload.outfit().isEmpty()) { PLAYER_OUTFITS.remove(player); }
		else { PLAYER_OUTFITS.put(player, payload.outfit()); }
	}

	/** @return what the client of the player sent last, empty if it has no Essential or nothing on */
	static String outfitOf(ServerPlayer player)
	{
		return PLAYER_OUTFITS.getOrDefault(player, "");
	}

	public static void onStartTracking(ServerPlayer viewer, Entity entity)
	{
		if (!(entity instanceof ServerPlayer actor)) { return; }
		String outfit = ACTORS.get(actor);
		//? if >=1.21.1 {
		if (outfit != null) { sender.accept(viewer, new ActorOutfitPayload(actor.getUUID(), outfit)); }
		//?} elif <1.21.1 {
		/*if (outfit != null) { send(viewer, new ActorOutfitPayload(actor.getUUID(), outfit)); }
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

	static void setOutfit(ServerPlayer actor, String outfit)
	{
		String previous = ACTORS.get(actor);
		if (outfit.equals(previous == null ? "" : previous)) { return; }

		if (outfit.isEmpty()) { ACTORS.remove(actor); }
		else { ACTORS.put(actor, outfit); }
		//? if >=1.21.1 {
		((ServerLevel)actor.level()).players().forEach((viewer) -> sender.accept(viewer, new ActorOutfitPayload(actor.getUUID(), outfit)));
		//?} elif <1.21.1 {
		/*actor.serverLevel().players().forEach((viewer) -> send(viewer, new ActorOutfitPayload(actor.getUUID(), outfit)));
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
