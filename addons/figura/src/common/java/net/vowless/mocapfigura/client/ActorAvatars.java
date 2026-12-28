package net.vowless.mocapfigura.client;

//? if <1.20.2 {
/*import io.netty.buffer.Unpooled;
*///?}
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
//? if <1.20.2 {
/*import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.game.ServerboundCustomPayloadPacket;
*///?}
import net.vowless.mocapfigura.network.ActorAvatarPayload;
import net.vowless.mocapfigura.network.ActorPingPayload;
import net.vowless.mocapfigura.network.PingPayload;
import org.figuramc.figura.avatar.Avatar;
import org.figuramc.figura.avatar.AvatarManager;
import org.figuramc.figura.backend2.NetworkStuff;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.Map;
import java.util.Queue;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
//? if >=1.20.2 {
import java.util.function.Consumer;
//?} elif <1.20.2 {
/*import java.util.function.BooleanSupplier;
*///?}

/** Client side: loads avatars of players for actors. Only used if Figura is installed. */
public class ActorAvatars
{
	private static final int REMOVE_AFTER = 100;
	private static final int MAX_WAITING_PINGS = 256;
	private static final Map<UUID, Actor> ACTORS = new ConcurrentHashMap<>();
	//? if >=1.20.2 {
	private static Consumer<PingPayload> pingSender = (payload) -> {};
	//?} elif <1.20.2 {
	/*private static BooleanSupplier canSendPings = () -> false;
	*///?}

	//? if >=1.20.2 {
	/** @param payloadSender sends a ping if the server knows the packet */
	public static void init(Consumer<PingPayload> payloadSender)
	//?} elif <1.20.2 {
	/*/^* @param canSendPingsSupplier checks if the server knows the packet with pings ^/
	public static void init(BooleanSupplier canSendPingsSupplier)
	*///?}
	{
		//? if >=1.20.2 {
		pingSender = payloadSender;
		//?} elif <1.20.2 {
		/*canSendPings = canSendPingsSupplier;
		*///?}
	}

	public static @Nullable UUID getPlayer(UUID actorId)
	{
		Actor actor = ACTORS.get(actorId);
		return actor != null ? actor.player : null;
	}

	public static void onAvatar(ActorAvatarPayload payload)
	{
		UUID player = payload.player().orElse(null);
		if (player == null)
		{
			if (ACTORS.remove(payload.actor()) != null) { AvatarManager.clearAvatars(payload.actor()); }
			return;
		}

		Actor actor = ACTORS.get(payload.actor());
		if (actor == null || payload.reset() || !actor.player.equals(player)) { ACTORS.put(payload.actor(), new Actor(payload.actor(), player)); }
	}

	public static void onPing(ActorPingPayload payload)
	{
		Actor actor = ACTORS.get(payload.actor());
		if (actor == null) { return; }
		if (actor.waitingPings.size() >= MAX_WAITING_PINGS) { actor.waitingPings.remove(); }
		actor.waitingPings.add(payload);
	}

	/** Called when the avatar of this player sends a ping. The backend of Figura doesn't tell the server about it. */
	public static void sendPing(int id, byte[] data)
	{
		//? if >=1.20.2 {
		if (Minecraft.getInstance().getConnection() == null || data.length > PingPayload.MAX_LENGTH) { return; }
		pingSender.accept(new PingPayload(id, data));
		//?} elif <1.20.2 {
		/*Minecraft minecraft = Minecraft.getInstance();
		if (minecraft.getConnection() == null || data.length > PingPayload.MAX_LENGTH || !canSendPings.getAsBoolean()) { return; }
		FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
		new PingPayload(id, data).write(buf);
		minecraft.getConnection().send(new ServerboundCustomPayloadPacket(PingPayload.ID, buf));
		*///?}
	}

	public static void tick(Minecraft minecraft)
	{
		if (minecraft.level == null || minecraft.getConnection() == null) { ACTORS.clear(); }
		else if (!AvatarManager.panic) { ACTORS.values().removeIf((actor) -> !actor.tick(minecraft)); }
	}

	private static class Actor
	{
		private final UUID id;
		private final UUID player;
		private final Queue<ActorPingPayload> waitingPings = new ArrayDeque<>();
		private @Nullable Avatar avatar = null;
		private @Nullable CompoundTag loadedData = null;
		private int missingTicks = 0;

		private Actor(UUID id, UUID player)
		{
			this.id = id;
			this.player = player;
		}

		private boolean tick(Minecraft minecraft)
		{
			boolean visible = minecraft.level.getPlayerByUUID(id) != null;
			boolean listed = minecraft.getConnection().getPlayerInfo(id) != null;
			missingTicks = (visible || listed) ? 0 : (missingTicks + 1);

			// a removed actor leaves the player list before it disappears
			if (visible && listed) { updateAvatar(); }
			if (avatar != null && avatar.loaded && (avatar.luaRuntime == null || avatar.luaRuntime.getUser() != null)) // scripts can't use the player before that
			{
				ActorPingPayload ping;
				//? if >=1.20.6 {
				while ((ping = waitingPings.poll()) != null) { avatar.runPing(ping.id(), ping.data()); }
				//?} elif <1.20.6 {
				/*while ((ping = waitingPings.poll()) != null) { avatar.runPing(ping.pingId(), ping.data()); }
				*///?}
			}
			if (missingTicks < REMOVE_AFTER) { return true; }

			AvatarManager.clearAvatars(id); // Figura keeps avatars of players who left, they would add up
			return false;
		}

		/** Every actor needs its own copy, because the script of an avatar belongs to a single entity. */
		private void updateAvatar()
		{
			Avatar source = AvatarManager.getAvatarForPlayer(player); // downloads it if needed, also for offline players
			CompoundTag data = (source != null && source.loaded) ? source.nbt : null;
			if (data == null) { return; } // the player may have left the server, so the actor keeps its avatar

			boolean isLoaded = (avatar != null && AvatarManager.getLoadedAvatar(id) == avatar);
			boolean changed = (data != loadedData && !data.equals(loadedData));
			loadedData = data;
			if (isLoaded && !changed) { return; }

			AvatarManager.setAvatar(id, data);
			avatar = AvatarManager.getLoadedAvatar(id);

			// Figura would ask its backend for an avatar of the actor and replace this one with the answer
			AvatarManager.getAvatarForPlayer(id);
			NetworkStuff.clear(id);
		}
	}
}
