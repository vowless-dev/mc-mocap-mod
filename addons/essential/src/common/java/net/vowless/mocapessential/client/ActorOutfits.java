package net.vowless.mocapessential.client;

import net.vowless.mocapessential.network.ActorOutfitPayload;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** What the server said about actors. Doesn't need Essential, so the addon also works for players without it. */
public class ActorOutfits
{
	static final Map<UUID, String> OUTFITS = new ConcurrentHashMap<>();
	/** Sends what the player wears like the client part does, for tests without Essential; null if the vanilla packet works */
	public static @org.jetbrains.annotations.Nullable java.util.function.Consumer<Object> testSender = null;

	public static void onActorOutfit(ActorOutfitPayload payload)
	{
		OUTFITS.put(payload.actor(), payload.outfit());
	}

	/** @return null if the server sent nothing about this player */
	public static String get(UUID actor)
	{
		return OUTFITS.get(actor);
	}

	public static void clear()
	{
		OUTFITS.clear();
	}
}
