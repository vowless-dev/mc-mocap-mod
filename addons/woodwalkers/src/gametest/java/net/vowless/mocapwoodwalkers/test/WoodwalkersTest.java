package net.vowless.mocapwoodwalkers.test;

//? if >=26.1 {
import dev.tocraft.craftedcore.platform.PlatformData;
import dev.tocraft.walkers.api.PlayerAbilities;
import dev.tocraft.walkers.api.PlayerShape;
import dev.tocraft.walkers.api.variant.ShapeType;
//?} elif =1.21.8 {
/*import dev.tocraft.craftedcore.platform.PlatformData;
import dev.tocraft.remorphed.screen.RemorphedMenu;
import dev.tocraft.walkers.api.PlayerAbilities;
import dev.tocraft.walkers.api.PlayerShape;
import dev.tocraft.walkers.api.variant.ShapeType;
*///?}
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEventListener;
import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
//? if >=1.21.8 {
import net.minecraft.util.ProblemReporter;
//?}
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
//? if >=26.2 {
import net.minecraft.world.entity.EntityTypes;
//?}
import net.minecraft.world.entity.LivingEntity;
//? if >=26.2 {
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.monster.cubemob.Slime;
//?} elif <1.21.5 {
/*import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.monster.Slime;
*///?} elif >=1.21.5 && <26.2 {
/*import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.monster.Slime;
*///?}
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.player.Player;
//? if >=26.1 {
import net.minecraft.world.entity.projectile.hurtingprojectile.SmallFireball;
import net.minecraft.world.level.storage.TagValueOutput;
//?} elif <1.21.8 {
/*import net.minecraft.world.entity.projectile.SmallFireball;
*///?} elif =1.21.8 {
/*import net.minecraft.world.entity.projectile.SmallFireball;
import net.minecraft.world.level.storage.TagValueOutput;
*///?}
import net.vowless.mocapwoodwalkers.test.harness.ClientGameTestContext;
import net.vowless.mocapwoodwalkers.test.harness.FabricClientGameTest;
import net.vowless.mocapwoodwalkers.test.harness.TestSingleplayerContext;
//? if <1.21.8 {
/*import tocraft.craftedcore.platform.PlatformData;
import tocraft.walkers.api.PlayerAbilities;
import tocraft.walkers.api.PlayerShape;
import tocraft.walkers.api.variant.ShapeType;
*///?}

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Morphs the player while recording and compares every tick of the actor with it, on the server and on the client. */
public class WoodwalkersTest implements FabricClientGameTest
{
	private static final boolean REMORPHED = PlatformData.isModLoaded("remorphed");
	private static final Map<String, Integer> SOUNDS = new ConcurrentHashMap<>();
	private static final List<String> TIMELINE = new ArrayList<>();
	private static boolean watchActor = false;
	private static boolean watching = false;

	@Override public void runTest(ClientGameTestContext ctx)
	{
		System.out.println("MORPH: Remorphed installed: " + REMORPHED);
		ctx.runOnClient((minecraft) ->
		{
			minecraft.options.pauseOnLostFocus = false;
			minecraft.getSoundManager().addListener(new SoundEventListener()
			{
				//? if >=1.20.4 {
				@Override public void onPlaySound(SoundInstance sound, WeighedSoundEvents events, float range)
				//?} elif <1.20.4 {
				/*@Override public void onPlaySound(SoundInstance sound, WeighedSoundEvents events)
				*///?}
				{
					//? if >=26.1 {
					SOUNDS.merge(sound.getIdentifier().getPath(), 1, Integer::sum);
					//?} elif <26.1 {
					/*SOUNDS.merge(sound.getLocation().getPath(), 1, Integer::sum);
					*///?}
				}
			});
		});

		try (TestSingleplayerContext world = ctx.worldBuilder().adjustSettings((state) -> state.setAllowCommands(true)).create())
		{
			//? if =1.21.8 {
			/*if (REMORPHED) { closeRemorphedMenu(ctx); }
			*///?}
			ctx.waitTicks(100);
			command(ctx, world, "gamemode creative");
			command(ctx, world, "time set noon");
			//? if >=26.1 {
			command(ctx, world, "gamerule spawn_mobs false");
			for (int i = 0; i < 4; i++) // slimes split when they die
			{
				command(ctx, world, "kill @e[type=!player]");
				ctx.waitTicks(25);
			}
			//?} elif <1.20.2 || =1.21.1 {
			/*command(ctx, world, "gamerule doMobSpawning false");
			command(ctx, world, "kill @e[type=!player]");
			*///?} elif (>=1.20.2 && <1.21.1) || (>=1.21.3 && <26.1) {
			/*command(ctx, world, "gamerule doMobSpawning false");
			for (int i = 0; i < 4; i++) // slimes split when they die
			{
				command(ctx, world, "kill @e[type=!player]");
				ctx.waitTicks(25);
			}
			*///?}
			command(ctx, world, "mocap settings recording start_instantly true");

			List<String> morphs = recordMorphs(ctx, world);
			List<String> warden = recordWarden(ctx, world);
			recordWolfAndBlaze(ctx, world);
			String savedData = playerData(world);
			for (int i = 0; i < 2; i++)
			{
				playMorphs(ctx, world, morphs);
				playWarden(ctx, world, warden);
				playWolfAndBlaze(ctx, world);
			}
			playTwice(ctx, world);
			check(savedData.equals(playerData(world)), "data of the real player shouldn't change");
		}
		System.out.println("MORPH: test passed");
	}

	//? if =1.21.8 {
	/*/^* Remorphed opens its menu by itself after joining. Singleplayer is paused while it's open, so this can't wait for ticks. ^/
	private static void closeRemorphedMenu(ClientGameTestContext ctx)
	{
		for (int i = 0; i < 600; i++)
		{
			if (ctx.computeOnClient((minecraft) -> minecraft.screen instanceof RemorphedMenu))
			{
				ctx.setScreen(() -> null);
				return;
			}
			try { Thread.sleep(50); }
			catch (InterruptedException e) { throw new RuntimeException(e); }
		}
		throw new AssertionError("MORPH FAILED: menu of Remorphed didn't open");
	}

	*///?}
	private static List<String> recordMorphs(ClientGameTestContext ctx, TestSingleplayerContext world)
	{
		command(ctx, world, "mocap recording start");
		startWatching(world, false);
		ctx.waitTicks(60);
		//? if >=26.2 {
		morphByPlayer(ctx, world, EntityTypes.SPIDER);
		//?} elif <26.2 {
		/*morphByPlayer(ctx, world, EntityType.SPIDER);
		*///?}
		ctx.waitTicks(60);
		command(ctx, world, "walkers switchShape @s minecraft:sheep {Color:3b}");
		ctx.waitTicks(60);
		command(ctx, world, "walkers switchShape @s minecraft:sheep {Color:3b,Age:-24000}");
		ctx.waitTicks(60);
		command(ctx, world, "walkers switchShape @s minecraft:slime {Size:3}");
		ctx.waitTicks(400);
		command(ctx, world, "walkers switchShape @s normal");
		ctx.waitTicks(60);
		List<String> timeline = stopWatching(world);
		command(ctx, world, "mocap recording stop");
		command(ctx, world, "mocap recording save morphs");
		System.out.println("MORPH: recorded " + summary(timeline));
		check(changes(timeline).size() == 6, "player should morph 5 times");
		return timeline;
	}

	private static List<String> recordWarden(ClientGameTestContext ctx, TestSingleplayerContext world)
	{
		command(ctx, world, "walkers switchShape @s minecraft:warden");
		ctx.waitTicks(20);
		SOUNDS.clear();
		command(ctx, world, "mocap recording start");
		startWatching(world, false);
		ctx.waitTicks(20);
		world.getServer().runOnServer((server) -> PlayerAbilities.useAbility(player(server)));
		ctx.waitTicks(60);
		List<String> timeline = stopWatching(world);
		command(ctx, world, "mocap recording stop");
		command(ctx, world, "mocap recording save warden");
		command(ctx, world, "walkers switchShape @s normal");
		ctx.waitTicks(5);
		System.out.println("MORPH: recorded " + summary(timeline) + ", sounds " + SOUNDS);
		return timeline;
	}

	private static void playMorphs(ClientGameTestContext ctx, TestSingleplayerContext world, List<String> recorded)
	{
		command(ctx, world, "execute positioned ~ ~ ~4 run mocap playback start_at morphs ~ ~ ~");
		startWatching(world, true);
		compareSizes(ctx, world, "player", 0.6f, 1.8f);
		waitForShape(ctx, world, "spider");
		compareSizes(ctx, world, "spider", 1.4f, 0.9f);
		ctx.takeScreenshot("spider");
		waitForShape(ctx, world, "sheep");
		compareSizes(ctx, world, "sheep", 0.9f, 1.3f);
		check(ctx.computeOnClient((minecraft) -> shape(minecraft.level) instanceof Sheep sheep && sheep.getColor().getId() == 3), "client should see a light blue sheep");
		ctx.takeScreenshot("sheep");
		ctx.waitFor((minecraft) -> shape(minecraft.level) instanceof AgeableMob mob && mob.isBaby(), 400);
		compareSizes(ctx, world, "baby sheep", 0.45f, 0.65f);
		ctx.takeScreenshot("baby_sheep");
		waitForShape(ctx, world, "slime");
		check(ctx.computeOnClient((minecraft) -> shape(minecraft.level) instanceof Slime slime && slime.getSize() == 4), "client should see a slime with size 4");
		compareSizes(ctx, world, "slime", 2.08f, 2.08f);
		ctx.takeScreenshot("slime");
		checkLateViewer(ctx, world, 2.08f, 2.08f);
		command(ctx, world, "mocap playback stop_all");
		ctx.waitTicks(3);

		// without interruptions, to compare ticks
		command(ctx, world, "execute positioned ~ ~ ~4 run mocap playback start_at morphs ~ ~ ~");
		startWatching(world, true);
		waitForShape(ctx, world, "slime");
		waitForShape(ctx, world, "none");
		compareSizes(ctx, world, "player at the end", 0.6f, 1.8f);
		List<String> played = stopWatching(world);
		command(ctx, world, "mocap playback stop_all");
		ctx.waitTicks(3);
		compareTimelines(recorded, played);
	}

	private static void playWarden(ClientGameTestContext ctx, TestSingleplayerContext world, List<String> recorded)
	{
		SOUNDS.clear();
		command(ctx, world, "execute positioned ~ ~ ~4 run mocap playback start_at warden ~ ~ ~");
		startWatching(world, true);
		ctx.waitTicks(3);
		check(ctx.computeOnClient((minecraft) -> shape(minecraft.level) instanceof Warden), "client should see a warden from the beginning");
		compareSizes(ctx, world, "warden", 0.9f, 2.9f);
		ctx.waitFor((minecraft) -> shape(minecraft.level) instanceof Warden warden && warden.sonicBoomAnimationState.isStarted(), 60);
		ctx.waitTicks(25);
		ctx.takeScreenshot("warden");
		ctx.waitTicks(20);
		List<String> played = stopWatching(world);
		System.out.println("MORPH: warden actor " + summary(played) + ", sounds " + SOUNDS);
		check(SOUNDS.getOrDefault("entity.warden.sonic_charge", 0) == 1, "client should hear the charge of the actor once");
		check(SOUNDS.getOrDefault("entity.warden.sonic_boom", 0) == 1, "client should hear the boom of the actor once");
		check(changes(played).size() == 1, "actor should be a warden all the time: " + summary(played));
		command(ctx, world, "mocap playback stop_all");
		ctx.waitTicks(3);
	}

	/** Sitting and walking wolf, and a blaze that shoots. */
	private static void recordWolfAndBlaze(ClientGameTestContext ctx, TestSingleplayerContext world)
	{
		command(ctx, world, "walkers switchShape @s minecraft:wolf");
		ctx.waitTicks(20);
		command(ctx, world, "mocap recording start");
		ctx.waitTicks(20);
		ctx.runOnClient((minecraft) -> minecraft.options.keyShift.setDown(true));
		ctx.waitTicks(60);
		ctx.runOnClient((minecraft) -> minecraft.options.keyShift.setDown(false));
		ctx.waitTicks(20);
		ctx.runOnClient((minecraft) -> minecraft.options.keyRight.setDown(true));
		ctx.waitTicks(20);
		ctx.runOnClient((minecraft) -> minecraft.options.keyRight.setDown(false));
		ctx.waitTicks(20);
		command(ctx, world, "walkers switchShape @s minecraft:blaze");
		ctx.waitTicks(40);
		world.getServer().runOnServer((server) -> PlayerAbilities.setCooldown(player(server), 0));
		world.getServer().runOnServer((server) -> PlayerAbilities.useAbility(player(server)));
		ctx.waitTicks(40);
		command(ctx, world, "mocap recording stop");
		command(ctx, world, "mocap recording save blaze");
		command(ctx, world, "walkers switchShape @s normal");
		command(ctx, world, "kill @e[type=small_fireball]");
		ctx.waitTicks(5);
	}

	private static void playWolfAndBlaze(ClientGameTestContext ctx, TestSingleplayerContext world)
	{
		SOUNDS.clear();
		command(ctx, world, "execute positioned ~ ~ ~4 run mocap playback start_at blaze ~ ~ ~");
		ctx.waitFor((minecraft) -> shape(minecraft.level) instanceof Wolf wolf && wolf.isInSittingPose(), 200);
		ctx.waitTicks(5);
		ctx.takeScreenshot("wolf_sitting");
		ctx.waitFor((minecraft) -> shape(minecraft.level) instanceof Wolf wolf && !wolf.isInSittingPose(), 200);
		waitForShape(ctx, world, "blaze");
		int steps = SOUNDS.getOrDefault("entity.wolf.step", 0);
		ctx.waitFor((minecraft) -> !minecraft.level.getEntitiesOfClass(SmallFireball.class, minecraft.player.getBoundingBox().inflate(50.0)).isEmpty(), 200);
		ctx.waitTicks(5);
		System.out.println("MORPH: wolf sits and stands up, blaze shoots, sounds " + SOUNDS);
		check(steps > 0, "client should hear steps of a wolf");
		check(SOUNDS.getOrDefault("entity.blaze.shoot", 0) == 1, "client should hear the blaze shoot once");
		command(ctx, world, "mocap playback stop_all");
		command(ctx, world, "kill @e[type=small_fireball]");
		ctx.waitTicks(3);
	}

	/** Two actors in different states at the same time. */
	private static void playTwice(ClientGameTestContext ctx, TestSingleplayerContext world)
	{
		command(ctx, world, "execute positioned ~-3 ~ ~5 run mocap playback start_at morphs ~ ~ ~");
		waitForShape(ctx, world, "sheep");
		command(ctx, world, "execute positioned ~3 ~ ~5 run mocap playback start_at morphs ~ ~ ~");
		ctx.waitTicks(8);
		List<String> shapes = ctx.computeOnClient((minecraft) -> minecraft.level.players().stream().filter((p) -> p != minecraft.player)
				.map((p) -> name(PlayerShape.getCurrentShape(p))).sorted().toList());
		System.out.println("MORPH: two actors " + shapes);
		check(shapes.equals(List.of("none", "sheep")), "second actor should start without a morph");
		command(ctx, world, "mocap playback stop_all");
		ctx.waitTicks(3);
	}

	/** The player goes away and comes back while the actor is morphed. */
	private static void checkLateViewer(ClientGameTestContext ctx, TestSingleplayerContext world, float width, float height)
	{
		double x = world.getServer().computeOnServer((server) -> player(server).getX());
		double y = world.getServer().computeOnServer((server) -> player(server).getY());
		double z = world.getServer().computeOnServer((server) -> player(server).getZ());
		int id = world.getServer().computeOnServer((server) -> actor(server).getId());
		command(ctx, world, "tp @s ~600 ~ ~");
		ctx.waitFor((minecraft) -> minecraft.level.getEntity(id) == null, 100);
		command(ctx, world, String.format(java.util.Locale.ROOT, "tp @s %f %f %f 0 10", x, y, z));
		ctx.waitFor((minecraft) -> minecraft.level.getEntity(id) != null, 200);
		ctx.waitFor((minecraft) -> Math.abs(sizes(actorOrNull(minecraft.level))[0] - width) < 0.02f, 60);
		compareSizes(ctx, world, "slime for a late viewer", width, height);
	}

	private static void morphByPlayer(ClientGameTestContext ctx, TestSingleplayerContext world, EntityType<? extends LivingEntity> type)
	{
		if (REMORPHED) { ctx.runOnClient((minecraft) -> RemorphedRequest.send(ShapeType.from(type, -1))); } // the same as clicking in its menu
		else { command(ctx, world, "walkers switchShape @s " + EntityType.getKey(type)); }
	}

	private static void waitForShape(ClientGameTestContext ctx, TestSingleplayerContext world, String name)
	{
		ctx.waitFor((minecraft) -> actorOrNull(minecraft.level) != null && name(shape(minecraft.level)).equals(name), 800);
	}

	private static void compareSizes(ClientGameTestContext ctx, TestSingleplayerContext world, String what, float width, float height)
	{
		ctx.waitTicks(8);
		float[] server = world.getServer().computeOnServer((s) -> sizes(actor(s)));
		float[] client = ctx.computeOnClient((minecraft) -> sizes(actorOrNull(minecraft.level)));
		double distance = distance(ctx, world);
		for (int i = 0; i < 60 && distance >= 0.05; i++)
		{
			System.out.println("MORPH: waiting, client " + ctx.computeOnClient((minecraft) -> actorOrNull(minecraft.level).position()) + ", server " + world.getServer().computeOnServer((s) -> actor(s).position()));
			ctx.waitTicks(1);
			distance = distance(ctx, world);
		}
		System.out.printf("MORPH: %s, server %.2f x %.2f, client %.2f x %.2f, distance %.4f%n", what, server[0], server[1], client[0], client[1], distance);
		for (float[] size : new float[][]{server, client})
		{
			check(Math.abs(size[0] - width) < 0.02f && Math.abs(size[1] - height) < 0.02f, "wrong size of " + what);
		}
		check(distance < 0.05, "client should see the " + what + " in the same place as the server");
	}

	private static double distance(ClientGameTestContext ctx, TestSingleplayerContext world)
	{
		return ctx.computeOnClient((minecraft) -> actorOrNull(minecraft.level).position()).distanceTo(world.getServer().computeOnServer((server) -> actor(server).position()));
	}

	/** Real size of the hitbox. */
	private static float[] sizes(Player player)
	{
		return new float[]{(float)player.getBoundingBox().getXsize(), (float)player.getBoundingBox().getYsize()};
	}

	private static void compareTimelines(List<String> recorded, List<String> played)
	{
		System.out.println("MORPH: played   " + summary(played));
		List<String> recordedChanges = changes(recorded), playedChanges = changes(played);
		check(recordedChanges.size() == playedChanges.size(), "actor should morph as many times as the player");
		int offset = tick(playedChanges.get(1)) - tick(recordedChanges.get(1));
		for (int i = 1; i < recordedChanges.size(); i++)
		{
			String a = recordedChanges.get(i), b = playedChanges.get(i);
			check(a.substring(a.indexOf(' ')).equals(b.substring(b.indexOf(' '))), "different morph: " + a + ", " + b);
			check(tick(b) - tick(a) == offset, "morphs should have the same time between them: " + a + ", " + b);
		}
	}

	/** Called at the end of every server tick. */
	public static void watch(MinecraftServer server)
	{
		synchronized (TIMELINE)
		{
			if (!watching || server.getPlayerList().getPlayers().isEmpty()) { return; }
			ServerPlayer target = watchActor ? actorOrNull(server) : player(server);
			LivingEntity shape = target != null ? PlayerShape.getCurrentShape(target) : null;
			String name = name(shape);
			if (shape instanceof Sheep sheep) { name += " " + sheep.getColor() + (sheep.isBaby() ? " baby" : ""); }
			if (shape instanceof Slime slime) { name += " " + slime.getSize(); }
			TIMELINE.add(name);
		}
	}

	private static void startWatching(TestSingleplayerContext world, boolean actor)
	{
		synchronized (TIMELINE)
		{
			TIMELINE.clear();
			watchActor = actor;
			watching = true;
		}
	}

	private static List<String> stopWatching(TestSingleplayerContext world)
	{
		synchronized (TIMELINE)
		{
			watching = false;
			return new ArrayList<>(TIMELINE);
		}
	}

	private static List<String> changes(List<String> timeline)
	{
		List<String> changes = new ArrayList<>();
		for (int i = 0; i < timeline.size(); i++)
		{
			if (i == 0 || !timeline.get(i).equals(timeline.get(i - 1))) { changes.add(i + " " + timeline.get(i)); }
		}
		return changes;
	}

	private static int tick(String change)
	{
		return Integer.parseInt(change.substring(0, change.indexOf(' ')));
	}

	private static String summary(List<String> timeline)
	{
		return timeline.size() + " ticks: " + String.join(", ", changes(timeline));
	}

	private static String name(LivingEntity shape)
	{
		return shape != null ? EntityType.getKey(shape.getType()).getPath() : "none";
	}

	private static LivingEntity shape(ClientLevel level)
	{
		AbstractClientPlayer actor = actorOrNull(level);
		return actor != null ? PlayerShape.getCurrentShape(actor) : null;
	}

	private static AbstractClientPlayer actorOrNull(ClientLevel level)
	{
		return level.players().stream().filter((p) -> !p.isLocalPlayer()).findFirst().orElse(null);
	}

	private static String playerData(TestSingleplayerContext world)
	{
		return world.getServer().computeOnServer((server) ->
		{
			//? if >=1.21.8 {
			TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, server.registryAccess());
			player(server).saveWithoutId(output);
			CompoundTag nbt = output.buildResult(), result = new CompoundTag();
			//?} elif <1.21.8 {
			/*CompoundTag nbt = player(server).saveWithoutId(new CompoundTag()), result = new CompoundTag();
			*///?}
			for (String key : List.of("UnlockedShape", "CurrentShape", "remorphed", "walkersHealth", "attributes", "Health", "abilities"))
			{
				if (nbt.contains(key)) { result.put(key, nbt.get(key)); }
			}
			System.out.println("MORPH: data of the player has " + result.toString().length() + " characters, " + result.get("UnlockedShape"));
			return result.toString();
		});
	}

	private static ServerPlayer actorOrNull(MinecraftServer server)
	{
		//? if >=1.21.8 {
		return player(server).level().players().stream().filter((p) -> p != player(server)).findFirst().orElse(null);
		//?} elif <1.21.8 {
		/*return player(server).serverLevel().players().stream().filter((p) -> p != player(server)).findFirst().orElse(null);
		*///?}
	}

	private static ServerPlayer actor(MinecraftServer server)
	{
		ServerPlayer actor = actorOrNull(server);
		check(actor != null, "no actor");
		return actor;
	}

	private static ServerPlayer player(MinecraftServer server)
	{
		return server.getPlayerList().getPlayers().get(0);
	}

	private static void command(ClientGameTestContext ctx, TestSingleplayerContext world, String command)
	{
		world.getServer().runOnServer((server) -> server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "execute as @a[limit=1] at @s run " + command));
		ctx.waitTick();
	}

	private static void check(boolean condition, String message)
	{
		if (!condition) { throw new AssertionError("MORPH FAILED: " + message); }
	}
}
