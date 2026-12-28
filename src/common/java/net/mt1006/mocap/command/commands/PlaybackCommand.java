package net.mt1006.mocap.command.commands;

import net.mt1006.mocap.mocap.files.NameList;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.datafixers.util.Pair;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
//? if >=26.4 {
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.commands.arguments.StringArgument;
//?} elif <26.4 {
/*import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
*///?}
import net.minecraft.commands.arguments.coordinates.Vec3Argument;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.mt1006.mocap.api.v1.controller.config.MocapDimensionSource;
import net.mt1006.mocap.api.v1.controller.config.MocapPlaybackConfig;
import net.mt1006.mocap.api.v1.controller.config.MocapPlayerNameHandling;
import net.mt1006.mocap.api.v1.controller.playable.MocapPlayable;
import net.mt1006.mocap.api.v1.controller.playable.MocapSceneElement;
import net.mt1006.mocap.api.v1.io.CommandInfo;
import net.mt1006.mocap.api.v1.io.CommandOutput;
import net.mt1006.mocap.api.v1.modifiers.*;
import net.mt1006.mocap.command.CommandSuggestions;
import net.mt1006.mocap.command.CommandUtils;
import net.mt1006.mocap.command.CommandsContext;
import net.mt1006.mocap.command.io.FullCommandInfo;
import net.mt1006.mocap.mocap.files.SceneData;
import net.mt1006.mocap.mocap.playing.PlaybackManager;
import net.mt1006.mocap.mocap.playing.PovManager;
import net.mt1006.mocap.mocap.playing.modifiers.PlaybackModifiers;
import net.mt1006.mocap.mocap.playing.playable.ActiveRecording;
import net.mt1006.mocap.mocap.playing.playable.RecordingFile;
import net.mt1006.mocap.mocap.playing.playable.SceneFile;
import net.mt1006.mocap.mocap.playing.playback.PlaybackRoot;
import net.mt1006.mocap.mocap.recording.RecordingContext;
import net.mt1006.mocap.mocap.recording.RecordingManager;
import net.mt1006.mocap.utils.ProfileUtils;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.function.Function;

public class PlaybackCommand
{
	private static final int MIN_PROFILES_TO_PRELOAD = 4, MAX_SCENE_DEPTH = 32;
	private record LastStart(String name, int startTick, MocapModifiers modifiers) {}
	private static final Map<String, LastStart> lastStarts = new HashMap<>();

	public static LiteralArgumentBuilder<CommandSourceStack> getArgumentBuilder(CommandBuildContext buildContext)
	{
		LiteralArgumentBuilder<CommandSourceStack> commandBuilder = Commands.literal("playback");

		commandBuilder.then(getStartBuilder(buildContext, "start"));
		commandBuilder.then(Commands.literal("start_at").
			//? if >=26.4 {
			then(Commands.argument("name", StringArgument.string()).suggests(CommandSuggestions.of(CommandSuggestions::playable)).
			//?} elif <26.4 {
			/*then(Commands.argument("name", StringArgumentType.string()).suggests(CommandSuggestions.of(CommandSuggestions::playable)).
			*///?}
			then(Commands.argument("pos", Vec3Argument.vec3(false)).executes(CommandUtils.command(PlaybackCommand::startAt)))));
		commandBuilder.then(Commands.literal("preview").
			//? if >=26.4 {
			then(Commands.argument("name", StringArgument.string()).suggests(CommandSuggestions.of(CommandSuggestions::playable)).
			//?} elif <26.4 {
			/*then(Commands.argument("name", StringArgumentType.string()).suggests(CommandSuggestions.of(CommandSuggestions::playable)).
			*///?}
				executes(CommandUtils.command(PlaybackCommand::preview))));
		commandBuilder.then(Commands.literal("replay").executes(CommandUtils.command(PlaybackCommand::replay)));
		commandBuilder.then(withPlaybackId(Commands.literal("teleport_to"), PlaybackCommand::teleportTo, true));
		commandBuilder.then(Commands.literal("pov").
			then(withPlaybackId(Commands.literal("start"), PlaybackCommand::startPov, true)).
			then(Commands.literal("stop").executes(CommandUtils.command(PovManager::stop))));
		commandBuilder.then(withPlaybackId(Commands.literal("pause"), PlaybackCommand::pause, false));
		commandBuilder.then(withPlaybackId(Commands.literal("stop"), PlaybackCommand::stop, false));
		commandBuilder.then(Commands.literal("stop_all").executes(CommandUtils.command((info) -> PlaybackCommand.stopAll(info, false))).
			then(Commands.literal("including_others").executes(CommandUtils.command((info) -> PlaybackCommand.stopAll(info, true)))).
			then(Commands.literal("excluding_others").executes(CommandUtils.command((info) -> PlaybackCommand.stopAll(info, false)))));
		commandBuilder.then(Commands.literal("modifiers").
			then(CommandUtils.withModifiers(buildContext, Commands.literal("set"), CommandUtils.command(PlaybackManager::modifiersSet), false)).
			then(Commands.literal("list").executes(CommandUtils.command(PlaybackManager::modifiersList))).
			then(Commands.literal("reset").executes(CommandUtils.command(PlaybackManager::modifiersReset))).
			then(Commands.literal("add_to").
				//? if >=26.4 {
				then(Commands.argument("scene_name", StringArgument.string()).suggests(CommandSuggestions.of(CommandSuggestions::scene)).
				then(Commands.argument("to_add", StringArgument.string()).suggests(CommandSuggestions.of(CommandSuggestions::playable)).
				//?} elif <26.4 {
				/*then(Commands.argument("scene_name", StringArgumentType.string()).suggests(CommandSuggestions.of(CommandSuggestions::scene)).
				then(Commands.argument("to_add", StringArgumentType.string()).suggests(CommandSuggestions.of(CommandSuggestions::playable)).
				*///?}
					executes(CommandUtils.command(PlaybackCommand::modifiersAddTo))))));
		commandBuilder.then(Commands.literal("list").executes(CommandUtils.command(PlaybackManager::list)));

		return commandBuilder;
	}

	/** Used by both "/mocap playback start" and its shorter version - "/mocap play". */
	public static LiteralArgumentBuilder<CommandSourceStack> getStartBuilder(CommandBuildContext buildContext, String literal)
	{
		return Commands.literal(literal).
			//? if >=26.4 {
			then(Commands.argument("name", StringArgument.string()).
			//?} elif <26.4 {
			/*then(Commands.argument("name", StringArgumentType.string()).
			*///?}
				suggests(CommandSuggestions.of(CommandSuggestions::playable)).executes(CommandUtils.command(PlaybackCommand::start)).
			//? if >=26.4 {
			then(Commands.argument("start_tick", IntegerArgument.integer()).executes(CommandUtils.command(PlaybackCommand::start))).
			//?} elif <26.4 {
			/*then(Commands.argument("start_tick", IntegerArgumentType.integer()).executes(CommandUtils.command(PlaybackCommand::start))).
			*///?}
			then(CommandUtils.playerArguments(buildContext, CommandUtils.command(PlaybackCommand::start))));
	}

	/** Playback id is optional, as usually there is only one playback. */
	private static LiteralArgumentBuilder<CommandSourceStack> withPlaybackId(LiteralArgumentBuilder<CommandSourceStack> builder,
																			 Function<FullCommandInfo, Boolean> function, boolean withActor)
	{
		//? if >=26.4 {
		ArgumentBuilder<CommandSourceStack, ?> idArgument = Commands.argument("id", StringArgument.string()).
		//?} elif <26.4 {
		/*ArgumentBuilder<CommandSourceStack, ?> idArgument = Commands.argument("id", StringArgumentType.string()).
		*///?}
				suggests(CommandSuggestions.of(CommandSuggestions::playbackId)).executes(CommandUtils.command(function));
		if (withActor)
		{
			//? if >=26.4 {
			idArgument.then(Commands.argument("actor", IntegerArgument.integer(1)).executes(CommandUtils.command(function)));
			//?} elif <26.4 {
			/*idArgument.then(Commands.argument("actor", IntegerArgumentType.integer(1)).executes(CommandUtils.command(function)));
			*///?}
		}
		return builder.executes(CommandUtils.command(function)).then(idArgument);
	}

	private static @Nullable PlaybackRoot resolvePlayback(FullCommandInfo info)
	{
		String id = info.getNullableString("id");
		PlaybackRoot playback;

		if (id == null)
		{
			List<PlaybackRoot> playbacks = PlaybackManager.findOwnOrOnly(info.getSourcePlayer());
			if (playbacks.size() > 1)
			{
				info.sendFailure("playback.stop.multiple_playbacks");
				PlaybackManager.list(info);
				return null;
			}
			playback = playbacks.isEmpty() ? null : playbacks.get(0);
			if (playback == null) { info.sendFailure("playback.list.empty"); }
			return playback;
		}

		try
		{
			Pair<String, String> idPair = CommandUtils.splitIdStr(id);
			playback = PlaybackManager.findPlayback(info, idPair.getFirst(), idPair.getSecond());
		}
		catch (NumberFormatException e) { playback = null; }

		if (playback == null) { info.sendFailureWithTip("playback.stop.unable_to_find_playback"); }
		return playback;
	}

	private static boolean replay(FullCommandInfo info)
	{
		LastStart lastStart = lastStarts.get(info.getSourceName());
		if (lastStart == null) { return info.sendFailure("playback.replay.nothing_to_replay"); }
		return executeStart(info, lastStart.name, lastStart.startTick, lastStart.modifiers);
	}

	private static boolean start(FullCommandInfo info)
	{
		String name = info.getNullableString("name");
		if (name == null) { return info.sendFailure("error.unable_to_get_argument"); }

		MocapModifiers modifiers = info.getSimpleModifiers(info);
		if (modifiers == null) { return false; }

		int startTick = 0;
		try { startTick = info.getInteger("start_tick"); } catch (IllegalArgumentException ignored) {}

		if (!executeStart(info, name, startTick, modifiers)) { return false; }
		lastStarts.put(info.getSourceName(), new LastStart(name, startTick, modifiers));
		return true;
	}

	/** Downloading profiles blocks the server, so in case of bigger scenes they are downloaded before starting playback. */
	private static void collectProfilesToDownload(CommandInfo info, MocapPlayable playable, Set<String> names, int depth)
	{
		if (!(playable instanceof SceneFile sceneFile) || depth > MAX_SCENE_DEPTH) { return; }
		SceneData data = sceneFile.loadSceneData(CommandOutput.DUMMY);
		if (data == null) { return; }

		for (MocapSceneElement element : data.elements)
		{
			MocapPlayerSkin skin = element.getModifiers().getPlayerSkin();
			String profileName = switch (skin.getSource())
			{
				case FROM_PLAYER -> skin.getPath();
				case DEFAULT -> element.getModifiers().getPlayerName();
				default -> null;
			};
			NameList nameList = NameList.isList(profileName) ? NameList.load(profileName) : null;
			if (nameList != null) { nameList.getNames().stream().filter(ProfileUtils::requiresDownload).forEach(names::add); }
			else if (profileName != null && !NameList.isList(profileName) && ProfileUtils.requiresDownload(profileName)) { names.add(profileName); }

			if (element.getName().startsWith("."))
			{
				collectProfilesToDownload(info, SceneFile.get(
						CommandOutput.DUMMY, element.getName()), names, depth + 1);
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

			if (startTick < 0)
			{
				finalModifiers = finalModifiers.withTimeModifiers(finalModifiers.getTimeModifiers().withStartDelay(MocapTime.fromTicks(-startTick)));
			}

			int successes = 0;
			for (MocapPlayable playable : playableList)
			{
				// each playback should have own copy of config, as it's mutable
				if (playable.startPlayback(info, finalModifiers, MocapPlaybackConfig.createFromSettings(), false) instanceof PlaybackRoot root)
				{
					if (startTick > 0) { root.fastForwardTo(startTick); }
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
		catch (Exception e) { return info.sendException(e, "playback.start.error"); }
	}

	private static @Nullable Vec3 getStartPos(CommandInfo info, MocapPlayable playable, int depth)
	{
		if (depth > MAX_SCENE_DEPTH) { return null; }
		if (playable instanceof RecordingFile recordingFile)
		{
			RecordingFile.Info recordingInfo = recordingFile.getInfo(info);
			return recordingInfo != null ? recordingInfo.startPos() : null;
		}
		if (playable instanceof ActiveRecording activeRecording) { return activeRecording.ctx.data.startPos; }
		if (!(playable instanceof SceneFile sceneFile)) { return null; }

		SceneData data = sceneFile.loadSceneData(info);
		if (data == null || data.elements.isEmpty()) { return null; }

		MocapSceneElement first = data.elements.get(0);
		MocapPlayable firstPlayable = MocapPlayable.get(info, first.getName());
		return firstPlayable != null ? getStartPos(info, firstPlayable, depth + 1) : null;
	}

	private static boolean startAt(FullCommandInfo info)
	{
		try
		{
			List<MocapPlayable> playableList = getPlayable(info, info.getString("name"));
			if (playableList.isEmpty()) { return false; }

			Vec3 startPos = getStartPos(info, playableList.get(0), 0);
			if (startPos == null) { return info.sendFailure("playback.start.error.load"); }

			Vec3 offset = Vec3Argument.getVec3(info.ctx, "pos").subtract(startPos);
			MocapModifiers modifiers = CommandsContext.getFinalModifiers(info.getSourcePlayer(), PlaybackModifiers.DEFAULT);

			MocapTransformations transformations = modifiers.getTransformations().withOffset(new MocapOffset(offset.x, offset.y, offset.z));
			if (!transformations.getOffset().isInt)
			{
				// without it blocks aren't placed when the position isn't aligned to the block grid
				transformations = transformations.withConfig(transformations.getConfig().withRoundBlockPos(true));
			}
			modifiers = modifiers.withTransformations(transformations);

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
				if (playable.startPlayback(info, modifiers, config.copy(), false) instanceof PlaybackRoot root)
				{
					root.preview();
					success = true;
				}
			}
			return success && info.sendSuccess("playback.preview.success");
		}
		catch (Exception e) { return info.sendException(e, "playback.start.error"); }
	}

	private static int getActorNumber(FullCommandInfo info)
	{
		try { return info.getInteger("actor"); }
		catch (IllegalArgumentException e) { return 1; }
	}

	private static boolean teleportTo(FullCommandInfo info)
	{
		ServerPlayer player = info.getSourcePlayer();
		if (player == null) { return info.sendFailure("failure.resolve_player"); }

		PlaybackRoot playback = resolvePlayback(info);
		if (playback == null) { return false; }

		int actor = getActorNumber(info);
		List<Entity> actors = playback.getActors();
		if (actor > actors.size()) { return info.sendFailure("playback.pov.wrong_actor", actors.size()); }

		Entity entity = actors.get(actor - 1);
		//? if >=1.21.3 {
		player.teleportTo((ServerLevel)entity.level(), entity.getX(), entity.getY(), entity.getZ(), Set.of(), entity.getYRot(), entity.getXRot(), true);
		//?} elif <1.21.3 {
		/*player.teleportTo((ServerLevel)entity.level(), entity.getX(), entity.getY(), entity.getZ(), Set.of(), entity.getYRot(), entity.getXRot());
		*///?}
		return info.sendSuccess("playback.teleport_to.success");
	}

	private static boolean startPov(FullCommandInfo info)
	{
		PlaybackRoot playback = resolvePlayback(info);
		return playback != null && PovManager.start(info, playback, getActorNumber(info));
	}

	private static List<MocapPlayable> getPlayable(CommandInfo info, String name)
	{
		if (name.startsWith("-"))
		{
			Collection<RecordingContext> contexts = RecordingManager.resolveContexts(info, name);
			if (contexts == null) { return List.of(); }

			List<MocapPlayable> list = new ArrayList<>();
			contexts.forEach((ctx) -> list.add(ActiveRecording.get(ctx)));
			return list;
		}

		String existingName = CommandUtils.findPlayable(info, name);
		MocapPlayable playable = existingName != null ? MocapPlayable.get(info, existingName) : null;
		return playable != null ? List.of(playable) : List.of();
	}

	private static boolean pause(FullCommandInfo info)
	{
		PlaybackRoot playback = resolvePlayback(info);
		if (playback == null) { return false; }

		boolean isPaused = playback.togglePause();
		return info.sendSuccess(isPaused ? "playback.pause.paused" : "playback.pause.resumed", playback.getCurrentTick());
	}

	private static boolean stop(FullCommandInfo info)
	{
		PlaybackRoot playback = resolvePlayback(info);
		if (playback == null) { return false; }

		playback.stop();
		return info.sendSuccess("playback.stop.success");
	}

	private static boolean stopAll(CommandInfo info, boolean includeOthers)
	{
		PlaybackManager.stopAll(info, includeOthers ? null : info.getSourcePlayer());
		return true;
	}

	private static boolean modifiersAddTo(FullCommandInfo info)
	{
		try { return PlaybackManager.modifiersAddTo(info, info.getString("scene_name"), info.getString("to_add")); }
		catch (IllegalArgumentException e) { return info.sendException(e, "error.unable_to_get_argument"); }
	}
}
