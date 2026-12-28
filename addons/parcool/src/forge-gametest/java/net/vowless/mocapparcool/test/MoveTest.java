package net.vowless.mocapparcool.test;

//? if >=1.20.4 {
import com.alrex.parcool.api.unstable.action.ParCoolActionEvent;
//?}
import com.alrex.parcool.client.animation.Animator;
import com.alrex.parcool.client.input.KeyBindings;
import com.alrex.parcool.common.action.Action;
//? if >=1.20.4 {
import com.alrex.parcool.common.action.impl.ChargeJump;
import com.alrex.parcool.common.capability.Animation;
//?} elif <1.20.4 {
/*import com.alrex.parcool.common.action.impl.WallJump;
import com.alrex.parcool.common.capability.impl.Animation;
*///?}
import com.alrex.parcool.common.capability.Parkourability;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.AccessibilityOnboardingScreen;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.Predicate;

/** Plays by itself: does moves with real key input while recording, then compares them with the ones players see on the actor. */
@Mod.EventBusSubscriber(modid = "mocap_parcool_test", value = Dist.CLIENT)
public class MoveTest
{
	private static final Minecraft minecraft = Minecraft.getInstance();
	private static final Set<String> STANDING_STILL = Set.of("ClingToCliff", "HangDown");
	/** Values set by the data of the packet when a move starts. */
	//? if >=1.20.4 {
	private static final Set<String> START_DATA = Set.of("clingWallDirection", "dodgeDirection",
			"wallIsRightward", "runningWallDirection", "runningDirection", "slidingVec", "currentAnimation", "wallDirection");
	//?} elif <1.20.4 {
	/*private static final Set<String> START_DATA = Set.of("dodgeDirection",
			"wallIsRightward", "runningWallDirection", "runningDirection", "currentAnimation", "wallDirection");
	*///?}
	private static final List<Step> steps = new ArrayList<>();
	private static final Map<KeyMapping, Integer> pressed = new java.util.HashMap<>();
	private static final Map<String, Timeline> timelines = new TreeMap<>();
	private static final Set<String> photographed = new HashSet<>();
	private static int ticks = 0, total = 0, lastTick = 0;
	private static boolean finished = false, opened = false, failed = false, follow = false, ownMoves = false, watching = false;
	private static String observed = null;

	private record Step(int tick, Runnable action) {}

	/** What was seen of one player, in ticks since the beginning. */
	private static class Timeline
	{
		private final Map<String, TreeSet<Integer>> moves = new TreeMap<>(), animations = new TreeMap<>();
		private final List<String> starts = new ArrayList<>();
		private final List<Integer> startTicks = new ArrayList<>();
		private final Map<String, Vec3> positions = new TreeMap<>(); // after doing the move for a while
		private final List<Integer> serverTicks = new ArrayList<>();
		private int length = 0;
		//? if >=1.20.4 {
		private int charge = 0; // of the jump
		//?}
		private float bodyYaw = 0.0f; // 5 ticks after starting to run on the wall
	}

	@SubscribeEvent public static void onTickStart(TickEvent.ClientTickEvent event)
	{
		if (event.phase != TickEvent.Phase.START || minecraft.player == null) { return; }
		pressed.entrySet().removeIf((entry) ->
		{
			boolean down = entry.getValue() > ticks;
			entry.getKey().setDown(down);
			return !down;
		});
	}

	@SubscribeEvent public static void onTick(TickEvent.ClientTickEvent event)
	{
		if (event.phase != TickEvent.Phase.END) { return; }
		if (++total > 14000) { finish("timeout, screen " + minecraft.screen); }
		if (minecraft.player == null)
		{
			if (minecraft.screen instanceof AccessibilityOnboardingScreen) { minecraft.setScreen(new TitleScreen()); } // on the first start
			if (opened && minecraft.screen instanceof DisconnectedScreen) { finish("disconnected"); }
			if (!opened && minecraft.screen instanceof TitleScreen && total > 40) { opened = true; createWorld(); }
			return;
		}
		if (steps.isEmpty()) { plan(); }

		observe();
		ticks++;
		steps.stream().filter((s) -> s.tick == ticks).forEach((s) -> s.action.run());
	}

	private static void at(int tick, Runnable action)
	{
		steps.add(new Step(tick, action));
		lastTick = Math.max(lastTick, tick);
	}

	private static void press(int tick, int duration, KeyMapping... keys)
	{
		at(tick, () -> { for (KeyMapping key : keys) { pressed.put(key, ticks + duration); } });
	}

	private static void plan()
	{
		KeyMapping upKey = minecraft.options.keyUp, downKey = minecraft.options.keyDown, leftKey = minecraft.options.keyLeft, rightKey = minecraft.options.keyRight,
				jumpKey = minecraft.options.keyJump, sneakKey = minecraft.options.keyShift, sprintKey = minecraft.options.keySprint,
				fastKey = KeyBindings.getKeyFastRunning(), crawlKey = KeyBindings.getKeyCrawl(), dodgeKey = KeyBindings.getKeyDodge(),
				clingKey = KeyBindings.getKeyGrabWall(), hangKey = KeyBindings.getKeyHangDown(), slideDownKey = KeyBindings.getKeyWallSlide(),
				breakfallKey = KeyBindings.getKeyBreakfall(), wallRunKey = KeyBindings.getKeyHorizontalWallRun(), wallJumpKey = KeyBindings.getKeyWallJump(),
				turnKey = KeyBindings.getKeyQuickTurn();

		at(1, () ->
		{
			minecraft.options.pauseOnLostFocus = false;
			minecraft.options.setCameraType(CameraType.THIRD_PERSON_BACK);
			for (String command : new String[] {
					"gamerule doMobSpawning false", "gamerule doDaylightCycle false", "gamerule fallDamage true", "time set noon", "kill @e[type=!player]", "forceload add -48 -16 112 80",
					"mocap settings recording start_instantly true", "effect give @s resistance infinite 3 true", "effect give @s saturation infinite 1 true", "effect give @s parcool:inexhaustible infinite 0 true"}) { command(command); }
		});
		at(60, () ->
		{
			for (String command : new String[] {
					"fill 17 -60 12 23 -60 12 stone", // vault
					"fill 31 -60 4 31 -54 60 stone", // wall run
					"fill 37 -60 5 43 -58 9 stone", // edge
					"fill 47 -60 5 53 -50 5 stone", // wall jump, slide down
					"fill 57 -60 0 63 -56 3 stone", // platform
					"fill 77 -60 0 83 -36 5 stone", // high platform
					"fill 87 -58 3 93 -58 3 chain[axis=x]",
					"fill -13 -60 7 -7 -52 7 stone", // running up
					"fill -34 -60 -1 -26 -57 30 glass", "fill -33 -60 0 -27 -57 29 water"}) { command(command); }
		});
		int t = place(90, 0.5, -60, 0.5, 0); // not recorded, the game stutters when it does this for the first time
		press(t, 45, upKey, sprintKey, fastKey);
		press(t + 40, 24, crawlKey);
		t += 80;
		int start = t;
		at(t, () -> { observed = "player"; command("mocap recording start"); });
		t += 5;
		t = place(t, 0.5, -60, 0.5, 0); // fast running, flip and slide
		press(t, 45, upKey, sprintKey, fastKey);
		press(t + 18, 2, jumpKey, leftKey, rightKey);
		press(t + 40, 24, crawlKey);
		press(t + 45, 15, upKey);
		t += 75;
		t = place(t, 0.5, -60, 0.5, 0);
		press(t, 4, leftKey);
		press(t + 1, 2, dodgeKey);
		press(t + 30, 4, upKey);
		press(t + 31, 2, dodgeKey);
		press(t + 60, 25, sneakKey);
		press(t + 82, 2, jumpKey);
		t += 115;
		t = place(t, 20.5, -60, 0.5, 0); // over the wall
		press(t, 45, upKey, sprintKey, fastKey);
		t += 60;
		t = place(t, 18.0, -60, 5.5, -30);
		press(t, 35, upKey, sprintKey, fastKey);
		t += 50;
		t = place(t, 30.65, -60, 1.5, 0);
		press(t, 45, upKey, sprintKey, fastKey);
		press(t + 14, 2, jumpKey);
		press(t + 15, 28, wallRunKey);
		t += 70;
		t = place(t, 40.5, -60, 4.6, 0);
		press(t, 2, jumpKey);
		press(t + 1, 35, clingKey);
		press(t + 9, 5, leftKey);
		press(t + 30, 2, jumpKey);
		t += 60;
		t = place(t, 50.5, -60, 4.65, 90);
		press(t, 2, jumpKey);
		press(t + 7, 2, jumpKey, wallJumpKey);
		t += 35;
		t = place(t, 50.5, -51, 4.65, 0);
		press(t - 5, 25, slideDownKey);
		t += 35;
		t = place(t, 60.5, -55, 2.5, 0); // roll
		press(t, 40, upKey);
		press(t + 12, 40, breakfallKey);
		t += 60;
		t = place(t, 60.5, -55, 2.5, 0); // tap
		press(t, 12, upKey);
		press(t + 12, 40, breakfallKey);
		t += 60;
		t = place(t, 80.5, -35, 0.5, 0); // jump down
		press(t, 40, upKey, sprintKey, fastKey);
		press(t + 16, 2, jumpKey);
		press(t + 38, 2, jumpKey);
		t += 90;
		t = place(t, 90.5, -60, 3.5, 0);
		press(t, 2, jumpKey);
		press(t + 1, 40, hangKey);
		press(t + 8, 4, upKey);
		press(t + 30, 2, jumpKey);
		t += 60;
		t = place(t, -9.5, -60, 0.5, 0); // up the wall
		at(t - 3, () -> command("tp @s ~ ~ ~ 0 -20"));
		press(t, 40, upKey, sprintKey, fastKey);
		press(t + 15, 20, jumpKey);
		t += 60;
		t = place(t, 0.5, -60, 0.5, 0);
		press(t, 32, upKey, sprintKey, fastKey);
		press(t + 28, 4, sneakKey);
		t += 60;
		//? if >=1.20.4 {
		t = place(t, -29.5, -60, 1.5, 0);
		press(t, 40, upKey, sprintKey, fastKey);
		t += 55;
		//?}
		t = place(t, 0.5, -60, 0.5, 0);
		press(t, 2, turnKey);
		t += 20;
		t = place(t, 0.5, -60, 0.5, 0); // flip backwards
		press(t, 4, downKey, leftKey, rightKey);
		press(t + 1, 2, jumpKey);
		t += 40;
		at(t, () -> { observed = null; command("mocap recording stop"); });
		at(t + 4, () -> command("mocap recording save moves"));
		int movesLength = t - start + 15;

		// this recording begins and ends while hanging
		t = place(t + 20, 40.5, -60, 4.6, 0);
		press(t, 2, jumpKey);
		press(t + 1, 130, clingKey);
		at(t + 20, () -> { observed = "hanging player"; command("mocap recording start"); });
		at(t + 120, () -> { observed = null; command("mocap recording stop"); });
		at(t + 124, () -> command("mocap recording save hanging"));
		t += 140;

		at(t, () -> command("gamemode spectator"));
		t += 10;
		t = place(t, 40.5, -58, 0.5, 0);
		at(t, () -> { observed = "hanging actor"; watching = true; command("mocap playback start hanging"); });
		at(t + 20, () -> photograph("warmup")); // first screenshot makes the game stutter
		at(t + 125, () -> { observed = null; watching = false; });
		t += 130;

		// comes closer in the middle of the move
		at(t, () -> command("tp @s 1000 -50 1000"));
		at(t + 60, () -> command("mocap playback start hanging"));
		at(t + 80, () -> { command("tp @s 40.5 -58 0.5 0 0"); observed = "late viewer"; watching = true; });
		at(t + 180, () -> { observed = null; watching = false; });
		t += 190;

		for (int pass = 1; pass <= 2; pass++)
		{
			String name = "actor, pass " + pass;
			at(t, () -> { photographed.clear(); observed = name; follow = true; command("mocap playback start moves"); });
			at(t + movesLength, () -> { observed = null; follow = false; command("mocap playback stop_all"); });
			t += movesLength + 20;
		}

		for (String transformation : new String[] {"rotation 90", "mirror x"})
		{
			at(t, () -> command("mocap playback modifiers set transformations " + transformation));
			at(t + 5, () -> { observed = transformation; follow = true; command("mocap playback start moves"); });
			at(t + 5 + movesLength, () -> { observed = null; follow = false; command("mocap playback stop_all"); command("mocap playback modifiers reset"); });
			t += movesLength + 20;
		}
		at(t, MoveTest::check);
	}

	private static int place(int tick, double x, double y, double z, float rot)
	{
		at(tick, () -> command("tp @s " + x + " " + y + " " + z + " " + rot + " 0"));
		return tick + 10;
	}

	private static void observe()
	{
		AbstractClientPlayer actor = minecraft.level.players().stream().filter((player) -> player != minecraft.player).findFirst().orElse(null);
		if (follow || watching)
		{
			if (Parkourability.get(minecraft.player).getList().stream().anyMatch(Action::isDoing)) { ownMoves = true; }
		}
		if (observed == null) { return; }

		AbstractClientPlayer player = observed.contains("player") ? minecraft.player : actor;
		if (player == null) { return; }
		Timeline timeline = timelines.computeIfAbsent(observed, (name) -> new Timeline());
		int tick = timeline.length++;
		timeline.serverTicks.add(minecraft.getSingleplayerServer().getTickCount());

		//? if >=1.20.4 {
		timeline.charge = Math.max(timeline.charge, Parkourability.get(player).get(ChargeJump.class).getChargingTick());
		//?}
		for (Action action : Parkourability.get(player).getList())
		{
			if (!action.isDoing()) { continue; }
			//? if <1.20.4 {
			/*if (timeline.moves.getOrDefault(getName(action), new TreeSet<>()).isEmpty() || timeline.moves.get(getName(action)).last() != tick - 1)
			{
				if (tick != 0 && !(action instanceof WallJump)) // an actor starts and ends it in the same packet, only its animation can be compared
				{
					timeline.starts.add(getName(action) + " " + getStartData(player, action));
					timeline.startTicks.add(minecraft.getSingleplayerServer().getTickCount());
				}
				if (player == actor) { at(ticks + 4, () -> photograph(getName(action) + " start")); }
			}
			*///?}
			if (getName(action).equals("HorizontalWallRun") && action.getDoingTick() == 5) { timeline.bodyYaw = (Float)getField(action, "bodyYaw"); }
			timeline.moves.computeIfAbsent(getName(action), (name) -> new TreeSet<>()).add(tick);
			if (action.getDoingTick() == 16 && (STANDING_STILL.contains(getName(action)) || getName(action).equals("RideZipline")))
			{
				// other players only see the position the server knows
				timeline.positions.put(getName(action), player == actor ? player.position() : minecraft.getSingleplayerServer().getPlayerList().getPlayers().get(0).position());
				if (getName(action).equals("RideZipline")) { photograph("on rope"); }
				if (player != actor) { System.out.println("MT: " + getName(action) + " at " + player.position() + ", on the server " + timeline.positions.get(getName(action))); }
			}
			if (action.getDoingTick() == 4 && player == actor) { photograph(getName(action)); }
		}
		getAnimations(player).forEach((name) -> timeline.animations.computeIfAbsent(name, (n) -> new TreeSet<>()).add(tick));

		if (follow)
		{
			// diagonally behind, so walls are visible too
			Vec3 pos = player.position().add(-2.2, 1.2, -2.6);
			minecraft.player.moveTo(pos.x, pos.y, pos.z, -40.0f, 20.0f);
			minecraft.player.setDeltaMovement(Vec3.ZERO);
			minecraft.options.setCameraType(CameraType.FIRST_PERSON);
		}
	}

	//? if >=1.20.4 {
	@SubscribeEvent public static void onStart(ParCoolActionEvent.StartEvent event)
	{
		if (observed == null || !event.getPlayer().level().isClientSide()) { return; }
		if ((event.getPlayer() == minecraft.player) != observed.contains("player")) { return; }
		Timeline timeline = timelines.computeIfAbsent(observed, (name) -> new Timeline());
		timeline.starts.add(getName(event.getAction()) + " " + getStartData((AbstractClientPlayer)event.getPlayer(), event.getAction()));
		timeline.startTicks.add(minecraft.getSingleplayerServer().getTickCount());
		if (event.getPlayer() != minecraft.player)
		{
			String name = getName(event.getAction()) + " start";
			at(ticks + 4, () -> photograph(name));
		}
	}

	//?}
	private static void check()
	{
		Timeline player = timelines.get("player");
		System.out.println("MT: recorded ticks " + player.length + ", moves " + count(player.moves) + ", starts " + player.starts);
		System.out.println("MT: recorded animations " + count(player.animations));
		//? if >=1.20.4 {
		for (String move : new String[] {"FastRun", "Crawl", "Slide", "Dodge", "ChargeJump", "Vault", "HorizontalWallRun", "ClingToCliff", "ClimbUp", "WallSlide", "WallJump",
				"BreakfallReady", "Roll", "Tap", "Dive", "SkyDive", "HangDown", "JumpFromBar", "VerticalWallRun", "CatLeap", "FastSwim", "QuickTurn", "Flipping"})
		//?} elif <1.20.4 {
		/*for (String move : new String[] {"FastRun", "Crawl", "Slide", "Dodge", "Vault", "HorizontalWallRun", "ClingToCliff", "ClimbUp", "WallSlide",
				"BreakfallReady", "Roll", "Tap", "Dive", "SkyDive", "HangDown", "JumpFromBar", "VerticalWallRun", "CatLeap", "QuickTurn", "Flipping"})
		*///?}
		{
			check(player.starts.stream().anyMatch((s) -> s.startsWith(move + " ")), "player should do " + move);
		}
		//? if >=1.20.4 {
		check(player.charge >= 9, "player should charge a jump");
		//?}

		//? if <1.20.4 {
		/*check(player.moves.containsKey("WallJump"), "player should do WallJump");
		*///?}
		for (String name : new String[] {"actor, pass 1", "actor, pass 2", "rotation 90", "mirror x"})
		{
			Timeline actor = timelines.get(name);
			if (actor == null) { check(false, "no " + name); continue; }
			boolean transformed = !name.startsWith("actor");
			List<String> expected = getStarts(player, transformed), seen = getStarts(actor, transformed);
			check(expected.equals(seen), name + ": started moves should be the same with the same data, player " + expected + ", actor " + seen);
			float expectedYaw = switch (name) { case "rotation 90" -> player.bodyYaw + 90.0f; case "mirror x" -> -player.bodyYaw; default -> player.bodyYaw; };
			float yawDifference = Math.abs(Mth.wrapDegrees(actor.bodyYaw - expectedYaw));
			//? if >=1.20.4 {
			System.out.println("MT: " + name + ": jump charged for " + actor.charge + " ticks, player " + player.charge + ", yaw at the wall " + actor.bodyYaw + ", player " + player.bodyYaw);
			check(Math.abs(actor.charge - player.charge) <= 1, name + ": jump should be charged for the same time");
			//?} elif <1.20.4 {
			/*System.out.println("MT: " + name + ": yaw at the wall " + actor.bodyYaw + ", player " + player.bodyYaw);
			*///?}
			check(yawDifference < 5.0f, name + ": body should be turned to the wall");
			if (transformed) { System.out.println("MT: " + name + " starts " + actor.starts); }
			if (expected.size() != seen.size() || seen.isEmpty()) { continue; }

			int offset = actor.startTicks.get(0) - player.startTicks.get(0), maxDifference = 0;
			for (int i = 0; i < seen.size(); i++)
			{
				maxDifference = Math.max(maxDifference, Math.abs(actor.startTicks.get(i) - player.startTicks.get(i) - offset));
			}
			if (!transformed)
			{
				Map<String, String> distances = new TreeMap<>();
				player.positions.forEach((move, pos) ->
				{
					double distance = pos.distanceTo(actor.positions.getOrDefault(move, Vec3.ZERO));
					distances.put(move, String.format("%.2f", distance));
					check(distance < (move.equals("RideZipline") ? 1.5 : 0.1), name + ": should be at the same place for " + move + ", player " + pos + ", actor " + actor.positions.get(move));
				});
				System.out.println("MT: " + name + ": distances to the player " + distances);
			}
			int differentMoves = compare(name, player, player.moves, actor, actor.moves, 2, 0);
			// the animation of running is visible for a moment if another one ends a tick earlier
			int differentAnimations = compare(name, player, player.animations, actor, actor.animations, 3, 3);
			System.out.println("MT: " + name + ": " + seen.size() + " starts, up to " + maxDifference + " ticks off, durations up to " + differentMoves
					+ " ticks different, of animations " + differentAnimations);
			check(maxDifference <= 3, name + ": moves should start at the same time");
		}

		for (String name : new String[] {"hanging player", "hanging actor", "late viewer"})
		{
			Timeline timeline = timelines.get(name);
			if (timeline == null) { check(false, "no " + name); continue; }
			System.out.println("MT: " + name + ": ticks " + timeline.length + ", moves " + count(timeline.moves) + ", animations " + count(timeline.animations)
					+ ", first " + timeline.moves.getOrDefault("ClingToCliff", new TreeSet<>(Set.of(-1))).first() + ", starts " + timeline.starts);
			int hanging = timeline.moves.getOrDefault("ClingToCliff", new TreeSet<>()).size();
			check(timeline.length > 30 && hanging >= timeline.length - 4, name + " should hang all the time");
			check(timeline.animations.getOrDefault("ClingToCliffAnimator", new TreeSet<>()).size() >= hanging - 4, name + " should have the animation all the time");
		}
		check(!ownMoves, "the viewer shouldn't do any moves");
		finish(failed ? "FAILED" : "test passed");
	}

	/** Data without the name is different for other places. */
	private static List<String> getStarts(Timeline timeline, boolean withoutData)
	{
		return timeline.starts.stream().map((s) -> withoutData ? s.split(" ")[0] : s).toList();
	}

	private record Duration(int ticks, int skipped)
	{
		private Duration join(Duration next)
		{
			return new Duration(ticks + next.ticks, skipped + next.skipped);
		}
	}

	/** Compares how often and how long everything was seen. Returns the biggest difference of a duration. */
	private static int compare(String name, Timeline player, Map<String, TreeSet<Integer>> expected, Timeline actor, Map<String, TreeSet<Integer>> seen, int tolerance, int ignored)
	{
		int maxDifference = 0;
		Set<String> keys = new TreeSet<>(expected.keySet());
		keys.addAll(seen.keySet());
		keys.remove("WallJump"); // starts and ends in the same packet
		for (String key : keys)
		{
			List<Duration> first = getDurations(player, expected.getOrDefault(key, new TreeSet<>())), second = getDurations(actor, seen.getOrDefault(key, new TreeSet<>()));
			removeUnmatched(first, second, tolerance, ignored);
			boolean success = first.size() == second.size();
			for (int i = 0; i < first.size() && success; i++)
			{
				int difference = Math.abs(first.get(i).ticks - second.get(i).ticks), skipped = first.get(i).skipped + second.get(i).skipped;
				success = difference <= tolerance + skipped;
				if (skipped == 0) { maxDifference = Math.max(maxDifference, difference); }
				else { System.out.println("MT: " + name + ": game stuttered at " + key + ", player " + first.get(i) + ", actor " + second.get(i)); }
			}
			check(success, name + ": " + key + " should last equally long, player " + first + ", actor " + second);
		}
		return maxDifference;
	}

	/** Removes durations up to the ignored length that only one of them has, and joins the ones where only one of them stopped for a tick. Starts are compared separately. */
	private static void removeUnmatched(List<Duration> first, List<Duration> second, int tolerance, int ignored)
	{
		for (int i = 0; i < Math.max(first.size(), second.size()); i++)
		{
			Duration a = i < first.size() ? first.get(i) : null, b = i < second.size() ? second.get(i) : null;
			if (a != null && b != null && Math.abs(a.ticks - b.ticks) <= tolerance + a.skipped + b.skipped) { continue; }
			if (a != null && a.ticks <= ignored) { first.remove(i--); }
			else if (b != null && b.ticks <= ignored) { second.remove(i--); }
			else if (a != null && b != null && a.ticks < b.ticks && i + 1 < first.size()) { first.set(i, a.join(first.remove(i + 1))); i--; }
			else if (a != null && b != null && b.ticks < a.ticks && i + 1 < second.size()) { second.set(i, b.join(second.remove(i + 1))); i--; }
		}
	}

	/** In ticks of the server, because the client skips some if it stutters. In this case it can't be compared exactly. */
	private static List<Duration> getDurations(Timeline timeline, TreeSet<Integer> ticks)
	{
		List<Duration> durations = new ArrayList<>();
		List<Integer> serverTicks = timeline.serverTicks;
		int start = 0;
		for (int tick : ticks)
		{
			if (!ticks.contains(tick - 1)) { start = tick; }
			if (ticks.contains(tick + 1)) { continue; }

			int skipped = 0;
			for (int i = Math.max(start, 1); i <= Math.min(tick + 1, serverTicks.size() - 1); i++)
			{
				int step = serverTicks.get(i) - serverTicks.get(i - 1);
				if (step > 1) { skipped += step - 1; }
			}
			durations.add(new Duration(serverTicks.get(tick) - serverTicks.get(start) + 1, skipped));
		}
		return durations;
	}

	private static Map<String, Integer> count(Map<String, TreeSet<Integer>> map)
	{
		Map<String, Integer> counts = new TreeMap<>();
		map.forEach((name, set) -> counts.put(name, set.size()));
		return counts;
	}

	private static List<String> getAnimations(AbstractClientPlayer player)
	{
		Object animator = getField(Animation.get(player), "animator");
		return animator != null ? List.of(animator.getClass().getSimpleName()) : List.of();
	}

	private static String getStartData(AbstractClientPlayer player, Action action)
	{
		List<String> values = new ArrayList<>();
		addFields(values, action, (field) -> START_DATA.contains(field.getName()));
		if (getField(Animation.get(player), "animator") instanceof Animator animator)
		{
			values.add(animator.getClass().getSimpleName());
			addFields(values, animator, (field) -> field.getType().isEnum()); // sides and directions
		}
		return String.join(",", values);
	}

	private static void addFields(List<String> values, Object object, Predicate<Field> filter)
	{
		for (Field field : object.getClass().getDeclaredFields())
		{
			if (Modifier.isStatic(field.getModifiers()) || !filter.test(field)) { continue; }
			Object value = getField(object, field.getName());
			if (value instanceof Vec3 vec) { value = String.format("(%.3f %.3f %.3f)", vec.x + 0.0, vec.y + 0.0, vec.z + 0.0).replace("-0.000", "0.000"); }
			values.add(field.getName() + "=" + value);
		}
	}

	private static Object getField(Object object, String name)
	{
		try
		{
			Field field = object.getClass().getDeclaredField(name);
			field.setAccessible(true);
			return field.get(object);
		}
		catch (ReflectiveOperationException e) { throw new RuntimeException(e); }
	}

	private static String getName(Action action)
	{
		return action.getClass().getSimpleName();
	}

	private static void photograph(String name)
	{
		if (observed == null || !photographed.add(name)) { return; }
		String file = (observed + " " + name).replaceAll("[ ,]+", "_") + ".png";
		Screenshot.grab(minecraft.gameDirectory, file, minecraft.getMainRenderTarget(), (message) -> {});
	}

	private static void check(boolean condition, String message)
	{
		if (!condition) { failed = true; System.out.println("MT: FAILED " + message); }
	}

	private static void finish(String message)
	{
		if (finished) { return; }
		finished = true;
		System.out.println("MT: " + message);
		System.out.flush();
		if (!message.equals("test passed")) { Runtime.getRuntime().halt(1); }
		minecraft.stop();
	}

	private static void command(String command)
	{
		minecraft.player.connection.sendCommand(command);
	}

	private static void createWorld()
	{
		var settings = new LevelSettings("movetest", GameType.SURVIVAL, false, Difficulty.PEACEFUL, true, new GameRules(), WorldDataConfiguration.DEFAULT);
		minecraft.createWorldOpenFlows().createFreshLevel("movetest" + System.currentTimeMillis(), settings, new WorldOptions(0, false, false),
				//? if >=1.20.4 {
				(registries) -> registries.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(WorldPresets.FLAT).value().createWorldDimensions(), minecraft.screen);
				//?} elif <1.20.4 {
				/*(registries) -> registries.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(WorldPresets.FLAT).value().createWorldDimensions());
				*///?}
	}
}
