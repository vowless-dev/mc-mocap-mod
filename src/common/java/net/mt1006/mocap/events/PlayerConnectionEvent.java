package net.mt1006.mocap.events;

//? if >=26.4 {
import net.minecraft.commands.CommandPermissionLevels;
//?} elif >=1.21.11 && <26.4 {
/*import net.minecraft.commands.Commands;
*///?}
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.server.level.ServerLevel;
import net.mt1006.mocap.mocap.playing.PlaybackManager;
import net.mt1006.mocap.utils.FakePlayer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.mt1006.mocap.MocapMod;
import net.mt1006.mocap.command.CommandsContext;
import net.mt1006.mocap.mocap.playing.PovManager;
import net.mt1006.mocap.mocap.settings.Settings;
import net.mt1006.mocap.network.MocapPacketC2S;
import net.mt1006.mocap.network.MocapPacketS2C;
import net.mt1006.mocap.utils.Utils;
import org.jetbrains.annotations.Nullable;

import java.util.*;

public class PlayerConnectionEvent
{
	private static final int MAX_PLAYER_COUNT = 2048;
	private static final int MAX_NOCOL_PLAYER_COUNT = 4096;

	// they need to be synchronized because they can be cleared from the render (client) thread
	public static final Set<ServerPlayer> players = Collections.synchronizedSet(Collections.newSetFromMap(new IdentityHashMap<>()));
	public static final Set<UUID> nocolPlayers = Collections.synchronizedSet(new HashSet<>());

	public static void onPlayerJoin(MocapPacketC2S.Client client)
	{
		MocapPacketS2C.sendOnLogin(client);
		if (client.getPlayer() != null) { sendActors(client.getPlayer()); }
	}

	/** Without it actors of playbacks started before joining are invisible, as client doesn't know their profiles. */
	private static void sendActors(ServerPlayer player)
	{
		if (PlaybackManager.playbacks.isEmpty() || MocapMod.server == null) { return; }
		for (ServerLevel level : MocapMod.server.getAllLevels())
		{
			for (ServerPlayer actor : level.players())
			{
				if (!(actor instanceof FakePlayer)) { continue; }
				player.connection.send(new ClientboundPlayerInfoUpdatePacket(ClientboundPlayerInfoUpdatePacket.Action.ADD_PLAYER, actor));
			}
		}
	}

	public static void onPlayerLeave(ServerPlayer player)
	{
		PovManager.restore(player);
		players.remove(player);
		CommandsContext.removePlayer(player);
	}

	public static void addPlayer(@Nullable ServerPlayer player)
	{
		if (player == null || players.size() >= MAX_PLAYER_COUNT) { return; }
		players.add(player);
		players.removeIf(Entity::isRemoved);
	}

	public static void addNocolPlayer(UUID uuid)
	{
		if (nocolPlayers.size() >= MAX_NOCOL_PLAYER_COUNT) { return; }
		nocolPlayers.add(uuid);
	}

	public static void removeNocolPlayer(UUID uuid)
	{
		nocolPlayers.remove(uuid);
	}

	public static void experimentalReleaseWarning(ServerPlayer player)
	{
		//TODO: remove completely?
		if (MocapMod.EXPERIMENTAL
				&& MocapMod.SHOW_EXPERIMENTAL_WARNING
				//? if >=26.4 {
				&& CommandPermissionLevels.LEVEL_GAMEMASTERS.check(player.permissions())
				//?} elif <1.21.11 {
				/*&& player.hasPermissions(2)
				*///?} elif >=1.21.11 && <26.4 {
				/*&& Commands.LEVEL_GAMEMASTERS.check(player.permissions())
				*///?}
				&& Settings.EXPERIMENTAL_RELEASE_WARNING.val)
		{
			Utils.sendComponent(player, Utils.getTranslatableComponent(player, "warning.experimental")
					.append(Utils.getOpenUrlComponent("https://modrinth.com/mod/motion-capture/versions?c=release",
							Utils.getTranslatableComponent(player, "warning.experimental.stable_download")))
					.append(Utils.getOpenUrlComponent("https://discord.gg/nzDETZhqur", Component.literal("§n[Discord]§r ")))
					.append(Utils.getOpenUrlComponent("https://github.com/mt1006/mc-mocap-mod", Component.literal("§n[GitHub]§r ")))
					.append(Utils.getSuggestCommandComponent("/mocap settings advanced experimental_release_warning false",
							Utils.getTranslatableComponent(player, "warning.experimental.disable_message"))));
		}
	}
}
