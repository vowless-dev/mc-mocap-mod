package net.mt1006.mocap.command.commands;

import com.google.common.collect.Iterables;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.mt1006.mocap.api.v1.controller.config.MocapPlayerNameHandling;
import net.mt1006.mocap.api.v1.io.CommandInfo;
import net.mt1006.mocap.api.v1.io.CommandOutput;
import net.mt1006.mocap.command.CommandSuggestions;
import net.mt1006.mocap.command.CommandUtils;
import net.mt1006.mocap.command.io.FullCommandInfo;
import net.mt1006.mocap.mocap.files.RecordingData;
import net.mt1006.mocap.mocap.files.RecordingFiles;
import net.mt1006.mocap.mocap.files.RecordingTrimmer;
import net.mt1006.mocap.mocap.playing.playable.RecordingFile;
import net.mt1006.mocap.utils.ImpersonateCompat;
import net.mt1006.mocap.utils.ProfileUtils;
import net.mt1006.mocap.utils.Utils;

import java.io.BufferedOutputStream;
import java.io.FileOutputStream;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public class RecordingsCommand
{
	public static LiteralArgumentBuilder<CommandSourceStack> getArgumentBuilder()
	{
		LiteralArgumentBuilder<CommandSourceStack> commandBuilder = Commands.literal("recordings");

		commandBuilder.then(Commands.literal("copy").then(CommandUtils.withInputAndStringArgument(RecordingsCommand::copy, CommandSuggestions::recording, "src_name", "dest_name")));
		commandBuilder.then(Commands.literal("rename").then(CommandUtils.withInputAndStringArgument(RecordingsCommand::rename, CommandSuggestions::recording, "old_name", "new_name")));
		commandBuilder.then(Commands.literal("remove").then(CommandUtils.withInputArgument(RecordingsCommand::remove, CommandSuggestions::recording, "name")));
		commandBuilder.then(Commands.literal("info").then(CommandUtils.withInputArgument(RecordingsCommand::info, CommandSuggestions::recording, "name")));
		commandBuilder.then(Commands.literal("list").executes(CommandUtils.command(RecordingsCommand::list)));
		commandBuilder.then(Commands.literal("disguise").then(CommandUtils.withInputAndStringArgument(RecordingsCommand::disguise, CommandSuggestions::recording, "name", "new_name")));

		commandBuilder.then(Commands.literal("trim").
				then(Commands.argument("name", StringArgumentType.string()).suggests(CommandSuggestions.of(CommandSuggestions::recording)).
				then(Commands.argument("new_name", StringArgumentType.string()).
				then(Commands.argument("start", StringArgumentType.word()).executes(CommandUtils.command(RecordingsCommand::trim)).
				then(Commands.argument("end", StringArgumentType.word()).executes(CommandUtils.command(RecordingsCommand::trim)))))));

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
		RecordingFile destFile = RecordingFile.get(info, info.getString("new_name"));
		if (srcFile == null || destFile == null) { return false; }
		if (!srcFile.exists()) { return info.sendFailure("recordings.failure.not_found"); }

		RecordingData data = new RecordingData();
		if (!data.load(info, srcFile)) { return info.sendFailure("recordings.info.failed"); }
		if (!RecordingTrimmer.isSupported(data)) { return info.sendFailure("recordings.trim.not_supported"); }

		String endStr = info.getNullableString("end");
		long start = CommandUtils.parseDuration(info.getString("start"));
		long end = endStr != null ? CommandUtils.parseDuration(endStr) : data.tickCount;
		if (start < 0 || end < 0) { return info.sendFailure("recordings.trim.wrong_time"); }

		end = Math.min(end, data.tickCount);
		if (start >= end) { return info.sendFailure("recordings.trim.empty", data.tickCount); }

		if (!RecordingFiles.save(info, destFile.getFile(), destFile.getName(), RecordingTrimmer.trim(data, start, end))) { return false; }
		return info.sendSuccess("recordings.trim.success", destFile.getName(), String.format(Locale.ROOT, "%.2f", (end - start) / 20.0));
	}

	public static boolean disguise(CommandOutput out, String recordingName, String newName) {
		RecordingFile file = RecordingFile.get(out, recordingName);
		if (file == null || !file.exists()) {
			out.sendFailure("recordings.failure.not_found");
			return false;
		}

		RecordingData data = new RecordingData();
		if (!data.load(out, file)) {
			out.sendFailure("recordings.failure.failed_to_load");
			return false;
		}

		ServerPlayer onlineTarget = null;
		if (out instanceof FullCommandInfo) {
			onlineTarget = ((FullCommandInfo)out).resolvePlayerByName(newName);
		}

		Property skinProp = null;
		if (onlineTarget != null) {
			GameProfile gp = ImpersonateCompat.getEditedProfile(onlineTarget).orElse(onlineTarget.getGameProfile());
			skinProp = Iterables.getFirst(gp.properties().get("textures"), null);
		} else {
			MinecraftServer server = null;
			if (out instanceof FullCommandInfo) server = ((FullCommandInfo)out).getServer();
			if (server != null) {
				ProfileUtils.Profile fetched = ProfileUtils.getProfile(server, MocapPlayerNameHandling.IGNORE_AND_REPLACE_CASING, newName, true);
				skinProp = fetched.skin;
			}
		}

		String value = skinProp != null ? skinProp.value() : null;
		String sig = skinProp != null ? skinProp.signature() : null;

		data.assignedProfile = new RecordingData.AssignedProfile(newName, onlineTarget != null ? onlineTarget.getUUID() : UUID.randomUUID(), value, sig);

		try {
			BufferedOutputStream stream = new BufferedOutputStream(new FileOutputStream(file.getFile()));
			data.save(stream);
			stream.close();
			out.sendSuccess("recordings.disguise.success", recordingName, newName);
			return true;
		} catch (java.io.IOException e) {
			out.sendException(e, "recording.save.error");
			return false;
		}
	}

	public static boolean list(CommandOutput out)
	{
		StringBuilder recordingsListStr = new StringBuilder();
		List<String> recordingsList = RecordingFiles.list();

		if (recordingsList == null)
		{
			recordingsListStr.append(" ").append(Utils.stringFromComponent("list.error"));
		}
		else if (!recordingsList.isEmpty())
		{
			recordingsList.forEach((name) -> recordingsListStr.append(" ").append(name));
		}
		else
		{
			recordingsListStr.append(" ").append(Utils.stringFromComponent("list.empty"));
		}

		return out.sendSuccess("recordings.list", new String(recordingsListStr));
	}
}
