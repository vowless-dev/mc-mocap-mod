package net.vowless.mocapironsspells.test;

import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.api.util.Utils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

/** Plays by itself: records spells of a player, then checks what the actor casts. */
@Mod.EventBusSubscriber(modid = "mocap_irons_spells", value = Dist.CLIENT)
public class SpellTest
{
	private static final int RECORD = 60, PLAY = 420, PLAY_WITHOUT_DAMAGE = 760, END = 1090;
	private static final Map<String, Float> values = new ConcurrentHashMap<>();
	private static final Map<String, List<String>> casts = new ConcurrentHashMap<>(); // changes of the spell, with the tick
	private static final Map<String, List<String>> projectiles = new ConcurrentHashMap<>();
	private static final Map<String, String> lastSpell = new ConcurrentHashMap<>();
	private static int ticks = 0, total = 0;
	private static boolean opened = false, failed = false;

	@SubscribeEvent public static void onTick(TickEvent.ClientTickEvent event)
	{
		if (event.phase != TickEvent.Phase.END) { return; }
		Minecraft minecraft = Minecraft.getInstance();
		if (++total > 5000) { finish("timeout, screen " + minecraft.screen); }
		if (minecraft.player == null)
		{
			if (!opened && minecraft.screen instanceof TitleScreen && total > 40) { opened = true; createWorld(minecraft); }
			return;
		}

		ticks++;
		if (ticks == 20)
		{
			command("mocap settings recording start_instantly true");
			command("gamerule doMobSpawning false");
			command("kill @e[type=!player]");
			command("tp @s 0.5 -60 0.5 0 0");
			command("give @s irons_spellbooks:graybeard_staff");
		}
		if (ticks == RECORD) { command("mocap recording start"); }
		cast(RECORD + 20, "firebolt", 1);
		cast(RECORD + 50, "fireball", 1); // has to be charged
		cast(RECORD + 140, "fire_breath", 1); // continuous, runs until its end
		cast(RECORD + 270, "fire_breath", 1);
		if (ticks == RECORD + 290) { server((player) -> Utils.serverSideCancelCast(player)); }
		if (ticks == RECORD + 320) { command("mocap recording stop"); }
		if (ticks == RECORD + 324) { command("mocap recording save spells"); }

		if (ticks == PLAY - 20 || ticks == PLAY_WITHOUT_DAMAGE - 20)
		{
			command("tp @s 4.5 -60 2.5 110 5");
			command("clear @s");
			command("kill @e[type=!player]");
			command("summon iron_golem 0.5 -60 5.5 {NoAI:1b}");
		}
		if (ticks == PLAY_WITHOUT_DAMAGE - 10) { command("mocap settings addons irons_spells spells_hurt false"); }
		if (ticks == PLAY || ticks == PLAY_WITHOUT_DAMAGE) { command("mocap playback start spells"); }
		if (ticks == PLAY + 60 || ticks == PLAY + 170) { Screenshot.grab(minecraft.gameDirectory, minecraft.getMainRenderTarget(), (message) -> {}); }
		if (ticks == PLAY + 325) { server((player) -> values.put("golem hurt", golemHealth(player))); }
		if (ticks == PLAY_WITHOUT_DAMAGE + 325) { server((player) -> values.put("golem unhurt", golemHealth(player))); }
		if (ticks == END) { check(); }
	}

	private static void cast(int tick, String spell, int level)
	{
		if (ticks != tick) { return; }
		server((player) ->
		{
			boolean started = SpellRegistry.getSpell("irons_spellbooks:" + spell).attemptInitiateCast(player.getMainHandItem(), level, player.level(), player, CastSource.COMMAND, false, "mainhand");
			System.out.println("SP: " + spell + " started " + started);
		});
	}

	/** Writes down when a spell starts and ends, for the player and the actor. */
	@SubscribeEvent(priority = EventPriority.LOWEST) public static void onServerTick(TickEvent.ServerTickEvent event)
	{
		if (event.phase != TickEvent.Phase.END) { return; }
		String phase = phase();
		if (phase == null) { return; }
		for (ServerPlayer player : event.getServer().overworld().players())
		{
			boolean isActor = !player.getClass().equals(ServerPlayer.class);
			if (isActor == phase.equals("record")) { continue; }
			String spell = MagicData.getPlayerMagicData(player).getCastingSpellId(), last = lastSpell.getOrDefault(phase, "");
			if (spell.equals("irons_spellbooks:none") || spell.equals("irons_spellbooks:firebolt")) { spell = ""; } // it only takes one tick, so its projectile is checked instead
			if (spell.equals(last)) { continue; }
			lastSpell.put(phase, spell);
			casts.computeIfAbsent(phase, (p) -> new ArrayList<>()).add(event.getServer().getTickCount() + " " + (spell.isEmpty() ? "-" : spell.substring(spell.indexOf(':') + 1)));
		}
	}

	@SubscribeEvent(priority = EventPriority.LOWEST) public static void onJoin(EntityJoinLevelEvent event)
	{
		String phase = phase();
		if (phase == null || event.getLevel().isClientSide() || !(event.getEntity() instanceof Projectile projectile)) { return; }
		String name = BuiltInRegistries.ENTITY_TYPE.getKey(projectile.getType()).getPath();
		boolean moves = projectile.getDeltaMovement().length() > 0.01;
		projectiles.computeIfAbsent(phase, (p) -> Collections.synchronizedList(new ArrayList<>())).add(name + (projectile.getTags().contains("mocap_entity") ? " copy" : "") + (moves ? "" : " still"));
	}

	private static String phase()
	{
		if (ticks >= RECORD && ticks < RECORD + 324) { return "record"; }
		if (ticks >= PLAY && ticks < PLAY + 330) { return "first"; }
		return ticks >= PLAY_WITHOUT_DAMAGE ? "second" : null;
	}

	private static void check()
	{
		System.out.println("SP: casts " + casts + "\nSP: projectiles " + projectiles + "\nSP: values " + values);
		List<String> recorded = casts.getOrDefault("record", List.of());
		check(recorded.size() == 6, "player should cast three longer spells, got " + recorded);
		for (String phase : new String[] {"first", "second"})
		{
			List<String> played = casts.getOrDefault(phase, List.of());
			check(played.size() == recorded.size(), phase + ": actor should cast the same spells, got " + played);
			for (int i = 0; i < Math.min(played.size(), recorded.size()); i++)
			{
				String[] a = recorded.get(i).split(" "), b = played.get(i).split(" ");
				int recordedDelay = Integer.parseInt(a[0]) - Integer.parseInt(recorded.get(0).split(" ")[0]), playedDelay = Integer.parseInt(b[0]) - Integer.parseInt(played.get(0).split(" ")[0]);
				check(a[1].equals(b[1]) && Math.abs(recordedDelay - playedDelay) <= 2, phase + ": change " + i + " should be " + a[1] + " after " + recordedDelay + " ticks, was " + b[1] + " after " + playedDelay);
			}
			List<String> a = new ArrayList<>(projectiles.getOrDefault("record", List.of())), b = new ArrayList<>(projectiles.getOrDefault(phase, List.of()));
			check(b.stream().noneMatch((name) -> name.contains("copy")), phase + ": there shouldn't be copies of projectiles, got " + b);
			check(new java.util.TreeSet<>(a).equals(new java.util.TreeSet<>(b)), phase + ": projectiles should be the same, " + a + " and " + b);
		}
		check(values.getOrDefault("golem hurt", 100.0f) < 100.0f, "spells should hurt the golem");
		check(values.getOrDefault("golem unhurt", 0.0f) == 100.0f, "spells shouldn't hurt it if it's disabled, health " + values.get("golem unhurt"));
		finish(failed ? "FAILED" : "test passed");
	}

	private static void check(boolean condition, String message)
	{
		if (!condition) { failed = true; System.out.println("SP: FAILED " + message); }
	}

	private static void finish(String message)
	{
		System.out.println("SP: " + message);
		System.out.flush();
		Runtime.getRuntime().halt(0);
	}

	private static float golemHealth(ServerPlayer player)
	{
		return player.serverLevel().getEntitiesOfClass(IronGolem.class, player.getBoundingBox().inflate(30.0)).stream().map(LivingEntity::getHealth).findFirst().orElse(-1.0f);
	}

	private static void command(String command)
	{
		Minecraft.getInstance().player.connection.sendCommand(command);
	}

	private static void server(Consumer<ServerPlayer> action)
	{
		var server = Minecraft.getInstance().getSingleplayerServer();
		server.execute(() -> action.accept(server.getPlayerList().getPlayers().get(0)));
	}

	private static void createWorld(Minecraft minecraft)
	{
		var settings = new LevelSettings("spelltest", GameType.CREATIVE, false, Difficulty.NORMAL, true, new GameRules(), WorldDataConfiguration.DEFAULT);
		minecraft.createWorldOpenFlows().createFreshLevel("spelltest" + System.currentTimeMillis() % 100000, settings, new WorldOptions(0, false, false),
				(registries) -> registries.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(WorldPresets.FLAT).value().createWorldDimensions());
	}
}
