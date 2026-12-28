package net.vowless.mocapfigura.test;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.client.player.AbstractClientPlayer;
import net.vowless.mocapfigura.client.ActorAvatars;
import net.vowless.mocapfigura.test.harness.ClientGameTestContext;
import net.vowless.mocapfigura.test.harness.FabricClientGameTest;
import net.vowless.mocapfigura.test.harness.TestSingleplayerContext;
import org.figuramc.figura.FiguraMod;
import org.figuramc.figura.animation.Animation;
import org.figuramc.figura.avatar.Avatar;
import org.figuramc.figura.avatar.AvatarManager;
import org.figuramc.figura.permissions.PermissionManager;
import org.luaj.vm2.LuaValue;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;

/**
 * Uses a local avatar, because there is no Figura account in tests. Everything is started with commands of the player and checked on the client.
 * Set FIGURA_SERVER to an address to run it on a server and stop it at the end, the player has to be an operator there.
 */
public class FiguraTest implements FabricClientGameTest
{
	private static final String SERVER = System.getenv("FIGURA_SERVER");
	private static final UUID NOTCH = UUID.fromString("069a79f4-44e9-4726-a5be-fca90e38aaf5");
	private static final String[] STATES = {
			"hat=false text= pings=0 wave=false",
			"hat=true text= pings=1 wave=false",
			"hat=true text=hello \u00e4 pings=2 wave=true",
			"hat=false text=hello \u00e4 pings=3 wave=true",
			"hat=true text=hello \u00e4 pings=4 wave=true"};
	private final long[] pingTimes = new long[STATES.length];
	private ClientGameTestContext ctx;

	@Override public void runTest(ClientGameTestContext ctx)
	{
		this.ctx = ctx;
		ctx.runOnClient((minecraft) -> minecraft.options.pauseOnLostFocus = false);
		if (SERVER == null)
		{
			try (TestSingleplayerContext world = ctx.worldBuilder().adjustSettings((state) -> state.setAllowCommands(true)).create()) { runInWorld(); }
		}
		else
		{
			connect();
			try
			{
				runInWorld();
				testRejoin();
			}
			finally { command("stop"); }
		}
		System.out.println("FIGURA: test passed");
	}

	private void runInWorld()
	{
		ctx.waitTicks(100);
		loadAvatar();
		//? if >=1.20.2 {
		warmUp();
		//?}
		record();
		for (int i = 0; i < 2; i++) { testPlayback(i); }
		testTwoActors();
		testLoop();
		testReturningViewer();
		testModifiers();
	}

	private void loadAvatar()
	{
		Path directory = FiguraMod.getFiguraDirectory().resolve("avatars").resolve("test");
		try
		{
			Files.createDirectories(directory);
			for (String file : List.of("avatar.json", "model.bbmodel", "script.lua"))
			{
				try (InputStream stream = FiguraTest.class.getResourceAsStream("/test_avatar/" + file))
				{
					Files.copy(stream, directory.resolve(file), StandardCopyOption.REPLACE_EXISTING);
				}
			}
		}
		catch (IOException e) { throw new RuntimeException(e); }

		ctx.runOnClient((minecraft) -> AvatarManager.loadLocalAvatar(directory));
		ctx.waitFor((minecraft) -> isReady(playerAvatar(minecraft)), 200);
		System.out.println("FIGURA: avatar of the player has " + ctx.computeOnClient((minecraft) -> playerAvatar(minecraft).fileSize) + " bytes");
	}

	//? if >=1.20.2 {
	/** The first recording and playback stop the server for a moment. */
	private void warmUp()
	{
		command("mocap settings recording start_instantly true");
		command("mocap recording start");
		ctx.waitTicks(40);
		command("mocap recording stop");
		command("mocap recording save warm_up");
		command("mocap playback start_at warm_up 0 -60 3");
		waitForActor();
		ctx.waitFor((minecraft) -> actors(minecraft).isEmpty(), 100);
	}

	//?}
	/** The avatar goes through all STATES. */
	private void record()
	{
		command("tp @s 0 -60 0 0 10");
		//? if <1.20.2 {
		/*command("mocap settings recording start_instantly true");
		*///?}
		command("mocap recording start");
		ctx.waitTicks(50);
		pingTimes[1] = ping("hat", LuaValue.TRUE);
		ctx.waitTicks(30);
		pingTimes[2] = ping("wave", LuaValue.valueOf("hello \u00e4"));
		ctx.waitTicks(30);
		pingTimes[3] = ping("hat", LuaValue.FALSE);
		ctx.waitTicks(30);
		pingTimes[4] = ping("hat", LuaValue.TRUE);
		ctx.waitTicks(30);
		command("mocap recording stop");
		command("mocap recording save figura_test");
		ping("hat", LuaValue.FALSE); // the player should look different from the actor
		ctx.waitTicks(5);
		System.out.println("FIGURA: player " + ctx.computeOnClient((minecraft) -> state(playerAvatar(minecraft))));
	}

	private void testPlayback(int i)
	{
		start();
		UUID actor = waitForActor();
		ctx.runOnClient((minecraft) ->
		{
			check(avatar(actor) != playerAvatar(minecraft), "actor should have its own copy of the avatar");
			check(avatar(actor).nbt.equals(playerAvatar(minecraft).nbt), "actor should have the same avatar as the player");
			check(avatar(actor).luaRuntime.getUser().getUUID().equals(actor), "script should belong to the actor");
			check(!avatar(actor).isHost, "actor isn't the host");
			check(PermissionManager.get(actor) == PermissionManager.get(minecraft.player.getUUID()), "actor should have permissions of the player");
		});
		checkState(actor, "at the start", STATES[0]);

		long[] times = new long[STATES.length];
		for (int j = 1; j < STATES.length; j++)
		{
			times[j] = waitForPings(actor, j);
			checkState(actor, "after ping " + j, STATES[j]);
			if (j == 2 || j == 3)
			{
				ctx.waitTicks(3);
				ctx.takeScreenshot("figura_" + (j == 2 ? "hat_" : "no_hat_") + i);
			}
			if (j > 1)
			{
				long recorded = pingTimes[j] - pingTimes[j - 1], played = times[j] - times[j - 1];
				System.out.println("FIGURA: ping " + j + " after " + played + " ticks, recorded after " + recorded);
				check(Math.abs(recorded - played) <= 10, "ping at a wrong time"); // measured on the client, which can lag
			}
		}
		check(ctx.computeOnClient((minecraft) -> state(playerAvatar(minecraft))).startsWith("hat=false"), "pings of the actor shouldn't change the avatar of the player");
		ctx.waitFor((minecraft) -> actors(minecraft).isEmpty(), 100);
		ctx.waitTicks(110);
		check(ctx.computeOnClient((minecraft) -> avatar(actor) == null), "avatar should be removed after the actor");
		check(ctx.computeOnClient((minecraft) -> ActorAvatars.getPlayer(actor) == null), "removed actor should be forgotten");
	}

	private void testTwoActors()
	{
		start();
		UUID first = waitForActor();
		waitForPings(first, 2);
		start();
		ctx.waitFor((minecraft) -> actors(minecraft).size() == 2, 200);
		UUID second = actors().stream().filter((uuid) -> !uuid.equals(first)).findFirst().orElseThrow();
		ctx.waitFor((minecraft) -> isReady(avatar(second)), 40);
		check(ctx.computeOnClient((minecraft) -> pings(avatar(first))) >= 2, "first actor should keep its state");
		checkState(second, "second actor", STATES[0]);
		stopAll();
	}

	private void testLoop()
	{
		command("mocap playback modifiers set time loop true");
		start();
		UUID actor = waitForActor();
		waitForPings(actor, 4);
		waitForPings(actor, 0);
		check(actor.equals(onlyActor()), "actor should stay the same in a loop");
		checkState(actor, "after the loop", STATES[0]);
		command("mocap playback modifiers reset");
		stopAll();
	}

	private void testReturningViewer()
	{
		command("mocap playback modifiers set time loop true");
		start();
		UUID actor = waitForActor();
		command("tp @s 1000 -60 0");
		ctx.waitTicks(20);
		check(actors().isEmpty(), "actor should be too far away");
		command("tp @s 0 -60 0 0 10");
		ctx.waitFor((minecraft) -> !actors(minecraft).isEmpty() && isReady(avatar(actor)), 100);
		ctx.waitTicks(3);
		System.out.println("FIGURA: actor after coming back " + ctx.computeOnClient((minecraft) -> state(avatar(actor))));
		command("mocap playback modifiers reset");
		stopAll();
	}

	private void testModifiers()
	{
		UUID player = ctx.computeOnClient((minecraft) -> minecraft.player.getUUID());
		String playerName = ctx.computeOnClient((minecraft) -> minecraft.player.getGameProfile().getName());

		checkOwner("player_name blank", player);
		checkOwner("player_name set " + playerName, player);
		checkOwner("player_name set Notch", NOTCH);
		checkOwner("player_name set zz_guard_1_zz", null);
		checkOwner("player_skin from_player Notch", NOTCH);
		checkOwner("player_skin from_file missing", null);
		checkOwner("addon_setting figura show_avatars false", null);
		command("mocap settings addons figura show_avatars false");
		checkOwner(null, null);
		command("mocap settings addons figura show_avatars true");
		checkOwner(null, player);
	}

	private void checkOwner(String modifier, UUID expected)
	{
		if (modifier != null) { command("mocap playback modifiers set " + modifier); }
		start();
		ctx.waitFor((minecraft) -> !actors(minecraft).isEmpty(), 200);
		ctx.waitTicks(10);
		UUID actor = onlyActor();
		UUID owner = ctx.computeOnClient((minecraft) -> ActorAvatars.getPlayer(actor));
		boolean hasAvatar = ctx.computeOnClient((minecraft) -> avatar(actor) != null);
		System.out.println("FIGURA: with " + modifier + " owner is " + owner + ", avatar visible: " + hasAvatar);
		check(expected == null ? owner == null : expected.equals(owner), "wrong owner of the avatar, expected " + expected);
		check(hasAvatar == ctx.computeOnClient((minecraft) -> minecraft.player.getUUID()).equals(expected), "only the avatar of the player exists");
		stopAll();
		command("mocap playback modifiers reset");
	}

	/** Clients register their packets after they joined, when they already see the actor. */
	private void testRejoin()
	{
		command("mocap playback modifiers set time loop true");
		start();
		waitForActor();
		disconnect();
		connect();
		ctx.waitFor((minecraft) -> !actors(minecraft).isEmpty(), 200);
		ctx.waitTicks(20);
		List<UUID> actors = actors();
		System.out.println("FIGURA: actors after joining again " + actors);
		check(!actors.isEmpty(), "playback should still be there");
		check(ctx.computeOnClient((minecraft) -> minecraft.player.getUUID().equals(ActorAvatars.getPlayer(actors.get(0)))), "client should know the avatar after joining");
		command("mocap playback modifiers reset");
		command("mocap playback stop_all including_others");
	}

	private void connect()
	{
		ctx.runOnClient((minecraft) -> ConnectScreen.startConnecting(new TitleScreen(), minecraft, ServerAddress.parseString(SERVER),
				//? if >=1.20.6 {
				new ServerData("test", SERVER, ServerData.Type.OTHER), false, null));
				//?} elif <1.20.2 {
				/*new ServerData("test", SERVER, false), false));
				*///?} elif >=1.20.2 && <1.20.6 {
				/*new ServerData("test", SERVER, ServerData.Type.OTHER), false));
				*///?}
		ctx.waitFor((minecraft) -> minecraft.level != null && minecraft.player != null && minecraft.screen == null, 1200);
	}

	private void disconnect()
	{
		ctx.runOnClient((minecraft) ->
		{
			minecraft.level.disconnect();
			//? if >=1.20.2 {
			minecraft.disconnect(new TitleScreen());
			//?} elif <1.20.2 {
			/*minecraft.clearLevel(new TitleScreen());
			*///?}
		});
		ctx.waitTicks(20);
	}

	private void start()
	{
		command("mocap playback start_at figura_test 0 -60 3");
	}

	private void stopAll()
	{
		command("mocap playback stop_all");
		ctx.waitFor((minecraft) -> actors(minecraft).isEmpty(), 100);
	}

	private void command(String command)
	{
		ctx.runOnClient((minecraft) -> minecraft.player.connection.sendCommand(command));
		ctx.waitTicks(2);
	}

	//? if >=1.20.2 {
	/** @return ticks of the client, because its time in the world jumps after a lag of the server */
	private long ping(String name, LuaValue argument)
	//?} elif <1.20.2 {
	/*/^* @return time in the world ^/
	private long ping(String name, LuaValue argument)
	*///?}
	{
		return ctx.computeOnClient((minecraft) ->
		{
			playerAvatar(minecraft).luaRuntime.ping.get(name).call(argument);
			//? if >=1.20.2 {
			return ctx.getTicks();
			//?} elif <1.20.2 {
			/*return minecraft.level.getGameTime();
			*///?}
		});
	}

	//? if >=1.20.2 {
	/** @return ticks of the client, because its time in the world jumps after a lag of the server */
	private long waitForPings(UUID actor, int count)
	//?} elif <1.20.2 {
	/*/^* @return time in the world ^/
	private long waitForPings(UUID actor, int count)
	*///?}
	{
		ctx.waitFor((minecraft) -> isReady(avatar(actor)) && pings(avatar(actor)) == count, 300);
		//? if >=1.20.2 {
		return ctx.computeOnClient((minecraft) -> ctx.getTicks());
		//?} elif <1.20.2 {
		/*return ctx.computeOnClient((minecraft) -> minecraft.level.getGameTime());
		*///?}
	}

	private static int pings(Avatar avatar)
	{
		return avatar.luaRuntime.avatar_meta.storedStuff.get("pings").toint();
	}

	private void checkState(UUID actor, String when, String expected)
	{
		String state = ctx.computeOnClient((minecraft) -> state(avatar(actor)));
		System.out.println("FIGURA: " + when + ": " + state);
		check(state.equals(expected), "wrong state " + when + ", expected " + expected);
	}

	private static String state(Avatar avatar)
	{
		var stored = avatar.luaRuntime.avatar_meta.storedStuff;
		return "hat=" + stored.get("hat") + " text=" + stored.get("text") + " pings=" + stored.get("pings")
				+ " wave=" + avatar.animations.values().stream().anyMatch(Animation::isPlaying);
	}

	private static boolean isReady(Avatar avatar)
	{
		return avatar != null && avatar.loaded && avatar.nbt != null && avatar.luaRuntime != null && !avatar.scriptError;
	}

	private static Avatar avatar(UUID uuid)
	{
		return AvatarManager.getLoadedAvatar(uuid);
	}

	private static Avatar playerAvatar(Minecraft minecraft)
	{
		return avatar(minecraft.player.getUUID());
	}

	private List<UUID> actors()
	{
		return ctx.computeOnClient(FiguraTest::actors);
	}

	private static List<UUID> actors(Minecraft minecraft)
	{
		return minecraft.level.players().stream().filter((player) -> player != minecraft.player).map(AbstractClientPlayer::getUUID).toList();
	}

	/** Mocap may have to download the skin before it starts. */
	private UUID waitForActor()
	{
		ctx.waitFor((minecraft) -> !actors(minecraft).isEmpty(), 200);
		UUID actor = onlyActor();
		//? if >=1.20.2 {
		long start = ctx.computeOnClient((minecraft) -> ctx.getTicks());
		//?} elif <1.20.2 {
		/*long start = ctx.computeOnClient((minecraft) -> minecraft.level.getGameTime());
		*///?}
		ctx.waitFor((minecraft) -> isReady(avatar(actor)) && avatar(actor).luaRuntime.getUser() != null, 40);
		//? if >=1.20.2 {
		System.out.println("FIGURA: avatar loaded " + (ctx.computeOnClient((minecraft) -> ctx.getTicks()) - start) + " ticks after the actor appeared");
		//?} elif <1.20.2 {
		/*System.out.println("FIGURA: avatar loaded " + (ctx.computeOnClient((minecraft) -> minecraft.level.getGameTime()) - start) + " ticks after the actor appeared");
		*///?}
		return actor;
	}

	private UUID onlyActor()
	{
		List<UUID> actors = actors();
		check(actors.size() == 1, "there should be one actor, got " + actors.size());
		return actors.get(0);
	}

	private static void check(boolean condition, String message)
	{
		if (!condition) { throw new AssertionError("FIGURA FAILED: " + message); }
	}
}
