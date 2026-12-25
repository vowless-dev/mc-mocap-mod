package net.mt1006.mocap.command.commands;

import net.minecraft.commands.arguments.StringArgument;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.datafixers.util.Pair;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.coordinates.Vec3Argument;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.mt1006.mocap.MocapMod;
import net.mt1006.mocap.api.v1.controller.config.MocapDimensionSource;
import net.mt1006.mocap.api.v1.controller.config.MocapPlaybackConfig;
import net.mt1006.mocap.api.v1.controller.config.MocapPlayerNameHandling;
import net.mt1006.mocap.api.v1.controller.playable.MocapPlayable;
import net.mt1006.mocap.api.v1.io.CommandInfo;
import net.mt1006.mocap.api.v1.modifiers.MocapModifiers;
import net.mt1006.mocap.api.v1.modifiers.MocapOffset;
import net.mt1006.mocap.api.v1.modifiers.MocapPlayerSkin;
import net.mt1006.mocap.api.v1.modifiers.MocapTime;
import net.mt1006.mocap.command.CommandSuggestions;
import net.mt1006.mocap.command.CommandUtils;
import net.mt1006.mocap.command.CommandsContext;
import net.mt1006.mocap.command.io.FullCommandInfo;
import net.mt1006.mocap.mocap.playing.PlaybackManager;
import net.mt1006.mocap.mocap.playing.PovManager;
import net.mt1006.mocap.mocap.playing.modifiers.PlaybackModifiers;
import net.mt1006.mocap.mocap.playing.playable.ActiveRecording;
import net.mt1006.mocap.mocap.recording.RecordingContext;
import net.mt1006.mocap.mocap.recording.RecordingManager;
import net.mt1006.mocap.utils.ProfileUtils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.LinkedHashSet;
import java.util.Random;
import java.util.Set;

public class PlaybackCommand
{
	private interface ReplayAction {
		void execute(FullCommandInfo info);
		boolean save(FullCommandInfo info, String sceneName);
	}
	private static final int MIN_PROFILES_TO_PRELOAD = 4, MAX_SCENE_DEPTH = 32;
	private static ReplayAction lastPlaybackReplay = null;

	public static LiteralArgumentBuilder<CommandSourceStack> getArgumentBuilder(CommandBuildContext buildContext)
	{
		LiteralArgumentBuilder<CommandSourceStack> commandBuilder = Commands.literal("playback");

		commandBuilder.then(Commands.literal("start").
			then(Commands.argument("name", StringArgument.string()).
				suggests(CommandSuggestions.of(CommandSuggestions::playable)).executes(CommandUtils.command(PlaybackCommand::start)).
			then(Commands.argument("start_tick", net.minecraft.commands.arguments.IntegerArgument.integer()).
				executes(CommandUtils.command(PlaybackCommand::start))).
			then(CommandUtils.playerArguments(buildContext, CommandUtils.command(PlaybackCommand::start)))));
		commandBuilder.then(Commands.literal("start_at").
			then(Commands.argument("name", StringArgument.string()).suggests(CommandSuggestions.of(CommandSuggestions::playable)).
			then(Commands.argument("pos", Vec3Argument.vec3(false)).executes(CommandUtils.command(PlaybackCommand::startAt)))));
		commandBuilder.then(Commands.literal("preview").
			then(Commands.argument("name", StringArgument.string()).suggests(CommandSuggestions.of(CommandSuggestions::playable)).
				executes(CommandUtils.command(PlaybackCommand::preview))));
		commandBuilder.then(Commands.literal("teleport_to").
			then(Commands.argument("id", StringArgument.string()).suggests(CommandSuggestions.of(CommandSuggestions::playbackId)).
				executes(CommandUtils.command(PlaybackCommand::teleportTo)).
			then(Commands.argument("actor", net.minecraft.commands.arguments.IntegerArgument.integer(1)).
				executes(CommandUtils.command(PlaybackCommand::teleportTo)))));
		commandBuilder.then(Commands.literal("pov").
			then(Commands.literal("start").
				then(Commands.argument("id", StringArgument.string()).suggests(CommandSuggestions.of(CommandSuggestions::playbackId)).
					executes(CommandUtils.command(PlaybackCommand::startPov)).
				then(Commands.argument("actor", net.minecraft.commands.arguments.IntegerArgument.integer(1)).
					executes(CommandUtils.command(PlaybackCommand::startPov))))).
			then(Commands.literal("stop").executes(CommandUtils.command(PovManager::stop))));
		commandBuilder.then(Commands.literal("pause").
			then(Commands.argument("id", StringArgument.string()).
				suggests(CommandSuggestions.of(CommandSuggestions::playbackId)).executes(CommandUtils.command(PlaybackCommand::pause))));
		commandBuilder.then(Commands.literal("stop").
			then(Commands.argument("id", StringArgument.string()).
				suggests(CommandSuggestions.of(CommandSuggestions::playbackId)).executes(CommandUtils.command(PlaybackCommand::stop))));
		commandBuilder.then(Commands.literal("stop_all").executes(CommandUtils.command((info) -> PlaybackCommand.stopAll(info, false))).
			then(Commands.literal("including_others").executes(CommandUtils.command((info) -> PlaybackCommand.stopAll(info, true)))).
			then(Commands.literal("excluding_others").executes(CommandUtils.command((info) -> PlaybackCommand.stopAll(info, false)))));
		commandBuilder.then(Commands.literal("loop").
			then(Commands.argument("name", StringArgument.string()).suggests(CommandSuggestions.of(CommandSuggestions::playable)).
				then(Commands.argument("loops", net.minecraft.commands.arguments.IntegerArgument.integer(1)).
					then(Commands.argument("interval", StringArgument.string()).
						executes(CommandUtils.command(PlaybackCommand::loop)).
						then(Commands.argument("randomize_skin", net.minecraft.commands.arguments.BooleanArgument.bool()).
							executes(CommandUtils.command(PlaybackCommand::loop)).
							then(Commands.argument("randomize_area_radius", net.minecraft.commands.arguments.IntegerArgument.integer(0)).
								executes(CommandUtils.command(PlaybackCommand::loop)).
																then(Commands.argument("strict_y", net.minecraft.commands.arguments.BooleanArgument.bool()).
									executes(CommandUtils.command(PlaybackCommand::loop)).
									then(Commands.argument("randomize_kills", net.minecraft.commands.arguments.BooleanArgument.bool()).
										executes(CommandUtils.command(PlaybackCommand::loop)).
										then(Commands.argument("start_delay", net.minecraft.commands.arguments.IntegerArgument.integer()).
												executes(CommandUtils.command(PlaybackCommand::loop)).
											// each loop copy i is moved i x (offset_x, offset_y, offset_z); jitter = random x/z shift per mocap, up to that many blocks
											then(Commands.argument("offset_x", net.minecraft.commands.arguments.DoubleArgument.doubleArg()).
												then(Commands.argument("offset_y", net.minecraft.commands.arguments.DoubleArgument.doubleArg()).
													then(Commands.argument("offset_z", net.minecraft.commands.arguments.DoubleArgument.doubleArg()).
														executes(CommandUtils.command(PlaybackCommand::loop)).
														then(Commands.argument("jitter", net.minecraft.commands.arguments.DoubleArgument.doubleArg(0.0)).
															executes(CommandUtils.command(PlaybackCommand::loop)))))))))))))));
		commandBuilder.then(Commands.literal("replay").executes(CommandUtils.command(PlaybackCommand::replay))
			.then(Commands.literal("save").then(Commands.argument("scene_name", StringArgument.string()).executes(CommandUtils.command(PlaybackCommand::replaySave)))));
		commandBuilder.then(Commands.literal("modifiers").
			then(CommandUtils.withModifiers(buildContext, Commands.literal("set"), CommandUtils.command(PlaybackManager::modifiersSet), false)).
			then(Commands.literal("list").executes(CommandUtils.command(PlaybackManager::modifiersList))).
			then(Commands.literal("reset").executes(CommandUtils.command(PlaybackManager::modifiersReset))).
			then(Commands.literal("add_to").
				then(Commands.argument("scene_name", StringArgument.string()).suggests(CommandSuggestions.of(CommandSuggestions::scene)).
				then(Commands.argument("to_add", StringArgument.string()).suggests(CommandSuggestions.of(CommandSuggestions::playable)).
					executes(CommandUtils.command(PlaybackCommand::modifiersAddTo))))));
		commandBuilder.then(Commands.literal("list").executes(CommandUtils.command(PlaybackManager::list)));
		commandBuilder.then(Commands.literal("re_randomize_scene").
				then(Commands.argument("scene_name", StringArgument.string()).suggests(CommandSuggestions.of(CommandSuggestions::scene)).
				executes(CommandUtils.command(PlaybackCommand::reRandomizeScene))));

		return commandBuilder;
	}

	private static boolean reRandomizeScene(FullCommandInfo info) {
		String sceneName = info.getString("scene_name");
		net.mt1006.mocap.mocap.playing.playable.SceneFile sceneFile = net.mt1006.mocap.mocap.playing.playable.SceneFile.get(info, sceneName);
		if (sceneFile == null) return false;

		net.mt1006.mocap.mocap.files.SceneData data = new net.mt1006.mocap.mocap.files.SceneData();
		if (!data.load(info, sceneFile)) return false;

		java.io.File listFile = new java.io.File(net.mt1006.mocap.mocap.files.Files.randomizeDirectory, "list.txt");
		if (!listFile.exists()) {
			info.sendFailure("scenes.randomize.list_not_found");
			return false;
		}

		java.util.List<String> randomizeNames = new java.util.ArrayList<>();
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

		int totalNeeded = data.elements.size();
		if (totalNeeded > randomizeNames.size()) {
			info.sendSuccessLiteral("§eWarning: Your scene has " + totalNeeded + " actors, but list.txt only has " + randomizeNames.size() + " names! Names WILL be duplicated to fill the gap.§r");
		}

		java.util.Collections.shuffle(randomizeNames);
		java.util.List<String> toFetch = new java.util.ArrayList<>();
		for (int i = 0; i < totalNeeded; i++) {
			if (i > 0 && i % randomizeNames.size() == 0) java.util.Collections.shuffle(randomizeNames);
			toFetch.add(randomizeNames.get(i % randomizeNames.size()));
		}

		for (int i = 0; i < data.elements.size(); i++) {
			net.mt1006.mocap.api.v1.controller.playable.MocapSceneElement el = data.elements.get(i);
			String pName = toFetch.get(i);
			MocapModifiers mod = el.getModifiers()
					.withPlayerName(pName)
					.withPlayerSkin(new net.mt1006.mocap.mocap.playing.modifiers.PlayerSkin(net.mt1006.mocap.api.v1.modifiers.MocapPlayerSkin.Source.FROM_PLAYER, pName));
			data.elements.set(i, new net.mt1006.mocap.mocap.files.SceneData.Element(el.getName(), mod));
		}

		boolean success = data.save(info, sceneFile, sceneName.substring(1), "success", "error");
		if (success) {
			info.sendSuccessLiteral("Successfully re-randomized " + totalNeeded + " actors in " + sceneName + ".");
		}
		return success;
	}

	private static boolean replay(FullCommandInfo info)
	{
		if (lastPlaybackReplay == null) {
			info.sendSuccessLiteral("§cNo previous playback found to replay!§r");
			return false;
		}
		lastPlaybackReplay.execute(info);
		return true;
	}

	private static boolean replaySave(FullCommandInfo info) {
		if (lastPlaybackReplay == null) {
			info.sendSuccessLiteral("§cNo previous playback found to save!§r");
			return false;
		}
		return lastPlaybackReplay.save(info, info.getString("scene_name"));
	}

	private static boolean loop(FullCommandInfo info)
	{
		String name = info.getString("name");
		int loops = info.getInteger("loops");
		int intervalTicks = Math.max(CommandUtils.parseDuration(info.getString("interval")), 0);
		boolean randomizeSkin = false;
		try { randomizeSkin = info.getBool("randomize_skin"); } catch (IllegalArgumentException ignored) {}
		int randomizeAreaRadius = 0;
		try { randomizeAreaRadius = info.getInteger("randomize_area_radius"); } catch (IllegalArgumentException ignored) {}
				boolean strictY = false;
		try { strictY = info.getBool("strict_y"); } catch (IllegalArgumentException ignored) {}
		boolean randomizeKills = false;
		try { randomizeKills = info.getBool("randomize_kills"); } catch (IllegalArgumentException ignored) {}
		int startDelay = 0;
		try { startDelay = info.getInteger("start_delay"); } catch (IllegalArgumentException ignored) {}
		LoopShift shift = LoopShift.NONE;
		try {
			double jitter = 0.0;
			try { jitter = info.getDouble("jitter"); } catch (IllegalArgumentException ignored) {}
			shift = new LoopShift(info.getDouble("offset_x"), info.getDouble("offset_y"), info.getDouble("offset_z"), jitter);
		} catch (IllegalArgumentException ignored) {}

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
				net.minecraft.world.phys.Vec3 centerPos = getPlayableCenterPos(info, playableList.get(0));
				if (centerPos == null) centerPos = info.getSourcePlayer().position();
				for (int i = 0; i < loops * playableList.size(); i++) {
					areaOffsets.add(findSafeSpawnOffset(info.getSourcePlayer().level(), centerPos, randomizeAreaRadius, random, strictY));
				}
			}

			MocapModifiers simpleModifiers = info.getSimpleModifiers(info);

			if (startDelay > 0) {
				simpleModifiers = simpleModifiers.withTimeModifiers(simpleModifiers.getTimeModifiers().withStartDelay(MocapTime.fromTicks(startDelay)));
			}

						boolean finalStrictY = strictY;
			boolean finalRandomizeSkin = randomizeSkin;
			int finalRandomizeAreaRadius = randomizeAreaRadius;
			int finalStartDelay = startDelay;
			MocapModifiers finalSimpleModifiers = simpleModifiers;
			boolean finalRandomizeKills = randomizeKills;
			LoopShift finalShift = shift;
			lastPlaybackReplay = new ReplayAction() {
				@Override public void execute(FullCommandInfo replayInfo) {
					executeLoop(replayInfo, name, loops, intervalTicks, finalRandomizeSkin, finalRandomizeAreaRadius, finalStrictY, finalRandomizeKills, toFetch, areaOffsets, finalSimpleModifiers, true, finalShift);
				}
				@Override public boolean save(FullCommandInfo saveInfo, String sceneName) {
					try {
						List<MocapPlayable> pList = getPlayable(saveInfo, name);
						if (pList.isEmpty()) return false;
						MocapModifiers finalModifiers = CommandsContext.getFinalModifiers(saveInfo.getSourcePlayer(), finalSimpleModifiers != null ? finalSimpleModifiers : PlaybackModifiers.DEFAULT);
						if (finalStartDelay > 0) {
							finalModifiers = finalModifiers.withTimeModifiers(finalModifiers.getTimeModifiers().withStartDelay(MocapTime.fromTicks(finalStartDelay)));
						}
						int[] sequenceIndex = new int[]{0};
						int[] offsetIndex = new int[]{0};
						Random saveRandom = new Random();
						net.mt1006.mocap.mocap.files.SceneData destScene = new net.mt1006.mocap.mocap.files.SceneData();
												for (int i = 0; i < loops; i++) {
							for (MocapPlayable playable : pList) {
																MocapModifiers iterModifiers = finalModifiers;
								iterModifiers = iterModifiers.withTimeModifiers(iterModifiers.getTimeModifiers().withStartDelay(MocapTime.fromTicks(i * intervalTicks).add(iterModifiers.getTimeModifiers().getStartDelay())));
																net.minecraft.world.phys.Vec3 offset = null;
								if (finalRandomizeAreaRadius > 0 && offsetIndex[0] < areaOffsets.size()) {
									offset = areaOffsets.get(offsetIndex[0]++);
									if (offset == null) continue;
								}
								appendPlayableToScene(saveInfo, playable, destScene, iterModifiers, finalRandomizeSkin, finalRandomizeKills, toFetch, sequenceIndex, offset, finalStrictY, finalShift.step(i), finalShift.jitter(), saveRandom);
							}
						}
						net.mt1006.mocap.mocap.playing.playable.SceneFile destFile = net.mt1006.mocap.mocap.playing.playable.SceneFile.get(saveInfo, sceneName);
						if (destFile == null) return false;
						boolean success = destScene.save(saveInfo, destFile, sceneName, "scenes.add_to.success", "scenes.add_to.error");
						if (success) {
							saveInfo.sendSuccessLiteral("Replay successfully saved to scene: ." + sceneName);
							CommandSuggestions.inputSet.add("." + sceneName);
						}
						return success;
					} catch (Exception e) { return saveInfo.sendException(e, "playback.start.error"); }
				}
						};
			executeLoop(info, name, loops, intervalTicks, randomizeSkin, randomizeAreaRadius, strictY, randomizeKills, toFetch, areaOffsets, simpleModifiers, false, shift);

			return true;
		} catch (Exception e) {
			return info.sendException(e, "playback.start.error");
		}
	}

			private static boolean isValidSpawnPosition(net.minecraft.server.level.ServerLevel level, net.minecraft.core.BlockPos pos) {
		if (!level.getBlockState(pos).getCollisionShape(level, pos).isEmpty()) return false;
		if (!level.getBlockState(pos.above()).getCollisionShape(level, pos.above()).isEmpty()) return false;
		if (level.getBlockState(pos.below()).getCollisionShape(level, pos.below()).isEmpty()) return false;
		return true;
	}

	private static net.minecraft.world.phys.Vec3 findSafeSpawnOffset(net.minecraft.server.level.ServerLevel level, net.minecraft.world.phys.Vec3 originalPos, int radius, Random random, boolean strictY) {
		if (radius <= 0) return net.minecraft.world.phys.Vec3.ZERO;
		net.minecraft.core.BlockPos basePos = net.minecraft.core.BlockPos.containing(originalPos);

		for (int attempts = 0; attempts < 1000; attempts++) {
			int offsetX = random.nextInt(radius * 2 + 1) - radius;
			int offsetZ = random.nextInt(radius * 2 + 1) - radius;
			int checkX = basePos.getX() + offsetX;
			int checkZ = basePos.getZ() + offsetZ;

			if (strictY) {
				net.minecraft.core.BlockPos checkPos = new net.minecraft.core.BlockPos(checkX, basePos.getY(), checkZ);
				if (isValidSpawnPosition(level, checkPos)) {
					return new net.minecraft.world.phys.Vec3(offsetX, 0, offsetZ);
				}
				continue;
			}

			int originalGroundY = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, basePos.getX(), basePos.getZ());
			int newGroundY = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, checkX, checkZ);

			// Maintain the exact relative floating height they had above the terrain!
			int offsetY = newGroundY - originalGroundY;
			return new net.minecraft.world.phys.Vec3(offsetX, offsetY, offsetZ);
		}
		return null;
	}

		private static void executeLoop(FullCommandInfo info, String name, int loops, int intervalTicks, boolean randomizeSkin, int randomizeAreaRadius, boolean strictY, boolean randomizeKills, java.util.List<String> toFetch, java.util.List<net.minecraft.world.phys.Vec3> areaOffsets, MocapModifiers simpleModifiers, boolean isReplay, LoopShift shift)
	{
		if (!isReplay && randomizeSkin) {
			java.util.List<String> uniqueToFetch = new java.util.ArrayList<>(new java.util.HashSet<>(toFetch));
			info.sendSuccessLiteral("Preloading " + uniqueToFetch.size() + " unique skins asynchronously...");

			new Thread(() -> {
				for (String pName : uniqueToFetch) {
					ProfileUtils.getProfile(info.getServer(), MocapPlayerNameHandling.IGNORE_CASING, pName, true);
					try { Thread.sleep(150); } catch (InterruptedException ignored) {}
				}
				info.getServer().execute(() -> runLoopExecution(info, name, loops, intervalTicks, randomizeSkin, randomizeAreaRadius, strictY, randomizeKills, toFetch, areaOffsets, simpleModifiers, shift));
			}).start();
		} else {
			runLoopExecution(info, name, loops, intervalTicks, randomizeSkin, randomizeAreaRadius, strictY, randomizeKills, toFetch, areaOffsets, simpleModifiers, shift);
		}
	}

	private static void runLoopExecution(FullCommandInfo info, String name, int loops, int intervalTicks, boolean randomizeSkin, int randomizeAreaRadius, boolean strictY, boolean randomizeKills, java.util.List<String> toFetch, java.util.List<net.minecraft.world.phys.Vec3> areaOffsets, MocapModifiers simpleModifiers, LoopShift shift)
	{
		try {
			List<MocapPlayable> playableList = getPlayable(info, name);
					if (playableList.isEmpty()) return;

					MocapModifiers finalModifiers = CommandsContext.getFinalModifiers(info.getSourcePlayer(), simpleModifiers != null ? simpleModifiers : PlaybackModifiers.DEFAULT);
					int[] sequenceIndex = new int[]{0};
					int[] offsetIndex = new int[]{0};
					Random shiftRandom = new Random();

					for (int i = 0; i < loops; i++) {
						net.minecraft.world.phys.Vec3 step = shift.step(i);
						for (MocapPlayable playable : playableList) {
														MocapModifiers iterModifiers = finalModifiers;
							MocapTime delayTime = MocapTime.fromTicks(i * intervalTicks).add(iterModifiers.getTimeModifiers().getStartDelay());
							iterModifiers = iterModifiers.withTimeModifiers(iterModifiers.getTimeModifiers().withStartDelay(delayTime));

														net.minecraft.world.phys.Vec3 offset = null;
							if (randomizeAreaRadius > 0 && offsetIndex[0] < areaOffsets.size()) {
								offset = areaOffsets.get(offsetIndex[0]++);
								if (offset == null) continue;
							}

														// If neither skin randomization nor area randomization is requested, just play it.
							if (!randomizeSkin && offset == null && randomizeAreaRadius <= 0 && !randomizeKills && !shift.active()) {
								playable.startPlayback(info, iterModifiers, MocapPlaybackConfig.createFromSettings(), false);
								continue;
							}

														// Completely custom in-memory randomized construction (Required for per-actor Y snapping and name isolation!)
							if (playable instanceof net.mt1006.mocap.mocap.playing.playable.SceneFile sceneFile) {
								net.mt1006.mocap.mocap.files.SceneData customScene = new net.mt1006.mocap.mocap.files.SceneData();
								appendPlayableToScene(info, sceneFile, customScene, iterModifiers, randomizeSkin, randomizeKills, toFetch, sequenceIndex, offset, strictY, step, shift.jitter(), shiftRandom);

								net.mt1006.mocap.mocap.playing.PlaybackDataManager dataManager = new net.mt1006.mocap.mocap.playing.PlaybackDataManager();
								// Load only the flattened recordings into the new manager
								for (net.mt1006.mocap.api.v1.controller.playable.MocapSceneElement el : customScene.elements) {
									net.mt1006.mocap.mocap.playing.playable.RecordingFile recFile = net.mt1006.mocap.mocap.playing.playable.RecordingFile.get(info, el.getName());
									if (recFile != null) dataManager.loadRecording(info, recFile);
								}

								net.mt1006.mocap.mocap.playing.playback.ScenePlayback playback = net.mt1006.mocap.mocap.playing.playback.ScenePlayback.start(
									info, true, dataManager, customScene, MocapPlaybackConfig.createFromSettings(), iterModifiers, null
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
								mod = shifted(mod, step, shift.jitter(), shiftRandom);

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

		int startTick = 0;
		try { startTick = info.getInteger("start_tick"); } catch (IllegalArgumentException ignored) {}
		int finalStartTick = startTick;

		lastPlaybackReplay = new ReplayAction() {
			@Override public void execute(FullCommandInfo replayInfo) { executeStart(replayInfo, name, finalStartTick, simpleModifiers); }
			@Override public boolean save(FullCommandInfo saveInfo, String sceneName) {
				try {
					net.mt1006.mocap.mocap.files.SceneData destScene = new net.mt1006.mocap.mocap.files.SceneData();
					MocapModifiers finalModifiers = CommandsContext.getFinalModifiers(saveInfo.getSourcePlayer(), simpleModifiers != null ? simpleModifiers : PlaybackModifiers.DEFAULT);
					List<MocapPlayable> playableList = getPlayable(saveInfo, name);
					if (playableList.isEmpty()) return false;
					for (MocapPlayable playable : playableList) {
						destScene.elements.add(new net.mt1006.mocap.mocap.files.SceneData.Element(playable.getName(), finalModifiers));
					}
					net.mt1006.mocap.mocap.playing.playable.SceneFile destFile = net.mt1006.mocap.mocap.playing.playable.SceneFile.get(saveInfo, sceneName);
					if (destFile == null) return false;
					boolean success = destScene.save(saveInfo, destFile, sceneName, "scenes.add_to.success", "scenes.add_to.error");
					if (success) {
						saveInfo.sendSuccessLiteral("Replay successfully saved to scene: ." + sceneName);
						CommandSuggestions.inputSet.add("." + sceneName);
					}
					return success;
				} catch (Exception e) { return saveInfo.sendException(e, "playback.start.error"); }
			}
		};
		return executeStart(info, name, startTick, simpleModifiers);
	}

	/** Downloading profiles blocks the server, so in case of bigger scenes they are downloaded before starting playback. */
	private static void collectProfilesToDownload(CommandInfo info, MocapPlayable playable, Set<String> names, int depth)
	{
		if (!(playable instanceof net.mt1006.mocap.mocap.playing.playable.SceneFile sceneFile) || depth > MAX_SCENE_DEPTH) { return; }
		net.mt1006.mocap.mocap.files.SceneData data = sceneFile.loadSceneData(net.mt1006.mocap.api.v1.io.CommandOutput.DUMMY);
		if (data == null) { return; }

		for (net.mt1006.mocap.api.v1.controller.playable.MocapSceneElement element : data.elements)
		{
			MocapPlayerSkin skin = element.getModifiers().getPlayerSkin();
			String profileName = switch (skin.getSource())
			{
				case FROM_PLAYER -> skin.getPath();
				case DEFAULT -> element.getModifiers().getPlayerName();
				default -> null;
			};
			if (profileName != null && ProfileUtils.requiresDownload(profileName)) { names.add(profileName); }

			if (element.getName().startsWith("."))
			{
				collectProfilesToDownload(info, net.mt1006.mocap.mocap.playing.playable.SceneFile.get(
						net.mt1006.mocap.api.v1.io.CommandOutput.DUMMY, element.getName()), names, depth + 1);
			}
		}
	}

	private static boolean executeStart(FullCommandInfo info, String name, int startTick, MocapModifiers simpleModifiers)
	{
		return executeStart(info, name, startTick, simpleModifiers, true);
	}

	private static boolean executeStart(FullCommandInfo info, String name, int startTick, MocapModifiers simpleModifiers, boolean preloadProfiles)
	{
		try
		{
			List<MocapPlayable> playableList = getPlayable(info, name);
			if (playableList.isEmpty()) { return false; }

			Set<String> toDownload = new LinkedHashSet<>();
			playableList.forEach((playable) -> collectProfilesToDownload(info, playable, toDownload, 0));
			if (toDownload.size() >= MIN_PROFILES_TO_PRELOAD && preloadProfiles
					&& MocapPlaybackConfig.createFromSettings().getPlayerNameHandling() != MocapPlayerNameHandling.DISABLE_LOADING_PROFILES)
			{
				info.sendSuccess("playback.start.loading_profiles", toDownload.size());
				ProfileUtils.preload(info.getServer(), toDownload, () -> executeStart(info, name, startTick, simpleModifiers, false));
				return true;
			}

			MocapModifiers finalModifiers = CommandsContext.getFinalModifiers(info.getSourcePlayer(), simpleModifiers);

			if (startTick < 0) {
				finalModifiers = finalModifiers.withTimeModifiers(finalModifiers.getTimeModifiers().withStartDelay(MocapTime.fromTicks(-startTick)));
			}

			int successes = 0;
			for (MocapPlayable playable : playableList)
			{
				// each playback should have own copy of config, as it's mutable
				net.mt1006.mocap.api.v1.controller.MocapPlaybackRoot root = playable.startPlayback(info, finalModifiers, MocapPlaybackConfig.createFromSettings(), false);
				if (root instanceof net.mt1006.mocap.mocap.playing.playback.PlaybackRoot pr) {
					if (startTick > 0) pr.fastForwardTo(startTick);
					successes++;
				}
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

	private static boolean startAt(FullCommandInfo info)
	{
		try
		{
			List<MocapPlayable> playableList = getPlayable(info, info.getString("name"));
			if (playableList.isEmpty()) { return false; }

			Vec3 startPos = getPlayableCenterPos(info, playableList.get(0));
			if (startPos == null) { return info.sendFailure("playback.start.error.load"); }

			Vec3 offset = Vec3Argument.getVec3(info.ctx, "pos").subtract(startPos);
			MocapModifiers modifiers = CommandsContext.getFinalModifiers(info.getSourcePlayer(), PlaybackModifiers.DEFAULT);
			modifiers = shifted(modifiers.withTransformations(modifiers.getTransformations().withOffset(MocapOffset.ZERO)), offset, 0.0, null);

			// position was given in the current dimension, so the one assigned to the recording has to be ignored
			MocapPlaybackConfig config = MocapPlaybackConfig.createFromSettings();
			config.setDimensionSource(MocapDimensionSource.CURRENT);

			boolean success = false;
			for (MocapPlayable playable : playableList) { success |= playable.startPlayback(info, modifiers, config.copy(), false) != null; }
			return success && info.sendSuccess("playback.start.success");
		}
		catch (Exception e) { return info.sendException(e, "playback.start.error"); }
	}

	private static boolean preview(FullCommandInfo info)
	{
		try
		{
			List<MocapPlayable> playableList = getPlayable(info, info.getString("name"));
			MocapModifiers modifiers = CommandsContext.getFinalModifiers(info.getSourcePlayer(), PlaybackModifiers.DEFAULT);

			MocapPlaybackConfig config = MocapPlaybackConfig.createFromSettings();
			config.setBlockInitialization(false);

			boolean success = false;
			for (MocapPlayable playable : playableList)
			{
				if (playable.startPlayback(info, modifiers, config.copy(), false) instanceof net.mt1006.mocap.mocap.playing.playback.PlaybackRoot root)
				{
					root.preview();
					success = true;
				}
			}
			return success && info.sendSuccess("playback.preview.success");
		}
		catch (Exception e) { return info.sendException(e, "playback.start.error"); }
	}

	private static boolean teleportTo(FullCommandInfo info)
	{
		try
		{
			int actor = 1;
			try { actor = info.getInteger("actor"); } catch (IllegalArgumentException ignored) {}

			ServerPlayer player = info.getSourcePlayer();
			if (player == null) { return info.sendFailure("failure.resolve_player"); }

			Pair<String, String> idPair = CommandUtils.splitIdStr(info.getString("id"));
			net.mt1006.mocap.mocap.playing.playback.PlaybackRoot playback = PlaybackManager.findPlayback(info, idPair.getFirst(), idPair.getSecond());
			if (playback == null) { return info.sendFailureWithTip("playback.stop.unable_to_find_playback"); }

			List<Entity> actors = playback.getActors();
			if (actor > actors.size()) { return info.sendFailure("playback.pov.wrong_actor", actors.size()); }

			Entity entity = actors.get(actor - 1);
			player.teleportTo((ServerLevel)entity.level(), entity.getX(), entity.getY(), entity.getZ(), Set.of(), entity.getYRot(), entity.getXRot(), true);
			return info.sendSuccess("playback.teleport_to.success");
		}
		catch (IllegalArgumentException e) { return info.sendException(e, "error.unable_to_get_argument"); }
	}

	private static boolean startPov(FullCommandInfo info)
	{
		try
		{
			int actor = 1;
			try { actor = info.getInteger("actor"); } catch (IllegalArgumentException ignored) {}

			Pair<String, String> idPair = CommandUtils.splitIdStr(info.getString("id"));
			return PovManager.start(info, PlaybackManager.findPlayback(info, idPair.getFirst(), idPair.getSecond()), actor);
		}
		catch (IllegalArgumentException e) { return info.sendException(e, "error.unable_to_get_argument"); }
	}

	private static net.minecraft.world.phys.Vec3 getPlayableCenterPos(CommandInfo info, MocapPlayable playable) {
		if (playable instanceof net.mt1006.mocap.mocap.playing.playable.RecordingFile recFile) {
			net.mt1006.mocap.mocap.playing.playable.RecordingFile.Info recInfo = recFile.getInfo(info);
			if (recInfo != null) return recInfo.startPos();
		} else if (playable instanceof net.mt1006.mocap.mocap.playing.playable.ActiveRecording activeRec) {
			net.mt1006.mocap.mocap.recording.RecordingContext ctx = activeRec.ctx;
			if (ctx != null) return ctx.data.startPos;
		} else if (playable instanceof net.mt1006.mocap.mocap.playing.playable.SceneFile sceneFile) {
			net.mt1006.mocap.mocap.files.SceneData sceneData = sceneFile.loadSceneData(info);
			if (sceneData != null && !sceneData.elements.isEmpty()) {
				MocapPlayable firstEl = MocapPlayable.get(info, sceneData.elements.get(0).getName());
				if (firstEl != null) return getPlayableCenterPos(info, firstEl);
			}
		}
		return null;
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

	private static MocapModifiers applyLocalTerrainSnapping(CommandInfo info, String recName, MocapModifiers mod, net.minecraft.world.phys.Vec3 rigidOffset, boolean strictY) {
		if (info.getSourcePlayer() == null) return mod;
		net.mt1006.mocap.mocap.playing.playable.RecordingFile rec = net.mt1006.mocap.mocap.playing.playable.RecordingFile.get(net.mt1006.mocap.api.v1.io.CommandOutput.LOGS, recName);
		if (rec != null) {
			net.mt1006.mocap.mocap.playing.playable.RecordingFile.Info recInfo = rec.getInfo(info);
			if (recInfo != null) {
				net.minecraft.world.phys.Vec3 origPos = recInfo.startPos();
				net.minecraft.core.BlockPos basePos = net.minecraft.core.BlockPos.containing(origPos);
				int checkX = basePos.getX() + (int)rigidOffset.x;
				int checkZ = basePos.getZ() + (int)rigidOffset.z;

								net.minecraft.server.level.ServerLevel level = info.getSourcePlayer().level();

				int offsetY = 0;
				if (strictY) {
					net.minecraft.core.BlockPos checkPos = new net.minecraft.core.BlockPos(checkX, basePos.getY(), checkZ);
					if (!isValidSpawnPosition(level, checkPos)) {
						return null;
					}
				} else {
					int originalGroundY = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, basePos.getX(), basePos.getZ());
					int newGroundY = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, checkX, checkZ);
					offsetY = newGroundY - originalGroundY;
				}

				net.mt1006.mocap.api.v1.modifiers.MocapOffset localMocapOffset = new net.mt1006.mocap.api.v1.modifiers.MocapOffset(
						rigidOffset.x,
						offsetY,
						rigidOffset.z
				);
				return mod.withTransformations(mod.getTransformations().withOffset(localMocapOffset));
			}
		}
		return mod;
	}

	/**
	 * A loop's grid step and per-mocap jitter (Fiforious 15-12): copy i of a loop is moved i x (x, y, z) - offset x 1 puts
	 * 10 loops at x 0, 1, 2...; jitter moves each mocap a random amount within +-jitter blocks on x and z (never y: nobody
	 * floats or sinks), so a crowd isn't on a perfect block grid. Applied after any terrain snapping, added to the offset
	 * the mocap already has. A mocap that ends up off the block grid has its block changes rounded to the nearest block.
	 */
	private record LoopShift(double x, double y, double z, double jitter)
	{
		static final LoopShift NONE = new LoopShift(0.0, 0.0, 0.0, 0.0);

		boolean active() { return x != 0.0 || y != 0.0 || z != 0.0 || jitter > 0.0; }

		net.minecraft.world.phys.Vec3 step(int i) { return new net.minecraft.world.phys.Vec3(x * i, y * i, z * i); }
	}

	private static MocapModifiers shifted(MocapModifiers mod, net.minecraft.world.phys.@org.jetbrains.annotations.Nullable Vec3 step, double jitter, @org.jetbrains.annotations.Nullable Random random)
	{
		double jx = jitter > 0.0 && random != null ? (random.nextDouble() * 2.0 - 1.0) * jitter : 0.0;
		double jz = jitter > 0.0 && random != null ? (random.nextDouble() * 2.0 - 1.0) * jitter : 0.0;
		double sx = step != null ? step.x : 0.0, sy = step != null ? step.y : 0.0, sz = step != null ? step.z : 0.0;
		if (sx == 0.0 && sy == 0.0 && sz == 0.0 && jx == 0.0 && jz == 0.0) return mod;
		net.mt1006.mocap.api.v1.modifiers.MocapOffset current = mod.getTransformations().getOffset();
		net.mt1006.mocap.api.v1.modifiers.MocapOffset moved = new net.mt1006.mocap.api.v1.modifiers.MocapOffset(current.x + sx + jx, current.y + sy, current.z + sz + jz);
		net.mt1006.mocap.api.v1.modifiers.MocapTransformations t = mod.getTransformations().withOffset(moved);
		// Off the block grid the mod drops every block a mocap places or breaks (Transformations.applyToBlockPos) unless
		// round_block_pos is on: then they go to the nearest block, at most half a block from the shifted mocap.
		if (!moved.isInt) t = t.withConfig(t.getConfig().withRoundBlockPos(true));
		return mod.withTransformations(t);
	}

	private static void appendPlayableToScene(CommandInfo info, MocapPlayable playable, net.mt1006.mocap.mocap.files.SceneData destScene, MocapModifiers baseModifiers, boolean randomizeSkin, boolean randomizeKills, java.util.List<String> toFetch, int[] sequenceIndex, net.minecraft.world.phys.Vec3 rigidOffset, boolean strictY) {
		appendPlayableToScene(info, playable, destScene, baseModifiers, randomizeSkin, randomizeKills, toFetch, sequenceIndex, rigidOffset, strictY, null, 0.0, null);
	}

		private static void appendPlayableToScene(CommandInfo info, MocapPlayable playable, net.mt1006.mocap.mocap.files.SceneData destScene, MocapModifiers baseModifiers, boolean randomizeSkin, boolean randomizeKills, java.util.List<String> toFetch, int[] sequenceIndex, net.minecraft.world.phys.Vec3 rigidOffset, boolean strictY, net.minecraft.world.phys.@org.jetbrains.annotations.Nullable Vec3 step, double jitter, @org.jetbrains.annotations.Nullable Random random) {
		if (playable instanceof net.mt1006.mocap.mocap.playing.playable.SceneFile sceneFile) {
			net.mt1006.mocap.mocap.files.SceneData data = sceneFile.loadSceneData(info);
			if (data != null) {
				for (net.mt1006.mocap.api.v1.controller.playable.MocapSceneElement el : data.elements) {
					MocapModifiers merged = el.getModifiers().mergeWithParent(baseModifiers);
					if (el.getName().startsWith(".")) {
						net.mt1006.mocap.mocap.playing.playable.SceneFile sub = net.mt1006.mocap.mocap.playing.playable.SceneFile.get(info, el.getName());
						if (sub != null) appendPlayableToScene(info, sub, destScene, merged, randomizeSkin, randomizeKills, toFetch, sequenceIndex, rigidOffset, strictY, step, jitter, random);
					} else {
						if (randomizeSkin && sequenceIndex[0] < toFetch.size()) {
							String pName = toFetch.get(sequenceIndex[0]++);
							merged = merged.withPlayerName(pName).withPlayerSkin(new net.mt1006.mocap.mocap.playing.modifiers.PlayerSkin(net.mt1006.mocap.api.v1.modifiers.MocapPlayerSkin.Source.FROM_PLAYER, pName));
							if (randomizeKills) {
								net.minecraft.world.scores.Scoreboard scoreboard = info.getServer().getScoreboard();
								net.minecraft.world.scores.Objective killsObj = scoreboard.getObjective("kills");
								if (killsObj == null) {
									killsObj = scoreboard.addObjective("kills", net.minecraft.world.scores.criteria.ObjectiveCriteria.DUMMY, net.minecraft.network.chat.Component.literal("Kills"), net.minecraft.world.scores.criteria.ObjectiveCriteria.RenderType.INTEGER, true, null);
								}
								int min = net.mt1006.mocap.mocap.settings.Settings.RANDOMIZE_KILLS_RANGE.val.getFirst();
								int max = net.mt1006.mocap.mocap.settings.Settings.RANDOMIZE_KILLS_RANGE.val.getSecond();
								int randomKills = min + new java.util.Random().nextInt(max - min + 1);
								scoreboard.getOrCreatePlayerScore(net.minecraft.world.scores.ScoreHolder.forNameOnly(pName), killsObj, true).set(randomKills);
								merged = merged.withKillsScore(randomKills);
							}
						}
												if (rigidOffset != null) {
							merged = applyLocalTerrainSnapping(info, el.getName(), merged, rigidOffset, strictY);
						}
						if (merged != null) merged = shifted(merged, step, jitter, random);
						if (merged != null) {
							destScene.elements.add(new net.mt1006.mocap.mocap.files.SceneData.Element(el.getName(), merged));
						}
					}
				}
			}
				} else {
			MocapModifiers merged = baseModifiers;
			if (randomizeSkin && sequenceIndex[0] < toFetch.size()) {
				String pName = toFetch.get(sequenceIndex[0]++);
				merged = merged.withPlayerName(pName).withPlayerSkin(new net.mt1006.mocap.mocap.playing.modifiers.PlayerSkin(net.mt1006.mocap.api.v1.modifiers.MocapPlayerSkin.Source.FROM_PLAYER, pName));
				if (randomizeKills) {
					net.minecraft.world.scores.Scoreboard scoreboard = info.getServer().getScoreboard();
					net.minecraft.world.scores.Objective killsObj = scoreboard.getObjective("kills");
					if (killsObj == null) {
						killsObj = scoreboard.addObjective("kills", net.minecraft.world.scores.criteria.ObjectiveCriteria.DUMMY, net.minecraft.network.chat.Component.literal("Kills"), net.minecraft.world.scores.criteria.ObjectiveCriteria.RenderType.INTEGER, true, null);
					}
					int min = net.mt1006.mocap.mocap.settings.Settings.RANDOMIZE_KILLS_RANGE.val.getFirst();
					int max = net.mt1006.mocap.mocap.settings.Settings.RANDOMIZE_KILLS_RANGE.val.getSecond();
					int randomKills = min + new java.util.Random().nextInt(max - min + 1);
					scoreboard.getOrCreatePlayerScore(net.minecraft.world.scores.ScoreHolder.forNameOnly(pName), killsObj, true).set(randomKills);
					merged = merged.withKillsScore(randomKills);
				}
			}
						if (rigidOffset != null) {
				merged = applyLocalTerrainSnapping(info, playable.getName(), merged, rigidOffset, strictY);
			}
			if (merged != null) merged = shifted(merged, step, jitter, random);
			if (merged != null) {
				destScene.elements.add(new net.mt1006.mocap.mocap.files.SceneData.Element(playable.getName(), merged));
			}
		}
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

		private static void applyTerrainSnapping(CommandInfo info, net.mt1006.mocap.mocap.playing.PlaybackDataManager dataManager, net.mt1006.mocap.mocap.playing.playable.SceneFile sceneFile, net.minecraft.world.phys.Vec3 rigidOffset, boolean strictY) {
		net.mt1006.mocap.mocap.files.SceneData data = dataManager.getScene(sceneFile);
		if (data == null || info.getSourcePlayer() == null) return;

		for (int i = 0; i < data.elements.size(); i++) {
			net.mt1006.mocap.api.v1.controller.playable.MocapSceneElement el = data.elements.get(i);
			if (el.getName().startsWith(".")) {
				net.mt1006.mocap.mocap.playing.playable.SceneFile sub = net.mt1006.mocap.mocap.playing.playable.SceneFile.get(net.mt1006.mocap.api.v1.io.CommandOutput.LOGS, el.getName());
				if (sub != null) applyTerrainSnapping(info, dataManager, sub, rigidOffset, strictY);
			} else {
				net.mt1006.mocap.mocap.playing.playable.RecordingFile rec = net.mt1006.mocap.mocap.playing.playable.RecordingFile.get(net.mt1006.mocap.api.v1.io.CommandOutput.LOGS, el.getName());
				if (rec != null) {
					net.mt1006.mocap.mocap.playing.playable.RecordingFile.Info recInfo = rec.getInfo(info);
					if (recInfo != null) {
						net.minecraft.world.phys.Vec3 origPos = recInfo.startPos();
						net.minecraft.core.BlockPos basePos = net.minecraft.core.BlockPos.containing(origPos);
						int checkX = basePos.getX() + (int)rigidOffset.x;
						int checkZ = basePos.getZ() + (int)rigidOffset.z;

												net.minecraft.server.level.ServerLevel level = info.getSourcePlayer().level();

						int offsetY = 0;
						boolean valid = true;
						if (strictY) {
							net.minecraft.core.BlockPos checkPos = new net.minecraft.core.BlockPos(checkX, basePos.getY(), checkZ);
							if (!isValidSpawnPosition(level, checkPos)) {
								valid = false;
							}
						} else {
							int originalGroundY = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, basePos.getX(), basePos.getZ());
							int newGroundY = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, checkX, checkZ);
							offsetY = newGroundY - originalGroundY;
						}

						if (valid) {
							net.mt1006.mocap.api.v1.modifiers.MocapOffset localMocapOffset = new net.mt1006.mocap.api.v1.modifiers.MocapOffset(
								rigidOffset.x,
								offsetY,
								rigidOffset.z
							);

							MocapModifiers mod = el.getModifiers();
							mod = mod.withTransformations(mod.getTransformations().withOffset(localMocapOffset));
							data.elements.set(i, new net.mt1006.mocap.mocap.files.SceneData.Element(el.getName(), mod));
						} else {
							data.elements.remove(i);
							i--;
						}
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

	private static boolean pause(FullCommandInfo info)
	{
		try {
			Pair<String, String> idPair = CommandUtils.splitIdStr(info.getString("id"));
			net.mt1006.mocap.mocap.playing.playback.PlaybackRoot playback = PlaybackManager.findPlayback(info, idPair.getFirst(), idPair.getSecond());
			if (playback == null) { return info.sendFailureWithTip("playback.stop.unable_to_find_playback"); }

			boolean isPaused = playback.togglePause();
			if (isPaused) {
				info.sendSuccessLiteral("Playback scene paused at " + playback.getCurrentTick() + " ticks.");
			} else {
				info.sendSuccessLiteral("Playback scene resumed from " + playback.getCurrentTick() + " ticks.");
			}
			return true;
		} catch (IllegalArgumentException e) { return info.sendException(e, "error.unable_to_get_argument"); }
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
