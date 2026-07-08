package net.mt1006.mocap.command.commands;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.datafixers.util.Pair;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.mt1006.mocap.MocapMod;
import net.mt1006.mocap.api.v1.controller.config.MocapPlaybackConfig;
import net.mt1006.mocap.api.v1.controller.config.MocapPlayerNameHandling;
import net.mt1006.mocap.api.v1.controller.playable.MocapPlayable;
import net.mt1006.mocap.api.v1.io.CommandInfo;
import net.mt1006.mocap.api.v1.modifiers.MocapModifiers;
import net.mt1006.mocap.api.v1.modifiers.MocapTime;
import net.mt1006.mocap.command.CommandSuggestions;
import net.mt1006.mocap.command.CommandUtils;
import net.mt1006.mocap.command.CommandsContext;
import net.mt1006.mocap.command.io.FullCommandInfo;
import net.mt1006.mocap.mocap.playing.PlaybackManager;
import net.mt1006.mocap.mocap.playing.modifiers.PlaybackModifiers;
import net.mt1006.mocap.mocap.playing.playable.ActiveRecording;
import net.mt1006.mocap.mocap.recording.RecordingContext;
import net.mt1006.mocap.mocap.recording.RecordingManager;
import net.mt1006.mocap.utils.ProfileUtils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Random;

public class PlaybackCommand
{
	private static java.util.function.Consumer<FullCommandInfo> lastPlaybackReplay = null;

	public static LiteralArgumentBuilder<CommandSourceStack> getArgumentBuilder(CommandBuildContext buildContext)
	{
		LiteralArgumentBuilder<CommandSourceStack> commandBuilder = Commands.literal("playback");

		commandBuilder.then(Commands.literal("start").
			then(Commands.argument("name", StringArgumentType.string()).
				suggests(CommandSuggestions::playable).executes(CommandUtils.command(PlaybackCommand::start)).
			then(CommandUtils.playerArguments(buildContext, CommandUtils.command(PlaybackCommand::start)))));
		commandBuilder.then(Commands.literal("stop").
			then(Commands.argument("id", StringArgumentType.string()).
				suggests(CommandSuggestions::playbackId).executes(CommandUtils.command(PlaybackCommand::stop))));
		commandBuilder.then(Commands.literal("stop_all").executes(CommandUtils.command((info) -> PlaybackCommand.stopAll(info, false))).
			then(Commands.literal("including_others").executes(CommandUtils.command((info) -> PlaybackCommand.stopAll(info, true)))).
			then(Commands.literal("excluding_others").executes(CommandUtils.command((info) -> PlaybackCommand.stopAll(info, false)))));
		commandBuilder.then(Commands.literal("loop").
			then(Commands.argument("name", StringArgumentType.string()).suggests(CommandSuggestions::playable).
				then(Commands.argument("loops", com.mojang.brigadier.arguments.IntegerArgumentType.integer(1)).
					then(Commands.argument("interval", StringArgumentType.string()).
						then(Commands.argument("randomize_skin", com.mojang.brigadier.arguments.BoolArgumentType.bool()).
							then(Commands.argument("randomize_area_radius", com.mojang.brigadier.arguments.IntegerArgumentType.integer(0)).
								executes(CommandUtils.command(PlaybackCommand::loop))))))));
		commandBuilder.then(Commands.literal("replay").executes(CommandUtils.command(PlaybackCommand::replay)));
		commandBuilder.then(Commands.literal("modifiers").
			then(CommandUtils.withModifiers(buildContext, Commands.literal("set"), CommandUtils.command(PlaybackManager::modifiersSet), false)).
			then(Commands.literal("list").executes(CommandUtils.command(PlaybackManager::modifiersList))).
			then(Commands.literal("reset").executes(CommandUtils.command(PlaybackManager::modifiersReset))).
			then(Commands.literal("add_to").
				then(Commands.argument("scene_name", StringArgumentType.string()).suggests(CommandSuggestions::scene).
				then(Commands.argument("to_add", StringArgumentType.string()).suggests(CommandSuggestions::playable).
					executes(CommandUtils.command(PlaybackCommand::modifiersAddTo))))));
		commandBuilder.then(Commands.literal("list").executes(CommandUtils.command(PlaybackManager::list)));

		return commandBuilder;
	}

	private static boolean replay(FullCommandInfo info)
	{
		if (lastPlaybackReplay == null) {
			info.sendSuccessLiteral("§cNo previous playback found to replay!§r");
			return false;
		}
		lastPlaybackReplay.accept(info);
		return true;
	}

	private static boolean loop(FullCommandInfo info)
	{
		String name = info.getString("name");
		int loops = info.getInteger("loops");
		int intervalTicks = parseDuration(info.getString("interval"));
		boolean randomizeSkin = info.getBool("randomize_skin");
		int randomizeAreaRadius = info.getInteger("randomize_area_radius");

		try {
			List<MocapPlayable> playableList = getPlayable(info, name);
			if (playableList.isEmpty()) { return false; }

			java.util.List<String> randomizeNames = new java.util.ArrayList<>();
			java.util.List<String> toFetch = new java.util.ArrayList<>();

			if (randomizeSkin) {
				java.io.File listFile = new java.io.File(net.mt1006.mocap.mocap.files.Files.randomizeDirectory, "list.txt");
				if (!listFile.exists()) {
					info.sendFailure("scenes.randomize.list_not_found");
					return false;
				}

				try {
					for (String line : java.nio.file.Files.readAllLines(listFile.toPath())) {
						for (String word : line.split("\\s+")) {
							if (!word.isEmpty() && word.length() <= 16) randomizeNames.add(word);
						}
					}
				} catch (java.io.IOException e) {
					info.sendFailure("scenes.randomize.read_error");
					return false;
				}

				if (randomizeNames.isEmpty()) {
					info.sendFailure("scenes.randomize.no_names");
					return false;
				}

				// Count total required names
				int baseEntities = 0;
				for (MocapPlayable playable : playableList) {
					baseEntities += countRecordings(playable);
				}
				int totalNeeded = baseEntities * loops;

				java.util.Collections.shuffle(randomizeNames);

				// If we need more names than exist in the list, we shuffle per-chunk so we don't repeat patterns
				for (int i = 0; i < totalNeeded; i++) {
					if (i % randomizeNames.size() == 0) java.util.Collections.shuffle(randomizeNames);
					toFetch.add(randomizeNames.get(i % randomizeNames.size()));
				}
			}

			java.util.List<net.minecraft.world.phys.Vec3> areaOffsets = new java.util.ArrayList<>();
			if (randomizeAreaRadius > 0 && info.getSourcePlayer() != null) {
				Random random = new Random();
				net.minecraft.world.phys.Vec3 centerPos = info.getSourcePlayer().position();
				for (int i = 0; i < loops * playableList.size(); i++) {
					areaOffsets.add(findSafeSpawnOffset(info.getSourcePlayer().level(), centerPos, randomizeAreaRadius, random));
				}
			}

			MocapModifiers simpleModifiers = info.getSimpleModifiers(info);
			lastPlaybackReplay = (replayInfo) -> executeLoop(replayInfo, name, loops, intervalTicks, randomizeSkin, randomizeAreaRadius, toFetch, areaOffsets, simpleModifiers);
			executeLoop(info, name, loops, intervalTicks, randomizeSkin, randomizeAreaRadius, toFetch, areaOffsets, simpleModifiers);

			return true;
		} catch (Exception e) {
			return info.sendException(e, "playback.start.error");
		}
	}

	private static net.minecraft.world.phys.Vec3 findSafeSpawnOffset(net.minecraft.server.level.ServerLevel level, net.minecraft.world.phys.Vec3 originalPos, int radius, Random random) {
		if (radius <= 0) return net.minecraft.world.phys.Vec3.ZERO;
		net.minecraft.core.BlockPos basePos = net.minecraft.core.BlockPos.containing(originalPos);

		for (int attempts = 0; attempts < 50; attempts++) {
			int offsetX = random.nextInt(radius * 2 + 1) - radius;
			int offsetZ = random.nextInt(radius * 2 + 1) - radius;

			int checkX = basePos.getX() + offsetX;
			int checkZ = basePos.getZ() + offsetZ;
			int baseY = basePos.getY();

			net.minecraft.core.BlockPos.MutableBlockPos pos = new net.minecraft.core.BlockPos.MutableBlockPos();

			boolean foundGround = false;
			// Check offsets 0, 1, -1, 2, -2 ... up to 15, -15 to find the valid ground closest to original Y
			for (int i = 0; i < 30; i++) {
				int yOffset = (i % 2 == 0) ? (i / 2) : -(i / 2 + 1);
				pos.set(checkX, baseY + yOffset, checkZ);

				net.minecraft.world.level.block.state.BlockState floor = level.getBlockState(pos);
				net.minecraft.world.level.block.state.BlockState space1 = level.getBlockState(pos.above(1));
				net.minecraft.world.level.block.state.BlockState space2 = level.getBlockState(pos.above(2));

				// Floor must have a solid collision shape, and the two blocks above must NOT have collision
				if (!floor.getCollisionShape(level, pos).isEmpty()
						&& space1.getCollisionShape(level, pos.above(1)).isEmpty()
						&& space2.getCollisionShape(level, pos.above(2)).isEmpty()) {
					foundGround = true;
					break;
				}
			}

			if (foundGround) {
				// Offset MUST be exact integers so that block placements align with the grid!
				net.mt1006.mocap.MocapMod.LOGGER.info("FOUND SAFE SPAWN! BasePos: " + basePos + " | Found Floor Pos: " + pos + " | Floor Block: " + level.getBlockState(pos).getBlock() + " | Offset Y: " + (pos.getY() + 1 - baseY));
				return new net.minecraft.world.phys.Vec3(pos.getX() - basePos.getX(), pos.getY() + 1 - baseY, pos.getZ() - basePos.getZ());
			}
		}
		net.mt1006.mocap.MocapMod.LOGGER.info("FAILED TO FIND SAFE SPAWN AROUND " + basePos + " AFTER 50 ATTEMPTS. RETURNING ZERO OFFSET.");
		return net.minecraft.world.phys.Vec3.ZERO;
	}

	private static void executeLoop(FullCommandInfo info, String name, int loops, int intervalTicks, boolean randomizeSkin, int randomizeAreaRadius, java.util.List<String> toFetch, java.util.List<net.minecraft.world.phys.Vec3> areaOffsets, MocapModifiers simpleModifiers)
	{
		java.util.List<String> uniqueToFetch = new java.util.ArrayList<>(new java.util.HashSet<>(toFetch));
		info.sendSuccessLiteral("Preloading " + uniqueToFetch.size() + " unique skins asynchronously...");

		new Thread(() -> {
			// Async pre-fetch phase
			if (randomizeSkin) {
				for (String pName : uniqueToFetch) {
					ProfileUtils.getProfile(info.getServer(), MocapPlayerNameHandling.IGNORE_CASING, pName, true);
					try { Thread.sleep(150); } catch (InterruptedException ignored) {}
				}
			}

			info.getServer().execute(() -> {
				try {
					List<MocapPlayable> playableList = getPlayable(info, name);
					if (playableList.isEmpty()) return;

					MocapModifiers finalModifiers = CommandsContext.getFinalModifiers(info.getSourcePlayer(), simpleModifiers != null ? simpleModifiers : PlaybackModifiers.DEFAULT);
					int[] sequenceIndex = new int[]{0};
					int[] offsetIndex = new int[]{0};

					for (int i = 0; i < loops; i++) {
						for (MocapPlayable playable : playableList) {
							MocapModifiers iterModifiers = finalModifiers;
							MocapTime delayTime = MocapTime.fromTicks(i * intervalTicks);
							iterModifiers = iterModifiers.withTimeModifiers(iterModifiers.getTimeModifiers().withStartDelay(delayTime));

							net.minecraft.world.phys.Vec3 offset = null;
							if (randomizeAreaRadius > 0 && offsetIndex[0] < areaOffsets.size()) {
								offset = areaOffsets.get(offsetIndex[0]++);
							}

							// If neither skin randomization nor area randomization is requested, just play it.
							if (!randomizeSkin && offset == null) {
								playable.startPlayback(info, iterModifiers, MocapPlaybackConfig.createFromSettings(), false);
								continue;
							}

							// Completely custom in-memory randomized construction (Required for per-actor Y snapping!)
							if (playable instanceof net.mt1006.mocap.mocap.playing.playable.SceneFile sceneFile) {
								net.mt1006.mocap.mocap.playing.PlaybackDataManager dataManager = new net.mt1006.mocap.mocap.playing.PlaybackDataManager();
								dataManager.loadScene(info, sceneFile);
								if (randomizeSkin) mutateDataManager(info, dataManager, sceneFile, toFetch, sequenceIndex);
								if (offset != null) applyTerrainSnapping(info, dataManager, sceneFile, offset);

								net.mt1006.mocap.mocap.playing.playback.ScenePlayback playback = net.mt1006.mocap.mocap.playing.playback.ScenePlayback.start(
									info, true, dataManager, dataManager.getScene(sceneFile), MocapPlaybackConfig.createFromSettings(), iterModifiers, null
								);
								if (playback != null) PlaybackManager.onStart(sceneFile, playback, false);
							} else if (playable instanceof net.mt1006.mocap.mocap.playing.playable.RecordingFile recFile) {
								net.mt1006.mocap.mocap.playing.PlaybackDataManager dataManager = new net.mt1006.mocap.mocap.playing.PlaybackDataManager();
								dataManager.loadRecording(info, recFile);

								MocapModifiers mod = iterModifiers;
								if (offset != null) {
									net.mt1006.mocap.api.v1.modifiers.MocapOffset mocapOffset = new net.mt1006.mocap.api.v1.modifiers.MocapOffset(offset.x, offset.y, offset.z);
									mod = mod.withTransformations(mod.getTransformations().withOffset(mocapOffset));
								}
								if (randomizeSkin) {
									String pName = sequenceIndex[0] < toFetch.size() ? toFetch.get(sequenceIndex[0]++) : "Player";
									mod = mod
										.withPlayerName(pName)
										.withPlayerSkin(new net.mt1006.mocap.mocap.playing.modifiers.PlayerSkin(net.mt1006.mocap.api.v1.modifiers.MocapPlayerSkin.Source.FROM_PLAYER, pName));
								}

								net.mt1006.mocap.mocap.playing.playback.RecordingPlayback playback = net.mt1006.mocap.mocap.playing.playback.RecordingPlayback.start(
									info, true, dataManager, dataManager.getRecording(recFile), MocapPlaybackConfig.createFromSettings(), mod, null
								);
								if (playback != null) PlaybackManager.onStart(recFile, playback, false);
							}
						}
					}
					info.sendSuccessLiteral("Loop playback executed successfully.");
				} catch (Exception e) {
					info.sendException(e, "playback.start.error");
				}
			});
		}).start();
	}

	private static boolean start(FullCommandInfo info)
	{
		String name = info.getNullableString("name");
		if (name == null)
		{
			info.sendFailure("error.unable_to_get_argument");
			return false;
		}

		MocapModifiers simpleModifiers = info.getSimpleModifiers(info);
		if (simpleModifiers == null) { return false; }

		lastPlaybackReplay = (replayInfo) -> executeStart(replayInfo, name, simpleModifiers);
		return executeStart(info, name, simpleModifiers);
	}

	private static boolean executeStart(FullCommandInfo info, String name, MocapModifiers simpleModifiers)
	{
		try
		{
			List<MocapPlayable> playableList = getPlayable(info, name);
			if (playableList.isEmpty()) { return false; }

			MocapModifiers finalModifiers = CommandsContext.getFinalModifiers(info.getSourcePlayer(), simpleModifiers);

			int successes = 0;
			for (MocapPlayable playable : playableList)
			{
				// each playback should have own copy of config, as it's mutable
				if (playable.startPlayback(info, finalModifiers, MocapPlaybackConfig.createFromSettings(), false) != null) { successes++; }
			}

			if (successes != 0)
			{
				String key = "playback.start.success";
				if (!CommandsContext.hasDefaultModifiers(info.getSourcePlayer())) { key += ".modifiers"; }

				if (info.getSourcePlayer() != null)
				{
					CommandsContext commandsContext = CommandsContext.get(info.getSourcePlayer());
					if (commandsContext.getSync()) { key += ".sync"; }
				}
				info.sendSuccess(key);
			}
			return successes != 0;
		}
		catch (Exception e) {
			info.sendException(e, "playback.start.error");
			return false;
		}
	}

	private static int countRecordings(MocapPlayable playable) {
		if (playable instanceof net.mt1006.mocap.mocap.playing.playable.SceneFile sceneFile) {
			net.mt1006.mocap.mocap.files.SceneData data = sceneFile.loadSceneData(net.mt1006.mocap.api.v1.io.CommandOutput.LOGS);
			if (data == null) return 0;
			int count = 0;
			for (net.mt1006.mocap.api.v1.controller.playable.MocapSceneElement el : data.elements) {
				if (el.getName().startsWith(".")) {
					net.mt1006.mocap.mocap.playing.playable.SceneFile subScene = net.mt1006.mocap.mocap.playing.playable.SceneFile.get(net.mt1006.mocap.api.v1.io.CommandOutput.LOGS, el.getName());
					if (subScene != null) count += countRecordings(subScene);
				} else {
					count++;
				}
			}
			return count;
		}
		return 1;
	}

	private static void mutateDataManager(CommandInfo info, net.mt1006.mocap.mocap.playing.PlaybackDataManager dataManager, net.mt1006.mocap.mocap.playing.playable.SceneFile sceneFile, java.util.List<String> sequence, int[] index) {
		net.mt1006.mocap.mocap.files.SceneData data = dataManager.getScene(sceneFile);
		if (data == null) return;
		for (int i = 0; i < data.elements.size(); i++) {
			net.mt1006.mocap.api.v1.controller.playable.MocapSceneElement el = data.elements.get(i);
			if (el.getName().startsWith(".")) {
				net.mt1006.mocap.mocap.playing.playable.SceneFile sub = net.mt1006.mocap.mocap.playing.playable.SceneFile.get(net.mt1006.mocap.api.v1.io.CommandOutput.LOGS, el.getName());
				if (sub != null) mutateDataManager(info, dataManager, sub, sequence, index);
			} else {
				if (index[0] < sequence.size()) {
					String pName = sequence.get(index[0]++);
					MocapModifiers mod = el.getModifiers()
						.withPlayerName(pName)
						.withPlayerSkin(new net.mt1006.mocap.mocap.playing.modifiers.PlayerSkin(net.mt1006.mocap.api.v1.modifiers.MocapPlayerSkin.Source.FROM_PLAYER, pName));
					data.elements.set(i, new net.mt1006.mocap.mocap.files.SceneData.Element(el.getName(), mod));
				}
			}
		}
	}

	private static void applyTerrainSnapping(CommandInfo info, net.mt1006.mocap.mocap.playing.PlaybackDataManager dataManager, net.mt1006.mocap.mocap.playing.playable.SceneFile sceneFile, net.minecraft.world.phys.Vec3 rigidOffset) {
		net.mt1006.mocap.mocap.files.SceneData data = dataManager.getScene(sceneFile);
		if (data == null || info.getSourcePlayer() == null) return;

		for (int i = 0; i < data.elements.size(); i++) {
			net.mt1006.mocap.api.v1.controller.playable.MocapSceneElement el = data.elements.get(i);
			if (el.getName().startsWith(".")) {
				net.mt1006.mocap.mocap.playing.playable.SceneFile sub = net.mt1006.mocap.mocap.playing.playable.SceneFile.get(net.mt1006.mocap.api.v1.io.CommandOutput.LOGS, el.getName());
				if (sub != null) applyTerrainSnapping(info, dataManager, sub, rigidOffset);
			} else {
				net.mt1006.mocap.mocap.playing.playable.RecordingFile rec = net.mt1006.mocap.mocap.playing.playable.RecordingFile.get(net.mt1006.mocap.api.v1.io.CommandOutput.LOGS, el.getName());
				if (rec != null) {
					net.mt1006.mocap.mocap.playing.playable.RecordingFile.Info recInfo = rec.getInfo(info);
					if (recInfo != null) {
						net.minecraft.world.phys.Vec3 origPos = recInfo.startPos();
						net.minecraft.core.BlockPos basePos = net.minecraft.core.BlockPos.containing(origPos);
						int checkX = basePos.getX() + (int)rigidOffset.x;
						int checkZ = basePos.getZ() + (int)rigidOffset.z;

						net.minecraft.core.BlockPos surfacePos = info.getSourcePlayer().level().getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, new net.minecraft.core.BlockPos(checkX, 0, checkZ));
						net.minecraft.core.BlockPos floorPos = surfacePos.below();

						// Retain the rigid X/Z offset, but calculate a hyper-local Y offset for THIS actor!
						net.mt1006.mocap.api.v1.modifiers.MocapOffset localMocapOffset = new net.mt1006.mocap.api.v1.modifiers.MocapOffset(
							rigidOffset.x,
							floorPos.getY() + 1 - basePos.getY(),
							rigidOffset.z
						);

						MocapModifiers mod = el.getModifiers();
						mod = mod.withTransformations(mod.getTransformations().withOffset(localMocapOffset));
						data.elements.set(i, new net.mt1006.mocap.mocap.files.SceneData.Element(el.getName(), mod));
					}
				}
			}
		}
	}

	private static List<MocapPlayable> getPlayable(CommandInfo info, String name)
	{
		if (!name.startsWith("-"))
		{
			MocapPlayable playable = MocapPlayable.get(info, name);
			return playable != null ? List.of(playable) : List.of();
		}
		else
		{
			Collection<RecordingContext> contexts = RecordingManager.resolveContexts(info, name);
			if (contexts == null) { return List.of(); }

			List<MocapPlayable> list = new ArrayList<>();
			contexts.forEach((ctx) -> list.add(ActiveRecording.get(ctx)));
			return list;
		}
	}

	private static boolean stop(FullCommandInfo info)
	{
		try
		{
			Pair<String, String> idPair = CommandUtils.splitIdStr(info.getString("id"));
			return PlaybackManager.stop(info, idPair.getFirst(), idPair.getSecond());
		}
		catch (IllegalArgumentException e) { return info.sendException(e, "error.unable_to_get_argument"); }
	}

	private static int parseDuration(String str) {
		str = str.toLowerCase(java.util.Locale.ROOT);
		if (str.matches("^\\d+(\\.\\d+)?[smt]?$")) {
			try {
				double multiplier = 20.0;
				if (str.endsWith("s")) {
					str = str.substring(0, str.length() - 1);
				} else if (str.endsWith("m")) {
					multiplier = 1200.0;
					str = str.substring(0, str.length() - 1);
				} else if (str.endsWith("t")) {
					multiplier = 1.0;
					str = str.substring(0, str.length() - 1);
				}

				return (int) Math.round(Double.parseDouble(str) * multiplier);
			} catch (Exception ignored) {}
		}
		return 0;
	}

	private static boolean stopAll(CommandInfo info, boolean includeOthers)
	{
		PlaybackManager.stopAll(info, includeOthers ? null : info.getSourcePlayer());
		return true;
	}

	private static boolean modifiersAddTo(FullCommandInfo info)
	{
		try
		{
			String name = info.getString("scene_name");
			String toAdd = info.getString("to_add");
			return PlaybackManager.modifiersAddTo(info, name, toAdd);
		}
		catch (IllegalArgumentException e)
		{
			info.sendException(e, "error.unable_to_get_argument");
			return false;
		}
	}
}
