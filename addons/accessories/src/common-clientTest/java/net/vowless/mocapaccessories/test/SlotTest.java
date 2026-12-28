package net.vowless.mocapaccessories.test;

import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.TitleScreen;
//? if >=1.21.1 {
import net.minecraft.core.component.DataComponents;
//?}
import net.minecraft.core.registries.Registries;
//? if >=1.21.1 {
import net.minecraft.nbt.NbtOps;
//?} elif <1.21.1 {
/*import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
*///?}
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
//? if <1.20.4 || >=1.21.1 {
import net.minecraft.server.level.ServerLevel;
//?}
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
//? if >=1.21.3 {
import net.minecraft.world.flag.FeatureFlags;
//?}
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
//? if >=1.21.1 {
import net.minecraft.world.item.component.CustomData;
//?}
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.level.storage.LevelResource;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.Consumer;

/** Plays by itself: a player changes worn items while recording, then the test compares them with what actors wear and players see. */
public class SlotTest
{
	private static final String SPECIAL = TestSlots.SPECIAL;
	private static final int UNKNOWN = 1730;
	private static final List<String> recorded = Collections.synchronizedList(new ArrayList<>());
	private static final Map<Integer, List<String>> onServer = Collections.synchronizedMap(new TreeMap<>()), onClient = new TreeMap<>(), drawn = new TreeMap<>();
	private static final Map<Integer, Integer> ticksInFirst = new TreeMap<>();
	private static final Map<Integer, Runnable> plan = new HashMap<>();
	private static final List<String> failures = Collections.synchronizedList(new ArrayList<>());
	private static boolean opened = false, planned = false;
	private static volatile boolean recording = false;
	private static int ticks = 0, total = 0;
	private static long lastTick = System.currentTimeMillis(), longestPause = 0, phaseStart = 0;
	private static int phaseTick = 0;
	private static volatile Runnable retry = null;
	private static Path dataPack;

	private static void plan()
	{
		at(20, () ->
		{
			command("mocap settings recording start_instantly true");
			command("gamerule doMobSpawning false");
			command("time set noon");
			command("gamerule doDaylightCycle false");
			command("tp @s 0.5 -60 0.5 0 0");
			//? if >=1.21.5 {
			Minecraft.getInstance().player.getInventory().setSelectedSlot(8); // so the item from the removed slot isn't in the hand
			//?} elif <1.21.5 {
			/*Minecraft.getInstance().player.getInventory().selected = 8; // so the item from the removed slot isn't in the hand
			*///?}
			command("kill @e[type=!player]");
			//? if >=1.21.10 {
			server((player) -> writeDataPack(player.level().getServer()));
			//?} elif <1.21.10 {
			/*server((player) -> writeDataPack(player.getServer()));
			*///?}
		});
		at(25, () -> command("reload"));
		//? if =1.20.4 {
		/*at(58, () -> server(TestSlots::updateSlots));
		*///?}
		at(60, () -> put(TestSlots.HEAD, 0, new ItemStack(TestSlots.CROWN)));
		at(65, () -> put(TestSlots.RING, 0, named(Items.DIAMOND, "first")));

		int start = 80;
		at(start, () -> { recording = true; command("mocap recording start"); });
		at(start + 10, () -> put(TestSlots.RING, 1, named(Items.EMERALD, "second")));
		at(start + 20, () -> put(TestSlots.RING, 3, named(Items.GOLD_INGOT, "extra slot")));
		at(start + 30, () -> put(TestSlots.BACK, 0, new ItemStack(TestSlots.PACK)));
		at(start + 50, () -> put(TestSlots.RING, 0, named(Items.IRON_SWORD, "swapped")));
		at(start + 60, () -> TestSlots.toggleFromClient(TestSlots.BACK, 0));
		at(start + 75, () -> TestSlots.toggleFromClient(TestSlots.BACK, 0));
		at(start + 85, () -> { if (TestSlots.COSMETICS) { server((player) -> TestSlots.put(player, TestSlots.HEAD, 0, true, new ItemStack(TestSlots.PACK))); } });
		at(start + 95, () -> put(SPECIAL, 0, new ItemStack(Items.STICK)));
		at(start + 105, () -> put(TestSlots.HEAD, 0, ItemStack.EMPTY)); // also takes away ring slots
		at(start + 115, () -> server((player) ->
		{
			for (String slot : List.of(TestSlots.RING, TestSlots.BACK, SPECIAL)) { TestSlots.put(player, slot, 0, false, ItemStack.EMPTY); }
			TestSlots.put(player, TestSlots.RING, 1, false, ItemStack.EMPTY);
			if (TestSlots.COSMETICS) { TestSlots.put(player, TestSlots.HEAD, 0, true, ItemStack.EMPTY); }
		}));
		at(start + 125, () -> { recording = false; command("mocap recording stop"); });
		at(start + 128, () -> command("mocap recording save worn"));
		at(start + 132, () -> command("clear @s"));

		// the first playback is only a warm-up, the client needs a while for the first actor
		at(215, () -> command("tp @s 1.5 -60 4.5 160 10"));
		at(220, () -> command("mocap playback start worn"));
		at(280, () -> command("mocap playback stop_all"));

		// seen from the front, from behind
		int first = 300, second = 480;
		for (int from : new int[] {first, second})
		{
			at(from - 10, () -> command(from == first ? "tp @s 1.5 -60 4.5 160 10" : "tp @s 2.5 -60 -2.5 40 10"));
			at(from, () -> { newPhase(); command("mocap playback start worn"); });
			at(from + 45, () -> screenshot("worn"));
			at(from + 68, () -> { screenshot("hidden"); compareNow("all"); });
			at(from + 92, () -> screenshot("cosmetic"));
			at(from + 110, SlotTest::checkNothingLeaked);
			at(from + 165, () -> { checkPhase(1, true); command("mocap playback stop_all"); });
		}

		// player leaves and comes back while the actor wears something
		int away = 660;
		at(away - 5, () -> command("tp @s 1.5 -60 4.5 160 10"));
		at(away, () -> { newPhase(); command("mocap playback start worn"); });
		at(away + 5, () -> command("tp @s 1000 -60 1000"));
		at(away + 35, () -> check(getActors().isEmpty(), "actor should be out of range"));
		at(away + 40, () -> command("tp @s 1.5 -60 4.5 160 10"));
		at(away + 56, () -> { check(getActors().size() == 1, "actor should be back in range"); compareNow("came back"); screenshot("came_back"); });
		at(away + 165, () -> { checkPhase(1, false); command("mocap playback stop_all"); });

		// two at once, one after stopping it halfway
		int twice = 850;
		at(twice, () -> command("mocap playback start worn"));
		at(twice + 40, () -> command("mocap playback stop_all"));
		at(twice + 50, () -> { newPhase(); command("mocap playback start worn"); });
		at(twice + 60, () -> command("mocap playback start_at worn ~4 ~ ~"));
		at(twice + 230, () -> { checkPhase(2, true); command("mocap playback stop_all"); });

		// looped, it has to start with the same items again
		int loop = 1100;
		at(loop, () -> { newPhase(); command("mocap playback modifiers set time loop true"); });
		at(loop + 2, () -> command("mocap playback start worn"));
		at(loop + 300, () -> { command("mocap playback stop_all"); command("mocap playback modifiers reset"); checkLoop(); });

		// killed actor
		int kill = 1420;
		at(kill, () -> { newPhase(); command("mocap settings playback drop_items_on_death true"); command("mocap playback start worn"); });
		//? if >=1.21.8 {
		at(kill + 40, () -> server((player) -> player.level().players().stream().filter((other) -> other != player).toList().forEach((actor) -> actor.kill(actor.level()))));
		//?} elif <1.21.3 {
		/*at(kill + 40, () -> server((player) -> player.serverLevel().players().stream().filter((other) -> other != player).toList().forEach(ServerPlayer::kill)));
		*///?} elif >=1.21.3 && <1.21.8 {
		/*at(kill + 40, () -> server((player) -> player.serverLevel().players().stream().filter((other) -> other != player).toList().forEach((actor) -> actor.kill(actor.serverLevel()))));
		*///?}
		at(kill + 70, () -> { check(getActors().isEmpty(), "killed actor should disappear"); checkNothingLeaked(); });

		// many short playbacks, the first items must never be missing
		int restart = 1510, restarts = 20;
		at(restart - 5, SlotTest::newPhase);
		for (int i = 0; i < restarts; i++)
		{
			at(restart + i * 10, () -> command("mocap playback start worn"));
			at(restart + i * 10 + 7, () -> command("mocap playback stop_all"));
		}
		at(restart + restarts * 10 + 5, () ->
		{
			//? if <1.20.4 || >=1.21.5 {
			long complete = onClient.values().stream().map(SlotTest::withoutStart).filter((list) -> !list.isEmpty() && list.get(0).equals(synced(recorded.get(0)))).count();
			//?} elif =1.20.4 || (>=1.21.3 && <1.21.5) {
			/*long complete = onClient.values().stream().map(SlotTest::withoutStart).filter((list) -> !list.isEmpty() && list.get(0).equals(recorded.get(0))).count();
			*///?} elif =1.21.1 {
			/*long complete = onClient.values().stream().filter((list) -> list.get(list.size() - 1).equals(recorded.get(0))).count();
			*///?}
			System.out.println("GT: " + complete + " of " + onClient.size() + " short playbacks had the first items, ticks until the next state " + ticksInFirst);
			check(onClient.size() == restarts && complete == restarts, "actors should wear the first items right away");
		});

		// world without one of the slots
		int unknown = UNKNOWN;
		//? if =1.20.4 {
		/*at(unknown - 2, () ->
		{
			TestSlots.forgetSlot(Minecraft.getInstance().player, SPECIAL);
			server((player) -> TestSlots.forgetSlot(player, SPECIAL));
		});
		*///?} elif >=1.21.3 && <1.21.10 {
		/*at(unknown - 2, () -> server((player) -> TestSlots.forgetSlot(player, SPECIAL)));
		*///?}
		at(unknown, () -> command("datapack disable \"file/special\""));
		at(unknown + 40, () -> { newPhase(); command("mocap playback start worn"); });
		at(unknown + 40 + 85, () -> compareNow("without the slot"));
		at(unknown + 210, () ->
		{
			check(onServer.values().stream().noneMatch((list) -> list.toString().contains(SPECIAL)), "unknown slot should be ignored");
			checkPhase(1, true);
			checkNothingLeaked();
			finish(failures.isEmpty() ? "test passed" : "FAILED " + failures);
		});
	}

	/** At the end of every client tick. */
	public static void clientTick()
	{
		Minecraft minecraft = Minecraft.getInstance();
		if (++total > 6000) { finish("timeout, screen " + minecraft.screen); }
		if (minecraft.player == null || minecraft.level == null)
		{
			if (opened || total < 40 || minecraft.getOverlay() != null) { return; }
			minecraft.options.pauseOnLostFocus = false;
			if (minecraft.screen instanceof TitleScreen) { opened = true; createWorld(minecraft); }
			else { minecraft.setScreen(new TitleScreen()); } // the first start asks for accessibility settings
			return;
		}
		if (!planned) { planned = true; plan(); }

		// reloading data packs can take a while, and some mods take off items after it
		if (ticks == 55 && !TestSlots.hasSlot(minecraft.player, SPECIAL) || ticks == UNKNOWN + 35 && TestSlots.hasSlot(minecraft.player, SPECIAL)) { return; }

		ticks++;
		long now = System.currentTimeMillis();
		longestPause = Math.max(longestPause, now - lastTick);
		lastTick = now;
		Runnable again = retry;
		retry = null;
		if (again != null) { again.run(); }
		for (Player actor : getActors())
		{
			List<String> seen = onClient.computeIfAbsent(actor.getId(), (id) -> new ArrayList<>());
			add(seen, describe(actor));
			ticksInFirst.merge(actor.getId(), seen.size() == 1 ? 1 : 0, Integer::sum);
			TreeSet<String> set = TestSlots.rendered.remove(actor.getId());
			if (set != null) { add(drawn.computeIfAbsent(actor.getId(), (id) -> new ArrayList<>()), set.toString()); }
		}
		Runnable step = plan.get(ticks);
		if (step != null) { step.run(); }
	}

	/** At the end of every server tick. */
	public static void serverTick(MinecraftServer server)
	{
		if (server.getPlayerList().getPlayers().isEmpty()) { return; }
		ServerPlayer player = server.getPlayerList().getPlayers().get(0);
		if (recording) { add(recorded, describe(player)); }
		//? if >=1.21.8 {
		for (ServerPlayer actor : player.level().players())
		//?} elif <1.21.8 {
		/*for (ServerPlayer actor : player.serverLevel().players())
		*///?}
		{
			if (actor != player) { add(onServer.computeIfAbsent(actor.getId(), (id) -> Collections.synchronizedList(new ArrayList<>())), describe(actor)); }
		}
	}

	private static void checkPhase(int actors, boolean visible)
	{
		System.out.println("GT: recorded " + recorded.size() + " states");
		check(recorded.size() == (TestSlots.COSMETICS ? 11 : 8), "recording should have all the changes, has " + recorded);
		check(onServer.size() == actors, actors + " actors expected, " + onServer.keySet());
		boolean unknownSlot = !recorded.toString().contains(SPECIAL) || ticks < UNKNOWN;
		List<String> expected = new ArrayList<>();
		recorded.forEach((state) -> add(expected, unknownSlot ? state : state.replaceAll(", " + SPECIAL + "0=\\{[^}]*}", "")));
		long lostTicks = (System.currentTimeMillis() - phaseStart) / 50 - (ticks - phaseTick);
		boolean lagged = longestPause > 300 || lostTicks > 4; // the client then sees only the last one of a few changes
		onServer.forEach((id, list) -> check(withoutStart(list).equals(expected), "actor " + id + " should wear " + expected + "\nwears " + list));
		//? if <1.20.4 || >=1.21.5 {
		List<String> expectedOnClient = expected.stream().map(SlotTest::synced).toList();
		if (visible) { onClient.forEach((id, list) -> check(lagged ? isPartOf(list, expectedOnClient) : withoutStart(list).equals(expectedOnClient), "players should see " + expectedOnClient + "\nsee " + list)); }
		//?} elif >=1.20.4 && <1.21.5 {
		/*if (visible) { onClient.forEach((id, list) -> check(lagged ? isPartOf(list, expected) : withoutStart(list).equals(expected), "players should see " + expected + "\nsee " + list)); }
		*///?}
		System.out.println("GT: first seen state " + onClient.values().stream().map((list) -> list.get(0).equals("{}") ? "nothing" : "items").toList() + " for ticks " + ticksInFirst);
		if (visible) { check(onClient.size() == actors, "players should see " + actors + " actors"); }
		System.out.println("GT: " + (visible ? "seen" : "partly seen") + " states " + onClient.values().stream().map(List::size).toList() + ", drawn " + drawn);
		if (lagged) { System.out.println("GT: client paused for " + longestPause + " ms and lost " + lostTicks + " ticks"); }
		if (visible && !lagged)
		{
			for (List<String> list : drawn.values())
			{
				check(list.equals(TestSlots.DRAWN) || withoutMixed(list).equals(TestSlots.DRAWN), "wrong items drawn " + list);
			}
			check(!drawn.isEmpty(), "nothing was drawn");
		}
		check(TestSlots.actorTicks == 0, "items of actors shouldn't work, " + TestSlots.actorTicks + " ticks");
		check(TestSlots.playerTicks > 100, "items of the player should work, " + TestSlots.playerTicks + " ticks");
	}

	/** Same order, but some can be missing. */
	private static boolean isPartOf(List<String> list, List<String> expected)
	{
		int i = 0;
		for (String state : expected)
		{
			if (i < withoutStart(list).size() && withoutStart(list).get(i).equals(state)) { i++; }
		}
		return i == withoutStart(list).size() && i > expected.size() / 2;
	}

	private static void checkLoop()
	{
		List<String> list = withoutStart(onServer.values().iterator().next());
		int size = recorded.size();
		check(list.size() > size + 3 && list.subList(0, size).equals(recorded) && list.get(size).equals(recorded.get(0)) && list.get(size + 1).equals(recorded.get(1)),
				"loop should start with the same items, " + list);
		System.out.println("GT: loop " + list.size() + " states");
	}

	/** Compares the server with the client at this moment. Tries it again if something was changed right now. */
	private static void compareNow(String name)
	{
		compareNow(name, 5);
	}

	private static void compareNow(String name, int tries)
	{
		Map<Integer, String> seen = new TreeMap<>();
		getActors().forEach((actor) -> seen.put(actor.getId(), describe(actor)));
		server((player) ->
		{
			Map<Integer, String> worn = new TreeMap<>();
			//? if >=1.21.8 {
			player.level().players().stream().filter((other) -> other != player).forEach((actor) ->
			//?} elif <1.21.8 {
			/*player.serverLevel().players().stream().filter((other) -> other != player).forEach((actor) ->
			*///?}
			{
				//? if <1.20.4 || >=1.21.5 {
				worn.put(actor.getId(), synced(describe(actor)));
				//?} elif >=1.20.4 && <1.21.5 {
				/*worn.put(actor.getId(), describe(actor));
				*///?}
				check(actor.getMaxHealth() == 20.0f, "actor shouldn't have attributes of items, health " + actor.getMaxHealth());
			});
			if (tries > 0 && !worn.equals(seen)) { retry = () -> compareNow(name, tries - 1); return; }
			System.out.println("GT: " + name + ": " + seen);
			check(!worn.isEmpty() && worn.equals(seen) && worn.toString().contains("swapped") | worn.toString().contains("second"), name + ": server " + worn + "\nclient " + seen);
		});
	}

	private static void checkNothingLeaked()
	{
		server((player) ->
		{
			// mocap plays items that were dropped while recording
			//? if >=1.21.8 {
			var items = player.level().getEntitiesOfClass(ItemEntity.class, player.getBoundingBox().inflate(100.0), (item) -> !item.getTags().contains("mocap_entity"));
			//?} elif <1.21.8 {
			/*var items = player.serverLevel().getEntitiesOfClass(ItemEntity.class, player.getBoundingBox().inflate(100.0), (item) -> !item.getTags().contains("mocap_entity"));
			*///?}
			check(items.isEmpty(), "nothing should be dropped, " + items);
			//? if >=1.21.5 {
			check(player.getInventory().isEmpty(), "player shouldn't get anything, " + player.getInventory().getNonEquipmentItems());
			//?} elif <1.21.5 {
			/*check(player.getInventory().isEmpty(), "player shouldn't get anything, " + player.getInventory().items);
			*///?}
			check(TestSlots.worn(player).isEmpty(), "player shouldn't wear anything, " + describe(player));
			//? if >=1.21.8 {
			player.level().players().stream().filter((other) -> other != player).forEach((actor) ->
					check(actor.getInventory().isEmpty(), "actor shouldn't get anything, " + actor.getInventory().getNonEquipmentItems()));
			//?} elif <1.21.5 {
			/*player.serverLevel().players().stream().filter((other) -> other != player).forEach((actor) ->
					check(actor.getInventory().isEmpty(), "actor shouldn't get anything, " + actor.getInventory().items));
			*///?} elif =1.21.5 {
			/*player.serverLevel().players().stream().filter((other) -> other != player).forEach((actor) ->
					check(actor.getInventory().isEmpty(), "actor shouldn't get anything, " + actor.getInventory().getNonEquipmentItems()));
			*///?}
			System.out.println("GT: checked drops and inventories");
		});
	}

	/** There can be a few frames in a tick, so sets drawn before and after a change are mixed. */
	private static List<String> withoutMixed(List<String> list)
	{
		List<String> result = new ArrayList<>(list);
		for (int i = result.size() - 2; i > 0; i--)
		{
			TreeSet<String> both = new TreeSet<>(List.of(result.get(i - 1).replaceAll("[\\[\\]]", "").split(", ")));
			both.addAll(List.of(result.get(i + 1).replaceAll("[\\[\\]]", "").split(", ")));
			String next = result.get(i + 1), previous = result.get(i - 1), mixed = result.get(i);
			if (both.toString().equals(mixed) && !mixed.equals(next) && !mixed.equals(previous)) { result.remove(i); }
		}
		return result;
	}

	private static List<String> withoutStart(List<String> list)
	{
		return !list.isEmpty() && list.get(0).equals("{}") ? list.subList(1, list.size()) : list;
	}

	private static String describe(Player player)
	{
		Map<String, String> map = new TreeMap<>();
		//? if >=1.21.1 {
		TestSlots.worn(player).forEach((slot, stack) -> map.put(slot, String.valueOf(ItemStack.CODEC
				.encodeStart(player.registryAccess().createSerializationContext(NbtOps.INSTANCE), stack).getOrThrow())));
		//?} elif <1.21.1 {
		/*TestSlots.worn(player).forEach((slot, stack) -> map.put(slot, stack.save(new CompoundTag()).toString()));
		*///?}
		return map.toString();
	//? if <1.20.4 || >=1.21.5 {
	}

	/** Accessories sends arrays in custom data as lists. */
	private static String synced(String state)
	{
		return state.replace("[I;", "[");
	//?}
	}

	private static ItemStack named(Item item, String name)
	{
		ItemStack stack = new ItemStack(item);
		//? if >=1.21.1 {
		stack.set(DataComponents.CUSTOM_NAME, Component.literal(name + " \"ä\" '1'"));
		stack.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
		CustomData.update(DataComponents.CUSTOM_DATA, stack, (tag) -> tag.putIntArray("numbers", new int[] {1, 2, name.length()}));
		//?} elif <1.21.1 {
		/*stack.setHoverName(Component.literal(name + " \"ä\" '1'"));
		ListTag enchantments = new ListTag();
		enchantments.add(new CompoundTag()); // only the glint
		stack.getOrCreateTag().put("Enchantments", enchantments);
		stack.getOrCreateTag().putIntArray("numbers", new int[] {1, 2, name.length()});
		*///?}
		if (stack.isDamageableItem()) { stack.setDamageValue(7); }
		return stack;
	}

	private static void add(List<String> list, String state)
	{
		if (list.isEmpty() || !list.get(list.size() - 1).equals(state)) { list.add(state); }
	}

	private static void newPhase()
	{
		onServer.clear();
		onClient.clear();
		drawn.clear();
		ticksInFirst.clear();
		longestPause = 0;
		phaseStart = System.currentTimeMillis();
		phaseTick = ticks;
		TestSlots.rendered.clear();
	}

	private static void at(int tick, Runnable step)
	{
		if (plan.put(tick, step) != null) { throw new IllegalStateException("two steps at " + tick); }
	}

	private static void put(String slot, int index, ItemStack stack)
	{
		server((player) -> TestSlots.put(player, slot, index, false, stack));
	}

	private static void check(boolean condition, String message)
	{
		if (condition) { return; }
		failures.add("tick " + ticks);
		System.out.println("GT: FAILED at " + ticks + " " + message);
	}

	private static void finish(String message)
	{
		System.out.println("GT: " + message);
		System.out.flush();
		Runtime.getRuntime().halt(0);
	}

	private static List<? extends Player> getActors()
	{
		Minecraft minecraft = Minecraft.getInstance();
		return minecraft.level.players().stream().filter((player) -> player != minecraft.player).toList();
	}

	private static void screenshot(String name)
	{
		Minecraft minecraft = Minecraft.getInstance();
		//? if >=1.21.8 {
		Screenshot.grab(minecraft.gameDirectory, ticks + "_" + name + ".png", minecraft.getMainRenderTarget(), 1, (message) -> {});
		//?} elif <1.21.8 {
		/*Screenshot.grab(minecraft.gameDirectory, ticks + "_" + name + ".png", minecraft.getMainRenderTarget(), (message) -> {});
		*///?}
	}

	private static void command(String command)
	{
		Minecraft.getInstance().player.connection.sendCommand(command);
	}

	private static void server(Consumer<ServerPlayer> action)
	{
		MinecraftServer server = Minecraft.getInstance().getSingleplayerServer();
		server.execute(() ->
		{
			try { action.accept(server.getPlayerList().getPlayers().get(0)); }
			catch (Exception e) { check(false, "exception " + e); }
		});
	}

	private static void writeDataPack(MinecraftServer server)
	{
		dataPack = server.getWorldPath(LevelResource.DATAPACK_DIR).resolve("special");
		Map<String, String> files = new HashMap<>(TestSlots.dataPack());
		//? if >=1.21.10 {
		files.put("pack.mcmeta", "{ \"pack\": { \"min_format\": 88, \"max_format\": 88, \"description\": \"test\" } }");
		//?} elif <1.20.4 {
		/*files.put("pack.mcmeta", "{ \"pack\": { \"pack_format\": 15, \"description\": \"test\" } }");
		*///?} elif =1.20.4 {
		/*files.put("pack.mcmeta", "{ \"pack\": { \"pack_format\": 26, \"description\": \"test\" } }");
		*///?} elif =1.21.1 {
		/*files.put("pack.mcmeta", "{ \"pack\": { \"pack_format\": 48, \"description\": \"test\" } }");
		*///?} elif =1.21.3 {
		/*files.put("pack.mcmeta", "{ \"pack\": { \"pack_format\": 57, \"description\": \"test\" } }");
		*///?} elif =1.21.4 {
		/*files.put("pack.mcmeta", "{ \"pack\": { \"pack_format\": 61, \"description\": \"test\" } }");
		*///?} elif =1.21.5 {
		/*files.put("pack.mcmeta", "{ \"pack\": { \"pack_format\": 71, \"description\": \"test\" } }");
		*///?} elif =1.21.8 {
		/*files.put("pack.mcmeta", "{ \"pack\": { \"pack_format\": 81, \"description\": \"test\" } }");
		*///?}
		files.forEach((name, text) ->
		{
			try
			{
				Files.createDirectories(dataPack.resolve(name).getParent());
				Files.writeString(dataPack.resolve(name), text);
			}
			catch (Exception e) { check(false, "data pack not written " + e); }
		});
	}

	private static void createWorld(Minecraft minecraft)
	{
		//? if >=1.21.3 {
		var settings = new LevelSettings("slottest", GameType.CREATIVE, false, Difficulty.PEACEFUL, true, new GameRules(FeatureFlags.DEFAULT_FLAGS), WorldDataConfiguration.DEFAULT);
		//?} elif <1.21.3 {
		/*var settings = new LevelSettings("slottest", GameType.CREATIVE, false, Difficulty.PEACEFUL, true, new GameRules(), WorldDataConfiguration.DEFAULT);
		*///?}
		minecraft.createWorldOpenFlows().createFreshLevel("slottest" + System.currentTimeMillis() % 100000, settings, new WorldOptions(0, false, false),
				//? if >=1.21.3 {
				(registries) -> registries.lookupOrThrow(Registries.WORLD_PRESET).getOrThrow(WorldPresets.FLAT).value().createWorldDimensions(), minecraft.screen);
				//?} elif <1.20.4 {
				/*(registries) -> registries.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(WorldPresets.FLAT).value().createWorldDimensions());
				*///?} elif >=1.20.4 && <1.21.3 {
				/*(registries) -> registries.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(WorldPresets.FLAT).value().createWorldDimensions(), minecraft.screen);
				*///?}
	}
}
