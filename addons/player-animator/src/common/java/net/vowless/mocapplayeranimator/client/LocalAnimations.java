package net.vowless.mocapplayeranimator.client;

import dev.kosmx.playerAnim.api.layered.AnimationStack;
import dev.kosmx.playerAnim.api.layered.IAnimation;
import dev.kosmx.playerAnim.api.layered.KeyframeAnimationPlayer;
import dev.kosmx.playerAnim.api.layered.ModifierLayer;
import dev.kosmx.playerAnim.core.data.KeyframeAnimation;
import dev.kosmx.playerAnim.core.util.Pair;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationAccess;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.vowless.mocapplayeranimator.MocapPlayerAnimator;
import net.vowless.mocapplayeranimator.network.AnimationsPayload;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
//? if >=1.21.1 {
import java.util.function.Consumer;
//?} elif <1.21.1 {
/*import java.util.function.BooleanSupplier;
*///?}

/**
 * Client side, only loaded with playerAnimator. Sends which animations of playerAnimator's registry the player plays
 * ("priority,id,tick;..."), and plays the recorded ones on actors, each on a layer of this addon with the same priority.
 * Animations that mods build in code instead of loading them into the registry can't be named, so they aren't recorded.
 */
public class LocalAnimations
{
	//? if >=1.21.1 {
	private static Consumer<AnimationsPayload> sender = (payload) -> {};
	//?} elif <1.21.1 {
	/*private static BooleanSupplier canSend = () -> false;
	*///?}
	private static @Nullable Field layersField = null;
	private static String lastSentKey = "";
	private static final Map<Player, Map<Integer, ModifierLayer<IAnimation>>> actorLayers = new WeakHashMap<>();
	private static final Map<Player, String> applied = new WeakHashMap<>();

	//? if >=1.21.1 {
	public static void init(Consumer<AnimationsPayload> payloadSender)
	//?} elif <1.21.1 {
	/*/^* @param canSendSupplier checks if the server knows the packet with the animations ^/
	public static void init(BooleanSupplier canSendSupplier)
	*///?}
	{
		//? if >=1.21.1 {
		sender = payloadSender;
		//?} elif <1.21.1 {
		/*canSend = canSendSupplier;
		*///?}
	}

	public static void tick(Minecraft minecraft)
	{
		if (minecraft.player == null || minecraft.level == null)
		{
			lastSentKey = "";
			return;
		}

		try
		{
			List<Playing> playing = playingOf(minecraft.player);
			long now = minecraft.level.getGameTime();
			StringBuilder key = new StringBuilder(), animations = new StringBuilder();
			for (Playing p : playing)
			{
				// the key changes when an animation starts, stops or starts again, not on every tick of it
				key.append(p.priority).append(',').append(p.id).append(',').append((now - p.tick) / 3).append(';');
				animations.append(p.priority).append(',').append(p.id).append(',').append(p.tick).append(';');
			}
			if (!key.toString().equals(lastSentKey)) { send(minecraft, animations.toString(), key.toString()); }

			for (Player player : minecraft.level.players())
			{
				String state = ActorAnimations.ANIMATIONS.get(player.getUUID());
				if (state != null || applied.containsKey(player)) { apply((AbstractClientPlayer)player, state != null ? state : "", player.getUUID()); }
			}
		}
		catch (Exception e) { MocapPlayerAnimator.LOGGER.error("Failed to update player animations", e); }
	}

	private static void send(Minecraft minecraft, String animations, String key)
	{
		if (animations.length() > MocapPlayerAnimator.MAX_LENGTH) { return; }
		//? if >=1.21.1 {
		sender.accept(new AnimationsPayload(animations));
		//?} elif <1.21.1 {
		/*if (minecraft.getConnection() == null || !canSend.getAsBoolean()) { return; }
		net.minecraft.network.FriendlyByteBuf buf = new net.minecraft.network.FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());
		new AnimationsPayload(animations).write(buf);
		minecraft.getConnection().send(new net.minecraft.network.protocol.game.ServerboundCustomPayloadPacket(AnimationsPayload.ID, buf));
		*///?}
		lastSentKey = key;
	}

	private record Playing(int priority, String id, int tick) {}

	/** @return animations of the registry that play on the player now */
	private static List<Playing> playingOf(AbstractClientPlayer player) throws ReflectiveOperationException
	{
		List<Playing> list = new ArrayList<>();
		AnimationStack stack = PlayerAnimationAccess.getPlayerAnimLayer(player);
		if (layersField == null)
		{
			layersField = AnimationStack.class.getDeclaredField("layers");
			layersField.setAccessible(true);
		}
		@SuppressWarnings("unchecked") List<Pair<Integer, IAnimation>> layers = (List<Pair<Integer, IAnimation>>)layersField.get(stack);
		Map<Object, ResourceLocation> names = null;
		for (Pair<Integer, IAnimation> layer : new ArrayList<>(layers))
		{
			IAnimation animation = layer.getRight();
			while (animation instanceof ModifierLayer<?> modifierLayer) { animation = modifierLayer.getAnimation(); }
			if (!(animation instanceof KeyframeAnimationPlayer player1) || !player1.isActive()) { continue; }

			if (names == null)
			{
				names = new java.util.IdentityHashMap<>();
				for (Map.Entry<ResourceLocation, ?> entry : PlayerAnimationRegistry.getAnimations().entrySet()) { names.put(entry.getValue(), entry.getKey()); }
			}
			ResourceLocation id = names.get(player1.getData());
			if (id != null) { list.add(new Playing(layer.getLeft(), id.toString(), player1.getTick())); }
		}
		return list;
	}

	private static void apply(AbstractClientPlayer actor, String state, UUID uuid)
	{
		if (state.equals(applied.get(actor))) { return; }
		applied.put(actor, state);
		Long received = ActorAnimations.RECEIVED.get(uuid);
		int late = received != null ? (int)((System.nanoTime() - received) / 50_000_000L) : 0; // ticks since the server sent it

		Map<Integer, ModifierLayer<IAnimation>> layers = actorLayers.computeIfAbsent(actor, (a) -> new HashMap<>());
		Map<Integer, Boolean> used = new HashMap<>();
		for (String entry : state.split(";"))
		{
			String[] parts = entry.split(",");
			if (parts.length != 3) { continue; }
			int priority = Integer.parseInt(parts[0]), tick = Integer.parseInt(parts[2]);
			ResourceLocation id = ResourceLocation.tryParse(parts[1]);
			Object animation = id != null ? PlayerAnimationRegistry.getAnimation(id) : null;
			if (!(animation instanceof KeyframeAnimation keyframes)) { continue; }

			ModifierLayer<IAnimation> layer = layers.computeIfAbsent(priority, (p) ->
			{
				ModifierLayer<IAnimation> created = new ModifierLayer<>();
				PlayerAnimationAccess.getPlayerAnimLayer(actor).addAnimLayer(p, created);
				return created;
			});
			layer.setAnimation(new KeyframeAnimationPlayer(keyframes, tick + late));
			used.put(priority, true);
		}
		for (Map.Entry<Integer, ModifierLayer<IAnimation>> layer : layers.entrySet())
		{
			if (!used.containsKey(layer.getKey())) { layer.getValue().setAnimation(null); }
		}
	}
}
