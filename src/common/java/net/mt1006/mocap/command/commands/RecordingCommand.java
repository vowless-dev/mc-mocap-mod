package net.mt1006.mocap.command.commands;

import java.util.Locale;
import net.mt1006.mocap.mocap.files.RecordingFiles;
import com.mojang.brigadier.Command;
//? if >=26.4 {
import net.minecraft.commands.arguments.StringArgument;
//?} elif <26.4 {
/*import com.mojang.brigadier.arguments.StringArgumentType;
*///?}
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.mt1006.mocap.api.v1.controller.config.MocapPlaybackConfig;
import net.mt1006.mocap.api.v1.controller.playable.MocapPlayable;
import net.mt1006.mocap.api.v1.io.CommandOutput;
import net.mt1006.mocap.api.v1.modifiers.MocapModifiers;
import net.mt1006.mocap.command.CommandSuggestions;
import net.mt1006.mocap.command.CommandUtils;
import net.mt1006.mocap.command.CommandsContext;
import net.mt1006.mocap.command.io.FullCommandInfo;
import net.mt1006.mocap.mocap.playing.modifiers.PlaybackModifiers;
import net.mt1006.mocap.mocap.playing.playable.RecordingFile;
import net.mt1006.mocap.mocap.recording.RecordingContext;
import net.mt1006.mocap.mocap.recording.RecordingManager;
import net.mt1006.mocap.mocap.recording.RecordingSource;
import net.mt1006.mocap.mocap.settings.Settings;

import java.util.Collection;
import java.util.List;

public class RecordingCommand
{
	private static final Command<CommandSourceStack> COMMAND_START = CommandUtils.command(RecordingCommand::start);

	public static LiteralArgumentBuilder<CommandSourceStack> getArgumentBuilder()
	{
		LiteralArgumentBuilder<CommandSourceStack> commandBuilder = Commands.literal("recording");

		commandBuilder.then(Commands.literal("start").executes(COMMAND_START).
				then(Commands.argument("player", EntityArgument.players()).suggests(CommandSuggestions.of(CommandSuggestions::onlinePlayers)).executes(COMMAND_START).
						//? if >=26.4 {
						then(Commands.argument("duration", StringArgument.string()).suggests(CommandSuggestions.of(CommandSuggestions::duration)).executes(COMMAND_START).
								then(Commands.argument("instant_save", StringArgument.string()).executes(COMMAND_START)))));
						//?} elif <26.4 {
						/*then(Commands.argument("duration", StringArgumentType.string()).suggests(CommandSuggestions.of(CommandSuggestions::duration)).executes(COMMAND_START).
								then(Commands.argument("instant_save", StringArgumentType.string()).executes(COMMAND_START)))));
						*///?}
		commandBuilder.then(Commands.literal("start_with").
				//? if >=26.4 {
				then(Commands.argument("playable", StringArgument.string()).suggests(CommandSuggestions.of(CommandSuggestions::playable)).
				//?} elif <26.4 {
				/*then(Commands.argument("playable", StringArgumentType.string()).suggests(CommandSuggestions.of(CommandSuggestions::playable)).
				*///?}
						executes(CommandUtils.command(RecordingCommand::startWith))));
		commandBuilder.then(Commands.literal("toggle").executes(CommandUtils.command(RecordingManager::toggle)));
		commandBuilder.then(Commands.literal("stop").executes(CommandUtils.command(RecordingCommand::stop)).
				//? if >=26.4 {
				then(Commands.argument("id", StringArgument.string()).suggests(CommandSuggestions.of(CommandSuggestions::currentlyRecorded)).executes(CommandUtils.command(RecordingCommand::stop))));
				//?} elif <26.4 {
				/*then(Commands.argument("id", StringArgumentType.string()).suggests(CommandSuggestions.of(CommandSuggestions::currentlyRecorded)).executes(CommandUtils.command(RecordingCommand::stop))));
				*///?}
		commandBuilder.then(Commands.literal("discard").executes(CommandUtils.command(RecordingCommand::discard)).
				//? if >=26.4 {
				then(Commands.argument("id", StringArgument.string()).suggests(CommandSuggestions.of(CommandSuggestions::currentlyRecorded)).executes(CommandUtils.command(RecordingCommand::discard))));
				//?} elif <26.4 {
				/*then(Commands.argument("id", StringArgumentType.string()).suggests(CommandSuggestions.of(CommandSuggestions::currentlyRecorded)).executes(CommandUtils.command(RecordingCommand::discard))));
				*///?}
		commandBuilder.then(Commands.literal("save").executes(CommandUtils.command(RecordingCommand::saveWithoutName)).then(CommandUtils.withStringArgument(RecordingCommand::saveAuto, "name").
				//? if >=26.4 {
				then(Commands.argument("id", StringArgument.string()).suggests(CommandSuggestions.of(CommandSuggestions::currentlyRecorded)).executes(CommandUtils.command(RecordingCommand::saveSpecific)))));
				//?} elif <26.4 {
				/*then(Commands.argument("id", StringArgumentType.string()).suggests(CommandSuggestions.of(CommandSuggestions::currentlyRecorded)).executes(CommandUtils.command(RecordingCommand::saveSpecific)))));
				*///?}
		commandBuilder.then(Commands.literal("list").executes(CommandUtils.command(RecordingCommand::list)).
				//? if >=26.4 {
				then(Commands.argument("id", StringArgument.string()).suggests(CommandSuggestions.of(CommandSuggestions::currentlyRecorded)).executes(CommandUtils.command(RecordingCommand::list))));
				//?} elif <26.4 {
				/*then(Commands.argument("id", StringArgumentType.string()).suggests(CommandSuggestions.of(CommandSuggestions::currentlyRecorded)).executes(CommandUtils.command(RecordingCommand::list))));
				*///?}

		return commandBuilder;
	}

	private static boolean start(FullCommandInfo info)
	{
		Collection<ServerPlayer> players = null;
		String instantSave = null;

		String playerNameArg = CommandUtils.getRawArgument(info.ctx, "player");

		if (playerNameArg != null)
		{
			ServerPlayer resolvedPlayer = info.resolvePlayerByName(playerNameArg);
			if (resolvedPlayer != null)
			{
				players = List.of(resolvedPlayer);
			}
			else
			{
				try
				{
					players = EntityArgument.getOptionalPlayers(info.ctx, "player");
				}
				catch (Exception e) {}

				if (players == null || players.isEmpty())
				{
					return info.sendFailure("recording.start.player_not_found");
				}
			}
		}
		else
		{
			Entity entity = info.getSourceEntity();
			if (!(entity instanceof ServerPlayer))
			{
				// "with_tip" variant contains tip but uses single message to fit in command blocks "previous output" box
				return info.sendFailure(Settings.SHOW_TIPS.val
						? "recording.start.player_not_specified.with_tip"
						: "recording.start.player_not_specified.no_tip");
			}
			players = List.of((ServerPlayer)entity);
		}

		String durationStr = info.getNullableString("duration");
		instantSave = info.getNullableString("instant_save");
		int maxDurationTicks = 0;

		if (durationStr != null) {
			int parsed = CommandUtils.parseDuration(durationStr);
			if (parsed > 0) {
				maxDurationTicks = parsed;
			} else {
				// If it fails to parse as a duration, they probably typed the name first and omitted duration!
				if (instantSave == null) {
					instantSave = durationStr;
				} else {
					info.sendFailure("error.unable_to_get_argument");
					return false;
				}
			}
		}

		RecordingSource source = RecordingSource.forCommand(info);
		int successes = 0;
		for (ServerPlayer player : players)
		{
			String instantSaveName = instantSave;
			if (instantSave != null && players.size() > 1) { instantSaveName = instantSave + "_" + player.getName().getString().toLowerCase(Locale.ROOT); }
			else if (instantSave == null && maxDurationTicks > 0) { instantSaveName = RecordingFiles.getFreeName(player.getName().getString()); }

			successes += (RecordingManager.startOrWait(info, player, source, instantSaveName, players.size() > 1, maxDurationTicks) != null) ? 1 : 0;
		}

		if (players.size() > 1)
		{
			if (successes == players.size()) { info.sendSuccess("recording.start.multiple_started.success"); }
			else if (successes > 0) { info.sendFailure("recording.start.multiple_started.partial_success"); }
			else { info.sendFailure("recording.start.error"); }
		}
		return (successes == players.size());
	}


	/** Starts recording and playback on the same tick, so new recording is synchronized with already existing ones. */
	private static boolean startWith(FullCommandInfo info)
	{
		MocapPlayable playable = MocapPlayable.get(info, info.getString("playable"));
		if (playable == null) { return false; }

		RecordingContext ctx = RecordingManager.startNow(info);
		if (ctx == null) { return false; }

		MocapModifiers modifiers = CommandsContext.getFinalModifiers(info.getSourcePlayer(), PlaybackModifiers.DEFAULT);
		if (playable.startPlayback(info, modifiers, MocapPlaybackConfig.createFromSettings(), false) != null) { return true; }

		// playback has already sent an error message
		ctx.stop(CommandOutput.DUMMY);
		ctx.discard();
		return false;
	}

	private static boolean stop(FullCommandInfo info)
	{
		return RecordingManager.stop(info, info.getNullableString("id"));
	}

	private static boolean discard(FullCommandInfo info)
	{
		return RecordingManager.discard(info, info.getNullableString("id"));
	}

	private static boolean saveAuto(FullCommandInfo info, String name)
	{
		return RecordingManager.save(info, null, name);
	}

	private static boolean saveWithoutName(FullCommandInfo info)
	{
		RecordingContext ctx = RecordingManager.resolveSingle(info, null);
		if (ctx == null) { return false; }

		String name = RecordingFiles.getFreeName(ctx.recordedPlayer.getName().getString());
		return RecordingManager.saveSingle(info, ctx, name, false) && info.sendSuccess("recording.save.saved_as", name);
	}

	/** Used by "/mocap record", which is a shorter version of "/mocap recording start" that only records its source. */
	public static boolean record(FullCommandInfo info)
	{
		ServerPlayer player = info.getSourcePlayer();
		if (player == null) { return info.sendFailure("failure.resolve_player"); }

		String name = info.getNullableString("name");
		if (name != null)
		{
			// it would be a waste to find it out after recording
			RecordingFile file = RecordingFile.get(info, name);
			if (file == null) { return false; }
			if (file.exists()) { return info.sendFailure("recordings.failure.already_exists"); }
		}
		return RecordingManager.startOrWait(info, player, RecordingSource.forCommand(info), name, false, 0) != null;
	}

	private static boolean saveSpecific(FullCommandInfo info)
	{
		String name = info.getNullableString("name");
		if (name == null) { return info.sendFailure("error.unable_to_get_argument"); }

		return RecordingManager.save(info, info.getNullableString("id"), name);
	}

	private static boolean list(FullCommandInfo info)
	{
		return RecordingManager.list(info, info.getNullableString("id"));
	}
}