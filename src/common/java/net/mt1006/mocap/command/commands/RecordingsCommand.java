package net.mt1006.mocap.command.commands;

import net.mt1006.mocap.command.ChatButtons;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
//? if >=26.4 {
import net.minecraft.commands.arguments.StringArgument;
//?} elif <26.4 {
/*import com.mojang.brigadier.arguments.StringArgumentType;
*///?}
import net.mt1006.mocap.api.v1.io.CommandInfo;
import net.mt1006.mocap.api.v1.io.CommandOutput;
import net.mt1006.mocap.command.CommandSuggestions;
import net.mt1006.mocap.command.CommandUtils;
import net.mt1006.mocap.command.io.FullCommandInfo;
import net.mt1006.mocap.mocap.files.RecordingData;
import net.mt1006.mocap.mocap.files.RecordingFiles;
import net.mt1006.mocap.mocap.files.RecordingTrimmer;
import net.mt1006.mocap.mocap.playing.playable.RecordingFile;
import net.mt1006.mocap.utils.Utils;

import java.util.List;
import java.util.Locale;

public class RecordingsCommand
{
	public static LiteralArgumentBuilder<CommandSourceStack> getArgumentBuilder()
	{
		LiteralArgumentBuilder<CommandSourceStack> commandBuilder = Commands.literal("recordings");

		commandBuilder.then(Commands.literal("copy").then(CommandUtils.withInputAndStringArgument(RecordingsCommand::copy, CommandSuggestions::recording, "src_name", "dest_name")));
		commandBuilder.then(Commands.literal("rename").then(CommandUtils.withInputAndStringArgument(RecordingsCommand::rename, CommandSuggestions::recording, "old_name", "new_name")));
		commandBuilder.then(Commands.literal("remove").then(CommandUtils.withInputArgument(RecordingsCommand::remove, CommandSuggestions::recording, "name")));
		commandBuilder.then(Commands.literal("delete").then(CommandUtils.withInputArgument(RecordingsCommand::remove, CommandSuggestions::recording, "name")));
		commandBuilder.then(Commands.literal("info").then(CommandUtils.withInputArgument(RecordingsCommand::info, CommandSuggestions::recording, "name")));
		commandBuilder.then(Commands.literal("list").executes(CommandUtils.command(RecordingsCommand::list)));

		commandBuilder.then(Commands.literal("trim").
				//? if >=26.4 {
				then(Commands.argument("name", StringArgument.string()).suggests(CommandSuggestions.of(CommandSuggestions::recording)).
				then(Commands.argument("start", StringArgument.word()).suggests(CommandSuggestions.of(CommandSuggestions::duration)).
				then(Commands.argument("end", StringArgument.word()).suggests(CommandSuggestions.of(CommandSuggestions::durationOrEnd)).executes(CommandUtils.command(RecordingsCommand::trim)).
				then(Commands.argument("new_name", StringArgument.string()).executes(CommandUtils.command(RecordingsCommand::trim)))))));
				//?} elif <26.4 {
				/*then(Commands.argument("name", StringArgumentType.string()).suggests(CommandSuggestions.of(CommandSuggestions::recording)).
				then(Commands.argument("start", StringArgumentType.word()).suggests(CommandSuggestions.of(CommandSuggestions::duration)).
				then(Commands.argument("end", StringArgumentType.word()).suggests(CommandSuggestions.of(CommandSuggestions::durationOrEnd)).executes(CommandUtils.command(RecordingsCommand::trim)).
				then(Commands.argument("new_name", StringArgumentType.string()).executes(CommandUtils.command(RecordingsCommand::trim)))))));
				*///?}

		return commandBuilder;
	}

	public static boolean copy(CommandOutput out, String srcName, String destName)
	{
		RecordingFile srcFile = RecordingFile.get(out, srcName);
		RecordingFile destFile = RecordingFile.get(out, destName);
		if (srcFile == null || destFile == null) { return false; }

		return srcFile.copy(out, destFile) != null;
	}

	public static boolean rename(CommandOutput out, String srcName, String destName)
	{
		RecordingFile srcFile = RecordingFile.get(out, srcName);
		RecordingFile destFile = RecordingFile.get(out, destName);
		if (srcFile == null || destFile == null) { return false; }

		return srcFile.rename(out, destFile) != null;
	}

	public static boolean remove(CommandOutput out, String name)
	{
		RecordingFile file = RecordingFile.get(out, name);
		return file != null && file.remove(out);
	}

	public static boolean info(CommandInfo info, String name)
	{
		return RecordingFiles.info(info, RecordingFile.get(info, name));
	}

	public static boolean trim(FullCommandInfo info)
	{
		RecordingFile srcFile = RecordingFile.get(info, info.getString("name"));
		if (srcFile == null) { return false; }
		if (!srcFile.exists()) { return info.sendFailure("recordings.failure.not_found"); }

		String newName = info.getNullableString("new_name");
		RecordingFile destFile = RecordingFile.get(info, newName != null ? newName : RecordingFiles.getFreeName(srcFile.getName() + "_trimmed"));
		if (destFile == null) { return false; }

		RecordingData data = new RecordingData();
		if (!data.load(info, srcFile)) { return info.sendFailure("recordings.info.failed"); }
		if (!RecordingTrimmer.isSupported(data)) { return info.sendFailure("recordings.trim.not_supported"); }

		long start = CommandUtils.parseDuration(info.getString("start"));
		long end = info.getString("end").equals("end") ? data.tickCount : CommandUtils.parseDuration(info.getString("end"));
		if (start < 0 || end < 0) { return info.sendFailure("recordings.trim.wrong_time"); }

		end = Math.min(end, data.tickCount);
		if (start >= end) { return info.sendFailure("recordings.trim.empty", data.tickCount); }

		if (!RecordingFiles.save(info, destFile.getFile(), destFile.getName(), RecordingTrimmer.trim(data, start, end))) { return false; }
		return info.sendSuccess("recordings.trim.success", destFile.getName(), String.format(Locale.ROOT, "%.2f", (end - start) / 20.0));
	}

	public static boolean list(CommandOutput out)
	{
		List<String> names = RecordingFiles.list();
		if (names == null) { return out.sendSuccess("recordings.list", " " + Utils.stringFromComponent("list.error")); }
		if (names.isEmpty()) { return out.sendSuccess("recordings.list", " " + Utils.stringFromComponent("list.empty")); }
		return out.sendSuccess("recordings.list", ChatButtons.playableList(names));
	}
}
