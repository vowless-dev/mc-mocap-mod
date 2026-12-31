package net.vowless.mocapplayeranimator.client;

import net.vowless.mocapplayeranimator.network.ActorAnimationsPayload;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** What the server said about actors. Doesn't need playerAnimator, LocalAnimations plays it when playerAnimator is there. */
public class ActorAnimations
{
	static final Map<UUID, String> ANIMATIONS = new ConcurrentHashMap<>();
	static final Map<UUID, Long> RECEIVED = new ConcurrentHashMap<>();

	public static void onActorAnimations(ActorAnimationsPayload payload)
	{
		if (payload.animations().isEmpty()) { ANIMATIONS.remove(payload.actor()); }
		else { ANIMATIONS.put(payload.actor(), payload.animations()); }
		RECEIVED.put(payload.actor(), System.nanoTime());
	}

	public static void clear()
	{
		ANIMATIONS.clear();
		RECEIVED.clear();
	}
}
