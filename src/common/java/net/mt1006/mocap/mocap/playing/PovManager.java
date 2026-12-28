package net.mt1006.mocap.mocap.playing;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.mt1006.mocap.api.v1.io.CommandInfo;
import net.mt1006.mocap.mocap.playing.playback.PlaybackRoot;
import org.jetbrains.annotations.Nullable;

import java.util.*;

/** Watching playback from the point of view of its actor. */
public class PovManager
{
	private record Viewer(Entity actor, GameType gameType, ServerLevel level, Vec3 pos, float rotY, float rotX) {}
	private static final Map<ServerPlayer, Viewer> viewers = new HashMap<>();

	public static boolean start(CommandInfo info, @Nullable PlaybackRoot playback, int actorNumber)
	{
		ServerPlayer player = info.getSourcePlayer();
		if (player == null) { return info.sendFailure("failure.resolve_player"); }
		if (playback == null) { return info.sendFailureWithTip("playback.stop.unable_to_find_playback"); }

		List<Entity> actors = playback.getActors();
		if (actorNumber < 1 || actorNumber > actors.size()) { return info.sendFailure("playback.pov.wrong_actor", actors.size()); }
		Entity actor = actors.get(actorNumber - 1);

		Viewer previous = viewers.get(player);
		viewers.put(player, previous != null
				? new Viewer(actor, previous.gameType, previous.level, previous.pos, previous.rotY, previous.rotX)
				//? if >=1.21.8 {
				: new Viewer(actor, player.gameMode.getGameModeForPlayer(), player.level(), player.position(), player.getYRot(), player.getXRot()));
				//?} elif <1.21.8 {
				/*: new Viewer(actor, player.gameMode.getGameModeForPlayer(), player.serverLevel(), player.position(), player.getYRot(), player.getXRot()));
				*///?}

		player.setGameMode(GameType.SPECTATOR);
		player.setCamera(actor);
		return info.sendSuccess("playback.pov.start");
	}

	public static boolean stop(CommandInfo info)
	{
		ServerPlayer player = info.getSourcePlayer();
		if (player == null) { return info.sendFailure("failure.resolve_player"); }
		if (!viewers.containsKey(player)) { return info.sendFailure("playback.pov.not_watching"); }

		restore(player);
		return info.sendSuccess("playback.pov.stop");
	}

	public static boolean isWatching(ServerPlayer player)
	{
		return viewers.containsKey(player);
	}

	public static void onTick()
	{
		if (viewers.isEmpty()) { return; }

		for (Map.Entry<ServerPlayer, Viewer> entry : List.copyOf(viewers.entrySet()))
		{
			ServerPlayer player = entry.getKey();

			// camera is reset by the game when viewer sneaks or when actor disappears
			if (player.isRemoved()) { viewers.remove(player); }
			else if (player.getCamera() != entry.getValue().actor || entry.getValue().actor.isRemoved()) { restore(player); }
		}
	}

	/** Also needs to be called before player is saved, so it won't stay in a spectator mode after rejoining. */
	public static void restore(ServerPlayer player)
	{
		Viewer viewer = viewers.remove(player);
		if (viewer == null) { return; }

		player.setCamera(player);
		player.setGameMode(viewer.gameType);
		//? if >=1.21.3 {
		player.teleportTo(viewer.level, viewer.pos.x, viewer.pos.y, viewer.pos.z, Set.of(), viewer.rotY, viewer.rotX, false);
		//?} elif <1.21.3 {
		/*player.teleportTo(viewer.level, viewer.pos.x, viewer.pos.y, viewer.pos.z, Set.of(), viewer.rotY, viewer.rotX);
		*///?}
	}

	public static void restoreAll()
	{
		List.copyOf(viewers.keySet()).forEach(PovManager::restore);
	}
}
