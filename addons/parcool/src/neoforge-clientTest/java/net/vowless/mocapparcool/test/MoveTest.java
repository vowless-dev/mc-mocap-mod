package net.vowless.mocapparcool.test;

//? if >=1.21.3 {
import com.alrex.parcool.api.unstable.action.ParCoolActionEvent;
import com.alrex.parcool.client.animation.Animator;
import com.alrex.parcool.client.input.KeyBindings;
import com.alrex.parcool.common.action.Action;
import com.alrex.parcool.common.action.impl.ChargeJump;
import com.alrex.parcool.common.attachment.client.Animation;
import com.alrex.parcool.common.attachment.common.Parkourability;
//?} elif <1.21.3 {
/*import com.alrex.parcool.api.action.Action;
import com.alrex.parcool.api.action.ActionEntry;
import com.alrex.parcool.api.action.ContinuableAction;
import com.alrex.parcool.api.action.ParCoolActionEvent;
import com.alrex.parcool.client.animation.system.PlayerAnimator;
import com.alrex.parcool.client.input.ParCoolKeyBinds;
import com.alrex.parcool.common.Parkourability;
*///?}
import com.alrex.parcool.common.block.zipline.ZiplineHookTileEntity;
//? if >=1.21.3 {
import com.alrex.parcool.common.block.zipline.ZiplineInfo;
//?} elif <1.21.3 {
/*import com.alrex.parcool.common.zipline.ZiplineInfo;
*///?}
import com.alrex.parcool.common.zipline.ZiplineType;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.AccessibilityOnboardingScreen;
//? if >=1.21.3 {
import net.minecraft.client.gui.screens.DisconnectedScreen;
//?}
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.core.BlockPos;
//? if <1.21.3 {
/*import net.minecraft.core.registries.Registries;
*///?}
import net.minecraft.server.level.ServerPlayer;
//? if >=1.21.3 {
import net.minecraft.util.Mth;
import net.minecraft.util.Tuple;
//?}
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
//? if <1.21.3 {
/*import net.vowless.mocapparcool.MoveData;
*///?}

import java.lang.reflect.Field;
//? if >=1.21.3 {
import java.lang.reflect.Modifier;
//?}
import java.util.ArrayList;
import java.util.HashSet;
//? if <1.21.3 {
/*import java.util.HexFormat;
*///?}
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.Consumer;
//? if >=1.21.3 {
import java.util.function.Predicate;
//?}

/** Plays by itself: does moves with real key input while recording, then compares them with the ones players see on the actor. */
@EventBusSubscriber(modid = "mocap_parcool", value = Dist.CLIENT)
public class MoveTest
{
	//? if >=1.21.8 {
	private static Minecraft minecraft;
	private static final Set<String> STANDING_STILL = Set.of("ClingToCliff", "HangDown", "HideInBlock");
	/** Values set by the data of the packet when a move starts. */
	private static final Set<String> START_DATA = Set.of("clingWallDirection", "dodgeDirection", "hidingArea", "hidingPoint", "enterPoint", "lookDirection", "startedFromDiving",
			"wallIsRightward", "runningWallDirection", "runningDirection", "endOffsetFromStart", "slidingVec", "currentAnimation", "wallDirection");
	//?} elif <1.21.3 {
	/*private static final Minecraft minecraft = Minecraft.getInstance();
	private static final Set<String> STANDING_STILL = Set.of("hang_on", "hang_down", "hide_in_block");
	*///?} elif >=1.21.3 && <1.21.8 {
	/*private static final Minecraft minecraft = Minecraft.getInstance();
	private static final Set<String> STANDING_STILL = Set.of("ClingToCliff", "HangDown", "HideInBlock");
	/^* Values set by the data of the packet when a move starts. ^/
	private static final Set<String> START_DATA = Set.of("clingWallDirection", "dodgeDirection", "hidingArea", "hidingPoint", "enterPoint", "lookDirection", "startedFromDiving",
			"wallIsRightward", "runningWallDirection", "runningDirection", "endOffsetFromStart", "slidingVec", "currentAnimation", "wallDirection");
	*///?}
	private static final List<Step> steps = new ArrayList<>();
	private static final Map<KeyMapping, Integer> pressed = new java.util.HashMap<>();
	private static final Map<String, Timeline> timelines = new TreeMap<>();
	private static final Set<String> photographed = new HashSet<>();
	private static int ticks = 0, total = 0, lastTick = 0;
	//? if >=1.21.3 {
	private static boolean finished = false, opened = false, failed = false, follow = false, ownMoves = false, watching = false;
	//?} elif <1.21.3 {
	/*private static boolean finished = false, opened = false, failed = false, follow = false, staminaChanged = false, ownMoves = false, watching = false;
	*///?}
	private static String observed = null;

	private record Step(int tick, Runnable action) {}

	/** What was seen of one player, in ticks since the beginning. */
	private static class Timeline
	{
		private final Map<String, TreeSet<Integer>> moves = new TreeMap<>(), animations = new TreeMap<>();
		private final List<String> starts = new ArrayList<>();
		//? if <1.21.3 {
		/*private final List<Action> newStarts = new ArrayList<>(); // some of their data is only known at the end of the tick
		*///?}
		private final List<Integer> startTicks = new ArrayList<>();
		private final Map<String, Vec3> positions = new TreeMap<>(); // after doing the move for a while
		private final List<Integer> serverTicks = new ArrayList<>();
		private int length = 0;
		//? if >=1.21.3 {
		private int charge = 0; // of the jump
		private float bodyYaw = 0.0f; // 5 ticks after starting to run on the wall
		//?} elif <1.21.3 {
		/*private int turned = 0; // ticks in which the animation really changed the model
		*///?}
	}

	@SubscribeEvent public static void onTickStart(ClientTickEvent.Pre event)
	{
		//? if >=1.21.8 {
		minecraft = Minecraft.getInstance();
		//?}
		if (minecraft.player == null) { return; }
		pressed.entrySet().removeIf((entry) ->
		{
			boolean down = entry.getValue() > ticks;
			entry.getKey().setDown(down);
			return !down;
		});
	}

	@SubscribeEvent public static void onTick(ClientTickEvent.Post event)
	{
		if (++total > 14000) { finish("timeout, screen " + minecraft.screen); }
		if (minecraft.player == null)
		{
			if (minecraft.screen instanceof AccessibilityOnboardingScreen) { minecraft.setScreen(new TitleScreen()); } // on the first start
			//? if >=1.21.3 {
			if (opened && minecraft.screen instanceof DisconnectedScreen) { finish("disconnected"); }
			//?}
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
		//? if >=1.21.3 {
		KeyMapping upKey = minecraft.options.keyUp, downKey = minecraft.options.keyDown, leftKey = minecraft.options.keyLeft, rightKey = minecraft.options.keyRight,
				jumpKey = minecraft.options.keyJump, sneakKey = minecraft.options.keyShift, sprintKey = minecraft.options.keySprint,
				fastKey = KeyBindings.getKeyFastRunning(), crawlKey = KeyBindings.getKeyCrawl(), dodgeKey = KeyBindings.getKeyDodge(),
				clingKey = KeyBindings.getKeyGrabWall(), hangKey = KeyBindings.getKeyHangDown(), slideDownKey = KeyBindings.getKeyWallSlide(),
				breakfallKey = KeyBindings.getKeyBreakfall(), wallRunKey = KeyBindings.getKeyHorizontalWallRun(), wallJumpKey = KeyBindings.getKeyWallJump(),
				ziplineKey = KeyBindings.getKeyRideZipline(), hideKey = KeyBindings.getKeyHideInBlock(), turnKey = KeyBindings.getKeyQuickTurn();
		//?} elif <1.21.3 {
		/*KeyMapping upKey = minecraft.options.keyUp, leftKey = minecraft.options.keyLeft, jumpKey = minecraft.options.keyJump, sneakKey = minecraft.options.keyShift,
				sprintKey = minecraft.options.keySprint, fastKey = ParCoolKeyBinds.FAST_MOVE.key(), crawlKey = ParCoolKeyBinds.CRAWL.key(),
				hangKey = ParCoolKeyBinds.HANG.key(), slideDownKey = ParCoolKeyBinds.SLIDE_DOWN.key(), dodgeKey = ParCoolKeyBinds.DODGE.key(),
				breakfallKey = ParCoolKeyBinds.BREAKFALL.key(), wallRunKey = ParCoolKeyBinds.HORIZONTAL_WALL_RUN.key();
		*///?}

		at(1, () ->
		{
			minecraft.options.pauseOnLostFocus = false;
			minecraft.options.setCameraType(CameraType.THIRD_PERSON_BACK);
			//? if <1.21.3 {
			/*server((player) -> Parkourability.get(player).getCapabilities().setAll(true));
			*///?}
			for (String command : new String[] {
					"gamerule doMobSpawning false", "gamerule doDaylightCycle false", "gamerule fallDamage true", "time set noon", "kill @e[type=!player]", "forceload add -48 -16 112 80",
					//? if >=1.21.3 {
					"mocap settings recording start_instantly true", "effect give @s resistance infinite 3 true", "effect give @s saturation infinite 1 true", "effect give @s parcool:inexhaustible infinite 0 true"}) { command(command); }
					//?} elif <1.21.3 {
					/*"mocap settings recording start_instantly true", "effect give @s resistance infinite 3 true", "effect give @s saturation infinite 1 true"}) { command(command); }
					*///?}
		});
		at(60, () ->
		{
			for (String command : new String[] {
					"fill 17 -60 12 23 -60 12 stone", // vault
					"fill 31 -60 4 31 -54 60 stone", // wall run
					"fill 37 -60 5 43 -58 9 stone", // edge
					"fill 47 -60 5 53 -50 5 stone", // wall jump, slide down
					"fill 57 -60 0 63 -56 3 stone", // platform
					//? if >=1.21.3 {
					"fill 77 -60 0 83 -36 5 stone", // high platform
					//?} elif <1.21.3 {
					/*"fill 77 -60 0 83 -48 5 stone", // high platform
					*///?}
					"fill 87 -58 3 93 -58 3 chain[axis=x]",
					//? if >=1.21.3 {
					"fill -13 -60 7 -7 -52 7 stone", // running up
					//?} elif <1.21.3 {
					/*"fill -10 -60 5 -10 -52 5 oak_fence",
					"fill -23 -51 6 -17 -51 14 stone", // for the grappling hook
					*///?}
					"fill -34 -60 -1 -26 -57 30 glass", "fill -33 -60 0 -27 -57 29 water",
					"fill -40 -60 5 -40 -59 5 hay_block",
					"fill -45 -60 2 -45 -56 2 stone", "setblock -45 -55 2 parcool:wooden_zipline_hook[facing=up]",
					"fill -45 -60 30 -45 -58 30 stone", "setblock -45 -57 30 parcool:wooden_zipline_hook[facing=up]"}) { command(command); }
		});
		at(70, () -> server((player) ->
		{
			ZiplineHookTileEntity from = (ZiplineHookTileEntity)player.level().getBlockEntity(new BlockPos(-45, -55, 2));
			ZiplineHookTileEntity to = (ZiplineHookTileEntity)player.level().getBlockEntity(new BlockPos(-45, -57, 30));
			//? if >=1.21.8 {
			from.connectTo(to, new ZiplineInfo(ZiplineType.STANDARD, 0xFFFFFF));
			//?} elif <1.21.8 {
			/*from.connectTo(to, new ZiplineInfo(ZiplineType.STRAIGHT, 0xFFFFFF));
			*///?}
		}));

		//? if >=1.21.3 {
		int t = place(90, 0.5, -60, 0.5, 0); // not recorded, the game stutters when it does this for the first time
		press(t, 45, upKey, sprintKey, fastKey);
		press(t + 40, 24, crawlKey);
		t += 80;
		int start = t;
		//?} elif <1.21.3 {
		/*int t = 90, start = t;
		*///?}
		at(t, () -> { observed = "player"; command("mocap recording start"); });
		t += 5;
		t = place(t, 0.5, -60, 0.5, 0); // fast running, flip and slide
		press(t, 45, upKey, sprintKey, fastKey);
		//? if >=1.21.3 {
		press(t + 18, 2, jumpKey, leftKey, rightKey);
		press(t + 40, 24, crawlKey);
		//?} elif <1.21.3 {
		/*press(t + 18, 2, jumpKey);
		press(t + 38, 24, crawlKey);
		*///?}
		press(t + 45, 15, upKey);
		t += 75;
		t = place(t, 0.5, -60, 0.5, 0);
		//? if >=1.21.3 {
		press(t, 4, leftKey);
		//?} elif <1.21.3 {
		/*press(t, 3, leftKey);
		*///?}
		press(t + 1, 2, dodgeKey);
		//? if >=1.21.3 {
		press(t + 30, 4, upKey);
		press(t + 31, 2, dodgeKey);
		press(t + 60, 25, sneakKey);
		press(t + 82, 2, jumpKey);
		t += 115;
		t = place(t, 20.5, -60, 0.5, 0); // over the wall
		//?} elif <1.21.3 {
		/*press(t + 25, 3, upKey);
		press(t + 26, 2, dodgeKey);
		press(t + 50, 20, sneakKey);
		press(t + 65, 2, jumpKey);
		t += 95;
		t = place(t, 20.5, -60, 0.5, 0);
		*///?}
		press(t, 45, upKey, sprintKey, fastKey);
		t += 60;
		//? if >=1.21.3 {
		t = place(t, 18.0, -60, 5.5, -30);
		press(t, 35, upKey, sprintKey, fastKey);
		t += 50;
		//?}
		t = place(t, 30.65, -60, 1.5, 0);
		press(t, 45, upKey, sprintKey, fastKey);
		press(t + 14, 2, jumpKey);
		press(t + 15, 28, wallRunKey);
		t += 70;
		t = place(t, 40.5, -60, 4.6, 0);
		press(t, 2, jumpKey);
		//? if >=1.21.3 {
		press(t + 1, 35, clingKey);
		press(t + 9, 5, leftKey);
		//?} elif <1.21.3 {
		/*press(t + 1, 35, hangKey);
		press(t + 12, 8, leftKey);
		*///?}
		press(t + 30, 2, jumpKey);
		t += 60;
		t = place(t, 50.5, -60, 4.65, 90);
		press(t, 2, jumpKey);
		//? if >=1.21.3 {
		press(t + 7, 2, jumpKey, wallJumpKey);
		//?} elif <1.21.3 {
		/*press(t + 7, 2, jumpKey);
		*///?}
		t += 35;
		t = place(t, 50.5, -51, 4.65, 0);
		press(t - 5, 25, slideDownKey);
		t += 35;
		//? if >=1.21.3 {
		t = place(t, 60.5, -55, 2.5, 0); // roll
		//?} elif <1.21.3 {
		/*t = place(t, 60.5, -55, 2.5, 0);
		*///?}
		press(t, 40, upKey);
		press(t + 12, 40, breakfallKey);
		t += 60;
		//? if >=1.21.3 {
		t = place(t, 60.5, -55, 2.5, 0); // tap
		//?} elif <1.21.3 {
		/*t = place(t, 60.5, -55, 2.5, 0);
		*///?}
		press(t, 12, upKey);
		press(t + 12, 40, breakfallKey);
		t += 60;
		//? if >=1.21.3 {
		t = place(t, 80.5, -35, 0.5, 0); // jump down
		//?} elif <1.21.3 {
		/*t = place(t, 80.5, -47, 0.5, 0);
		*///?}
		press(t, 40, upKey, sprintKey, fastKey);
		press(t + 16, 2, jumpKey);
		//? if >=1.21.3 {
		press(t + 38, 2, jumpKey);
		t += 90;
		//?} elif <1.21.3 {
		/*t += 80;
		*///?}
		t = place(t, 90.5, -60, 3.5, 0);
		press(t, 2, jumpKey);
		press(t + 1, 40, hangKey);
		//? if >=1.21.3 {
		press(t + 8, 4, upKey);
		press(t + 30, 2, jumpKey);
		//?} elif <1.21.3 {
		/*press(t + 8, 14, upKey);
		*///?}
		t += 60;
		//? if >=1.21.3 {
		t = place(t, -9.5, -60, 0.5, 0); // up the wall
		at(t - 3, () -> command("tp @s ~ ~ ~ 0 -20"));
		press(t, 40, upKey, sprintKey, fastKey);
		press(t + 15, 20, jumpKey);
		t += 60;
		//?} elif <1.21.3 {
		/*t = place(t, -9.5, -60, 4.5, 0);
		press(t, 35, hangKey);
		press(t, 25, upKey);
		t += 50;
		*///?}
		t = place(t, 0.5, -60, 0.5, 0);
		press(t, 32, upKey, sprintKey, fastKey);
		press(t + 28, 4, sneakKey);
		t += 60;
		//? if <1.21.3 {
		/*t = place(t, 80.5, -47, 0.5, 0);
		press(t, 40, upKey, sprintKey, fastKey);
		press(t + 16, 2, jumpKey);
		press(t + 28, 2, jumpKey);
		t += 80;
		*///?}
		t = place(t, -29.5, -60, 1.5, 0);
		press(t, 40, upKey, sprintKey, fastKey);
		t += 55;
		//? if <1.21.3 {
		/*at(t, () -> command("item replace entity @s weapon.mainhand with parcool:grappling_hook"));
		t = place(t, -19.5, -60, 2.5, 0);
		at(t - 3, () -> command("tp @s ~ ~ ~ 0 -48"));
		press(t, 2, minecraft.options.keyAttack);
		press(t + 45, 2, jumpKey);
		t += 70;
		at(t, () -> command("item replace entity @s weapon.mainhand with air"));
		*///?}
		t = place(t, -39.5, -60, 4.2, 0);
		press(t, 40, sneakKey);
		//? if >=1.21.3 {
		press(t + 5, 30, hideKey);
		//?} elif <1.21.3 {
		/*press(t + 5, 30, ParCoolKeyBinds.HIDE_IN_BLOCK.key());
		*///?}
		t += 60;
		t = place(t, -44.5, -56.3, 6.5, 0);
		//? if >=1.21.3 {
		press(t - 10, 36, ziplineKey);
		//?} elif <1.21.3 {
		/*press(t - 10, 36, hangKey);
		*///?}
		t += 40;
		//? if >=1.21.3 {
		t = place(t, 0.5, -60, 0.5, 0);
		press(t, 2, turnKey);
		t += 20;
		t = place(t, 0.5, -60, 0.5, 0); // flip backwards
		press(t, 4, downKey, leftKey, rightKey);
		//?} elif <1.21.3 {
		/*t = place(t, 60.5, -56.7, -0.35, 0);
		press(t - 10, 36, hangKey);
		press(t + 18, 6, minecraft.options.keyDown);
		press(t + 20, 2, jumpKey);
		t += 50;
		t = place(t, 0.5, -60, 0.5, 0); // flips
		press(t, 3, upKey);
		*///?}
		press(t + 1, 2, jumpKey);
		//? if >=1.21.3 {
		t += 40;
		//?} elif <1.21.3 {
		/*press(t + 25, 3, minecraft.options.keyDown);
		press(t + 26, 2, jumpKey);
		t += 50;
		*///?}
		at(t, () -> { observed = null; command("mocap recording stop"); });
		at(t + 4, () -> command("mocap recording save moves"));
		int movesLength = t - start + 15;

		// this recording begins and ends while hanging
		t = place(t + 20, 40.5, -60, 4.6, 0);
		press(t, 2, jumpKey);
		//? if >=1.21.3 {
		press(t + 1, 130, clingKey);
		//?} elif <1.21.3 {
		/*press(t + 1, 130, hangKey);
		*///?}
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
			//? if >=1.21.3 {
			if (Parkourability.get(minecraft.player).getList().stream().anyMatch(Action::isDoing)) { ownMoves = true; }
			//?} elif <1.21.3 {
			/*var stamina = Parkourability.get(minecraft.player).getStamina();
			if (stamina.value() < stamina.max()) { staminaChanged = true; }
			for (Action action : Parkourability.get(minecraft.player).getActions())
			{
				if (action instanceof ContinuableAction continuableAction && continuableAction.isDoing()) { ownMoves = true; }
			}
			*///?}
		}
		if (observed == null) { return; }

		AbstractClientPlayer player = observed.contains("player") ? minecraft.player : actor;
		if (player == null) { return; }
		Timeline timeline = timelines.computeIfAbsent(observed, (name) -> new Timeline());
		int tick = timeline.length++;
		timeline.serverTicks.add(minecraft.getSingleplayerServer().getTickCount());
		//? if <1.21.3 {
		/*timeline.newStarts.forEach((action) -> timeline.starts.add(getName(action) + " " + HexFormat.of().formatHex(MoveData.read(action))));
		timeline.newStarts.clear();
		*///?}

		//? if >=1.21.3 {
		timeline.charge = Math.max(timeline.charge, Parkourability.get(player).get(ChargeJump.class).getChargingTick());
		for (Action action : Parkourability.get(player).getList())
		//?} elif <1.21.3 {
		/*for (Action action : Parkourability.get(player).getActions())
		*///?}
		{
			//? if >=1.21.3 {
			if (!action.isDoing()) { continue; }
			if (getName(action).equals("HorizontalWallRun") && action.getDoingTick() == 5) { timeline.bodyYaw = (Float)getField(action, "bodyYaw"); }
			//?} elif <1.21.3 {
			/*if (!(action instanceof ContinuableAction continuableAction) || !continuableAction.isDoing()) { continue; }
			*///?}
			timeline.moves.computeIfAbsent(getName(action), (name) -> new TreeSet<>()).add(tick);
			//? if >=1.21.4 {
			if (action.getDoingTick() == 16 && (STANDING_STILL.contains(getName(action)) || getName(action).equals("RideZipline")))
			//?} elif <1.21.3 {
			/*if (continuableAction.getDoingTick() == 16 && STANDING_STILL.contains(getName(action)))
			*///?} elif =1.21.3 {
			/*if (action.getDoingTick() == 16 && STANDING_STILL.contains(getName(action)))
			*///?}
			{
				// other players only see the position the server knows
				timeline.positions.put(getName(action), player == actor ? player.position() : minecraft.getSingleplayerServer().getPlayerList().getPlayers().get(0).position());
				//? if >=1.21.4 {
				if (getName(action).equals("RideZipline")) { photograph("on rope"); }
				//?}
				if (player != actor) { System.out.println("MT: " + getName(action) + " at " + player.position() + ", on the server " + timeline.positions.get(getName(action))); }
			}
			//? if >=1.21.3 {
			if (action.getDoingTick() == 4 && player == actor) { photograph(getName(action)); }
			//?} elif <1.21.3 {
			/*if (continuableAction.getDoingTick() == 5 && player == actor) { photograph(getName(action)); }
			*///?}
		}
		getAnimations(player).forEach((name) -> timeline.animations.computeIfAbsent(name, (n) -> new TreeSet<>()).add(tick));
		//? if <1.21.3 {
		/*if (PlayerAnimator.get(player).getCurrentTransformation() != null) { timeline.turned++; }
		*///?}

		if (follow)
		{
			// diagonally behind, so walls are visible too
			Vec3 pos = player.position().add(-2.2, 1.2, -2.6);
			//? if >=1.21.8 {
			minecraft.player.snapTo(pos.x, pos.y, pos.z, -40.0f, 20.0f);
			//?} elif <1.21.8 {
			/*minecraft.player.moveTo(pos.x, pos.y, pos.z, -40.0f, 20.0f);
			*///?}
			minecraft.player.setDeltaMovement(Vec3.ZERO);
			minecraft.options.setCameraType(CameraType.FIRST_PERSON);
		}
	}

	@SubscribeEvent public static void onStart(ParCoolActionEvent.Start.Post event)
	{
		if (observed == null || !event.getPlayer().level().isClientSide()) { return; }
		if ((event.getPlayer() == minecraft.player) != observed.contains("player")) { return; }
		Timeline timeline = timelines.computeIfAbsent(observed, (name) -> new Timeline());
		//? if >=1.21.3 {
		timeline.starts.add(getName(event.getAction()) + " " + getStartData((AbstractClientPlayer)event.getPlayer(), event.getAction()));
		//?} elif <1.21.3 {
		/*timeline.newStarts.add(event.getAction());
		*///?}
		timeline.startTicks.add(minecraft.getSingleplayerServer().getTickCount());
		//? if >=1.21.3 {
		if (event.getPlayer() != minecraft.player)
		//?} elif <1.21.3 {
		/*if (event.getPlayer() != minecraft.player && !(event.getAction() instanceof ContinuableAction))
		*///?}
		{
			//? if >=1.21.3 {
			String name = getName(event.getAction()) + " start";
			at(ticks + 4, () -> photograph(name));
			//?} elif <1.21.3 {
			/*String name = getName(event.getAction());
			at(ticks + 5, () -> photograph(name));
			*///?}
		}
	}

	private static void check()
	{
		Timeline player = timelines.get("player");
		System.out.println("MT: recorded ticks " + player.length + ", moves " + count(player.moves) + ", starts " + player.starts);
		System.out.println("MT: recorded animations " + count(player.animations));
		//? if >=1.21.3 {
		for (String move : new String[] {"FastRun", "Crawl", "Slide", "Dodge", "ChargeJump", "Vault", "HorizontalWallRun", "ClingToCliff", "ClimbUp", "WallSlide", "WallJump",
				"BreakfallReady", "Roll", "Tap", "Dive", "SkyDive", "HangDown", "JumpFromBar", "VerticalWallRun", "CatLeap", "FastSwim", "HideInBlock", "RideZipline", "QuickTurn", "Flipping"})
		//?} elif <1.21.3 {
		/*for (String move : new String[] {"fast_run", "super_sprint", "crawl", "slide", "dodge", "charge_jump", "vault", "horizontal_wall_run", "hang_on",
				"climb_up", "slide_down", "dive", "hang_down", "pole_climb", "skydive", "fast_swim", "grapple", "hide_in_block", "castaway", "ride_zipline"})
		{
			check(player.moves.containsKey(move), "player should do " + move);
		}
		for (String move : new String[] {"trick_jump", "wall_jump", "breakfall", "long_jump"})
		*///?}
		{
			check(player.starts.stream().anyMatch((s) -> s.startsWith(move + " ")), "player should do " + move);
		}
		//? if >=1.21.3 {
		check(player.charge >= 9, "player should charge a jump");
		//?}

		for (String name : new String[] {"actor, pass 1", "actor, pass 2", "rotation 90", "mirror x"})
		{
			Timeline actor = timelines.get(name);
			if (actor == null) { check(false, "no " + name); continue; }
			boolean transformed = !name.startsWith("actor");
			List<String> expected = getStarts(player, transformed), seen = getStarts(actor, transformed);
			check(expected.equals(seen), name + ": started moves should be the same with the same data, player " + expected + ", actor " + seen);
			//? if >=1.21.3 {
			float expectedYaw = switch (name) { case "rotation 90" -> player.bodyYaw + 90.0f; case "mirror x" -> -player.bodyYaw; default -> player.bodyYaw; };
			float yawDifference = Math.abs(Mth.wrapDegrees(actor.bodyYaw - expectedYaw));
			System.out.println("MT: " + name + ": jump charged for " + actor.charge + " ticks, player " + player.charge + ", yaw at the wall " + actor.bodyYaw + ", player " + player.bodyYaw);
			check(Math.abs(actor.charge - player.charge) <= 1, name + ": jump should be charged for the same time");
			check(yawDifference < 5.0f, name + ": body should be turned to the wall");
			//?}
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
					//? if >=1.21.4 {
					check(distance < (move.equals("RideZipline") ? 1.5 : 0.1), name + ": should be at the same place for " + move + ", player " + pos + ", actor " + actor.positions.get(move));
					//?} elif <1.21.4 {
					/*check(distance < 0.1, name + ": should be at the same place for " + move + ", player " + pos + ", actor " + actor.positions.get(move));
					*///?}
				});
				System.out.println("MT: " + name + ": distances to the player " + distances);
			}
			//? if >=1.21.3 {
			int differentMoves = compare(name, player, player.moves, actor, actor.moves, 2, 0);
			// the animation of running is visible for a moment if another one ends a tick earlier
			int differentAnimations = compare(name, player, player.animations, actor, actor.animations, 3, 3);
			//?} elif <1.21.3 {
			/*int differentMoves = compare(name, player, player.moves, actor, actor.moves, 2);
			int differentAnimations = compare(name, player, player.animations, actor, actor.animations, 3);
			*///?}
			System.out.println("MT: " + name + ": " + seen.size() + " starts, up to " + maxDifference + " ticks off, durations up to " + differentMoves
					//? if >=1.21.3 {
					+ " ticks different, of animations " + differentAnimations);
					//?} elif <1.21.3 {
					/*+ " ticks different, of animations " + differentAnimations + ", model changed in " + actor.turned + " ticks, for the player " + player.turned);
					*///?}
			check(maxDifference <= 3, name + ": moves should start at the same time");
		}

		for (String name : new String[] {"hanging player", "hanging actor", "late viewer"})
		{
			Timeline timeline = timelines.get(name);
			if (timeline == null) { check(false, "no " + name); continue; }
			System.out.println("MT: " + name + ": ticks " + timeline.length + ", moves " + count(timeline.moves) + ", animations " + count(timeline.animations)
					//? if >=1.21.3 {
					+ ", first " + timeline.moves.getOrDefault("ClingToCliff", new TreeSet<>(Set.of(-1))).first() + ", starts " + timeline.starts);
			int hanging = timeline.moves.getOrDefault("ClingToCliff", new TreeSet<>()).size();
					//?} elif <1.21.3 {
					/*+ ", first " + timeline.moves.getOrDefault("hang_on", new TreeSet<>(Set.of(-1))).first() + ", starts " + timeline.starts);
			int hanging = timeline.moves.getOrDefault("hang_on", new TreeSet<>()).size();
					*///?}
			check(timeline.length > 30 && hanging >= timeline.length - 4, name + " should hang all the time");
			//? if >=1.21.3 {
			check(timeline.animations.getOrDefault("ClingToCliffAnimator", new TreeSet<>()).size() >= hanging - 4, name + " should have the animation all the time");
			//?} elif <1.21.3 {
			/*check(timeline.animations.getOrDefault("hang_on", new TreeSet<>()).size() >= hanging - 4, name + " should have the animation all the time");
			*///?}
		}
		//? if <1.21.3 {
		/*check(!staminaChanged, "stamina of the viewer shouldn't change");
		*///?}
		check(!ownMoves, "the viewer shouldn't do any moves");
		finish(failed ? "FAILED" : "test passed");
	}

	//? if >=1.21.3 {
	/** Data without the name is different for other places. */
	private static List<String> getStarts(Timeline timeline, boolean withoutData)
	//?} elif <1.21.3 {
	/*/^* Data of some moves changes every tick, so it's different if the game stuttered. ^/
	private static List<String> getStarts(Timeline timeline, boolean withoutData)
	*///?}
	{
		//? if >=1.21.3 {
		return timeline.starts.stream().map((s) -> withoutData ? s.split(" ")[0] : s).toList();
		//?} elif <1.21.3 {
		/*return timeline.starts.stream().map((s) -> withoutData || s.startsWith("skydive") || s.startsWith("ride_zipline") || s.startsWith("grapple")
				|| s.startsWith("hang_down") ? s.split(" ")[0] : s).toList();
		*///?}
	}

	//? if >=1.21.3 {
	private record Duration(int ticks, int skipped)
	{
		private Duration join(Duration next)
		{
			return new Duration(ticks + next.ticks, skipped + next.skipped);
		}
	}
	//?} elif <1.21.3 {
	/*private record Duration(int ticks, int skipped) {}
	*///?}

	/** Compares how often and how long everything was seen. Returns the biggest difference of a duration. */
	//? if >=1.21.3 {
	private static int compare(String name, Timeline player, Map<String, TreeSet<Integer>> expected, Timeline actor, Map<String, TreeSet<Integer>> seen, int tolerance, int ignored)
	//?} elif <1.21.3 {
	/*private static int compare(String name, Timeline player, Map<String, TreeSet<Integer>> expected, Timeline actor, Map<String, TreeSet<Integer>> seen, int tolerance)
	*///?}
	{
		int maxDifference = 0;
		Set<String> keys = new TreeSet<>(expected.keySet());
		keys.addAll(seen.keySet());
		//? if >=1.21.3 {
		keys.remove("WallJump"); // starts and ends in the same packet
		//?}
		for (String key : keys)
		{
			//? if >=1.21.3 {
			List<Duration> first = getDurations(player, expected.getOrDefault(key, new TreeSet<>())), second = getDurations(actor, seen.getOrDefault(key, new TreeSet<>()));
			removeUnmatched(first, second, tolerance, ignored);
			//?} elif <1.21.3 {
			/*List<Duration> first = getDurations(player, expected.getOrDefault(key, new TreeSet<>()));
			List<Duration> second = getDurations(actor, seen.getOrDefault(key, new TreeSet<>()));
			*///?}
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
	//? if >=1.21.3 {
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
	//?}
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
				//? if >=1.21.3 {
				if (step > 1) { skipped += step - 1; }
				//?} elif <1.21.3 {
				/*if (step > 2) { skipped += step - 1; }
				*///?}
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
		//? if >=1.21.3 {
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
			if (value instanceof Tuple<?, ?> tuple) { value = tuple.getA() + "-" + tuple.getB(); }
			if (value instanceof Vec3 vec) { value = String.format("(%.3f %.3f %.3f)", vec.x + 0.0, vec.y + 0.0, vec.z + 0.0).replace("-0.000", "0.000"); }
			values.add(field.getName() + "=" + value);
		}
	}

	private static Object getField(Object object, String name)
	{
		//?}
		try
		{
			//? if >=1.21.3 {
			Field field = object.getClass().getDeclaredField(name);
			field.setAccessible(true);
			return field.get(object);
			//?} elif <1.21.3 {
			/*List<String> names = new ArrayList<>();
			for (Object working : (List<?>)getField(getField(PlayerAnimator.get(player), "animationProcessor"), "animators"))
			{
				names.add(getField(getField(working, "registration"), "location").toString().replace("parcool:", ""));
			}
			return names;
			*///?}
		}
		catch (ReflectiveOperationException e) { throw new RuntimeException(e); }
	}

	//? if <1.21.3 {
	/*private static Object getField(Object object, String name) throws ReflectiveOperationException
	{
		Field field = object.getClass().getDeclaredField(name);
		field.setAccessible(true);
		return field.get(object);
	}

	*///?}
	private static String getName(Action action)
	{
		//? if >=1.21.3 {
		return action.getClass().getSimpleName();
		//?} elif <1.21.3 {
		/*ActionEntry<?> entry = action.getEntry();
		return entry.id().getPath();
		*///?}
	}

	private static void photograph(String name)
	{
		if (observed == null || !photographed.add(name)) { return; }
		String file = (observed + " " + name).replaceAll("[ ,]+", "_") + ".png";
		//? if >=1.21.8 {
		Screenshot.grab(minecraft.gameDirectory, file, minecraft.getMainRenderTarget(), 1, (message) -> {});
		//?} elif <1.21.8 {
		/*Screenshot.grab(minecraft.gameDirectory, file, minecraft.getMainRenderTarget(), (message) -> {});
		*///?}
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

	private static void server(Consumer<ServerPlayer> action)
	{
		var server = minecraft.getSingleplayerServer();
		server.execute(() -> action.accept(server.getPlayerList().getPlayers().get(0)));
	}

	private static void createWorld()
	{
		//? if >=1.21.3 {
		var settings = new LevelSettings("movetest", GameType.SURVIVAL, false, Difficulty.PEACEFUL, true, new GameRules(WorldDataConfiguration.DEFAULT.enabledFeatures()), WorldDataConfiguration.DEFAULT);
		//?} elif <1.21.3 {
		/*var settings = new LevelSettings("movetest", GameType.SURVIVAL, false, Difficulty.PEACEFUL, true, new GameRules(), WorldDataConfiguration.DEFAULT);
		*///?}
		minecraft.createWorldOpenFlows().createFreshLevel("movetest" + System.currentTimeMillis(), settings, new WorldOptions(0, false, false),
				//? if >=1.21.3 {
				WorldPresets::createFlatWorldDimensions, minecraft.screen);
				//?} elif <1.21.3 {
				/*(registries) -> registries.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(WorldPresets.FLAT).value().createWorldDimensions(), minecraft.screen);
				*///?}
	}
}
