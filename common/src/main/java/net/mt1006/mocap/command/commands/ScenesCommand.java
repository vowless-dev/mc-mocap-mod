package net.mt1006.mocap.command.commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.datafixers.util.Pair;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.mt1006.mocap.api.v1.io.CommandOutput;
import net.mt1006.mocap.api.v1.modifiers.MocapModifiers;
import net.mt1006.mocap.api.v1.modifiers.MocapTime;
import net.mt1006.mocap.api.v1.controller.playable.MocapSceneElement;
import net.mt1006.mocap.api.v1.modifiers.MocapTimeModifiers;
import net.mt1006.mocap.command.CommandSuggestions;
import net.mt1006.mocap.command.CommandUtils;
import net.mt1006.mocap.command.io.FullCommandInfo;
import net.mt1006.mocap.mocap.files.RecordingFiles;
import net.mt1006.mocap.mocap.files.SceneData;
import net.mt1006.mocap.mocap.files.SceneFiles;
import net.mt1006.mocap.mocap.playing.modifiers.PlaybackModifiers;
import net.mt1006.mocap.mocap.playing.playable.RecordingFile;
import net.mt1006.mocap.mocap.playing.playable.SceneFile;
import net.mt1006.mocap.mocap.recording.RecordingManager;
import net.mt1006.mocap.utils.Utils;

import java.util.ArrayList;
import java.util.List;

public class ScenesCommand
{
	private static final Command<CommandSourceStack> COMMAND_ADD_TO = CommandUtils.command(ScenesCommand::addTo);

	public static LiteralArgumentBuilder<CommandSourceStack> getArgumentBuilder(CommandBuildContext buildContext)
	{
		LiteralArgumentBuilder<CommandSourceStack> commandBuilder = Commands.literal("scenes");

		commandBuilder.then(Commands.literal("add").then(CommandUtils.withStringArgument(SceneFiles::add, "name")));
		commandBuilder.then(Commands.literal("copy").then(CommandUtils.withInputAndStringArgument(ScenesCommand::copy, CommandSuggestions::scene, "src_name", "dest_name")));
		commandBuilder.then(Commands.literal("rename").then(CommandUtils.withInputAndStringArgument(ScenesCommand::rename, CommandSuggestions::scene, "old_name", "new_name")));
		commandBuilder.then(Commands.literal("remove").then(CommandUtils.withInputArgument(ScenesCommand::remove, CommandSuggestions::scene, "name")));
		commandBuilder.then(Commands.literal("add_to").
			then(Commands.argument("scene_name", StringArgumentType.string()).suggests(CommandSuggestions.of(CommandSuggestions::scene)).
			then(Commands.argument("to_add", StringArgumentType.string()).suggests(CommandSuggestions.of(CommandSuggestions::playable)).executes(CommandUtils.command(ScenesCommand::addToWithDefaultModifiers)).
			then(Commands.argument("wait_on_start", DoubleArgumentType.doubleArg(0.0)).executes(COMMAND_ADD_TO).
			then(CommandUtils.playerArguments(buildContext, COMMAND_ADD_TO))))));
		commandBuilder.then(Commands.literal("remove_from").
			then(CommandUtils.withTwoInputArguments(SceneFiles::removeElement, CommandSuggestions::scene, CommandSuggestions::sceneElement, "scene_name", "to_remove")));
		commandBuilder.then(Commands.literal("modify").
			then(CommandUtils.withModifiers(buildContext, Commands.argument("scene_name", StringArgumentType.string()).suggests(CommandSuggestions.of(CommandSuggestions::scene)), CommandUtils.command(ScenesCommand::modify), true).
			then(CommandUtils.withModifiers(buildContext, Commands.argument("to_modify", StringArgumentType.string()).
				suggests(CommandSuggestions.of(CommandSuggestions::sceneElement)), CommandUtils.command(ScenesCommand::modify), true))));
		commandBuilder.then(Commands.literal("info").then(CommandUtils.withStringArgument(SceneFiles::info, "scene_name").suggests(CommandSuggestions.of(CommandSuggestions::scene))).
			then(CommandUtils.withTwoInputArguments(SceneFiles::elementInfo, CommandSuggestions::scene, CommandSuggestions::sceneElement, "scene_name", "element_pos")));
		commandBuilder.then(Commands.literal("list").executes(CommandUtils.command(ScenesCommand::list)).
			then(CommandUtils.withInputArgument(SceneFiles::listElements, CommandSuggestions::scene, "scene_name")));
		commandBuilder.then(Commands.literal("randomize").
			then(Commands.argument("scene_name", StringArgumentType.string()).suggests(CommandSuggestions.of(CommandSuggestions::scene)).
				executes(CommandUtils.command(ScenesCommand::randomize)).
			then(Commands.argument("randomize_kills", com.mojang.brigadier.arguments.BoolArgumentType.bool()).
				executes(CommandUtils.command(ScenesCommand::randomize)))));
		commandBuilder.then(Commands.literal("exclude").
			then(Commands.literal("add").then(Commands.argument("player_name", StringArgumentType.string()).executes(CommandUtils.command(ScenesCommand::excludeAdd)))).
			then(Commands.literal("remove").then(Commands.argument("player_name", StringArgumentType.string()).executes(CommandUtils.command(ScenesCommand::excludeRemove)))).
			then(Commands.literal("list").executes(CommandUtils.command(ScenesCommand::excludeList))));
		commandBuilder.then(Commands.literal("copy_full").then(CommandUtils.withInputAndStringArgument(ScenesCommand::copy_full, CommandSuggestions::scene, "src_name", "dest_name")));

		return commandBuilder;
	}

	public static boolean randomize(FullCommandInfo info)
	{
		String sceneName = info.getString("scene_name");
		boolean randomizeKills = false;
		try { randomizeKills = info.getBool("randomize_kills"); } catch (IllegalArgumentException ignored) {}
		return SceneFiles.randomize(info, sceneName, randomizeKills);
	}

	public static boolean excludeAdd(FullCommandInfo info)
	{
		String name = info.getString("player_name");
		return SceneFiles.addToExcludeList(info, name);
	}

	public static boolean excludeRemove(FullCommandInfo info)
	{
		String name = info.getString("player_name");
		return SceneFiles.removeFromExcludeList(info, name);
	}

	public static boolean excludeList(FullCommandInfo info)
	{
		return SceneFiles.listExcludeList(info);
	}

	public static boolean copy(CommandOutput out, String srcName, String destName)
	{
		SceneFile srcFile = SceneFile.get(out, srcName);
		SceneFile destFile = SceneFile.get(out, destName);
		if (srcFile == null || destFile == null) { return false; }

		return srcFile.copy(out, destFile) != null;
	}

	public static boolean copy_full(CommandOutput out, String srcName, String destName)
	{
		SceneFile srcFile = SceneFile.get(out, srcName);
		SceneFile destFile = SceneFile.get(out, destName);
		if (srcFile == null || destFile == null) { return false; }

		if (destFile.exists()) {
			out.sendFailure("scenes.failure.already_exists");
			return false;
		}

		if (srcFile.copy(CommandOutput.LOGS, destFile) != null) {
			boolean result = updateSceneElementsRecursive(CommandOutput.LOGS, srcName, destName, destFile);
			if (result) {
				out.sendSuccess("scenes.copy.success");
				return true;
			} else {
				out.sendFailure("scenes.copy.failed");
				return false;
			}
		}

		out.sendFailure("scenes.copy.failed");
		return false;
	}

	private static boolean updateSceneElementsRecursive(CommandOutput out, String srcName, String destName, SceneFile destFile)
	{
		SceneData data = destFile.loadSceneData(out);
		if (data == null) { return false; }

		List<MocapSceneElement> newElements = new ArrayList<>();

		for (MocapSceneElement element : data.elements)
		{
			String origName = element.getName();
			if (origName.startsWith("-")) {
				newElements.add(element);
				continue;
			}

			boolean isScene = origName.startsWith(".");
			String cleanElement = isScene ? origName.substring(1) : origName;

			String newClean;
			if (cleanElement.startsWith(srcName)) {
				newClean = destName + cleanElement.substring(srcName.length());
			} else {
				int lastSlash = cleanElement.lastIndexOf('/');
				String baseName = lastSlash == -1 ? cleanElement : cleanElement.substring(lastSlash + 1);
				newClean = destName + "/" + baseName;
			}

			String newName = isScene ? "." + newClean : newClean;

			if (isScene) {
				SceneFile subSrc = SceneFile.get(out, cleanElement);
				SceneFile subDest = SceneFile.get(out, newClean);
				if (subSrc != null && subDest != null) {
					if (!subDest.exists()) {
						if (subSrc.copy(out, subDest) != null) {
							updateSceneElementsRecursive(out, cleanElement, newClean, subDest);
						}
					}
				}
			} else {
				RecordingFile recSrc = RecordingFile.get(out, cleanElement);
				RecordingFile recDest = RecordingFile.get(out, newClean);
				if (recSrc != null && recDest != null) {
					if (!recDest.exists()) {
						recSrc.copy(out, recDest);
					}
				}
			}

			newElements.add(element.withName(newName));
		}

		data.elements.clear();
		data.elements.addAll(newElements);
		return data.save(out, destFile, destName, "scenes.copy.success", "scenes.copy.failed");
	}

	public static boolean rename(CommandOutput out, String srcName, String destName)
	{
		SceneFile srcFile = SceneFile.get(out, srcName);
		SceneFile destFile = SceneFile.get(out, destName);
		if (srcFile == null || destFile == null) { return false; }

		return srcFile.rename(out, destFile) != null;
	}

	public static boolean remove(CommandOutput out, String name)
	{
		SceneFile file = SceneFile.get(out, name);
		return file != null && file.remove(out);
	}

	private static boolean addToWithDefaultModifiers(FullCommandInfo info)
	{
		// separated from addTo because it supports name pattern (adding multiple elements with single command)
		try
		{
			String name = info.getString("scene_name");
			String toAdd = info.getString("to_add");

			if (!toAdd.contains("*"))
			{
				SceneData.Element element = new SceneData.Element(toAdd, PlaybackModifiers.DEFAULT);
				return SceneFiles.addElement(info, name, element);
			}
			else
			{
				String[] parts = toAdd.split("\\*", -1);
				if (parts.length != 2)
				{
					info.sendFailure("scenes.add_to.multiple.invalid_pattern");
					return false;
				}

				//TODO: rely on file list
				List<String> playableList;
				if (toAdd.startsWith("."))
				{
					playableList = SceneFiles.list();
				}
				else if (toAdd.startsWith("-"))
				{
					playableList = new ArrayList<>();
					RecordingManager.allContexts().forEach((ctx) -> playableList.add(ctx.id.str));
				}
				else
				{
					playableList = RecordingFiles.list();
				}

				if (playableList == null) { return false; }
				int successes = 0, matched = 0;
				for (String str : playableList)
				{
					if (str.startsWith(parts[0]) && str.endsWith(parts[1]))
					{
						SceneData.Element element = new SceneData.Element(str, PlaybackModifiers.DEFAULT);
						successes += SceneFiles.addElement(CommandOutput.LOGS, name, element) ? 1 : 0;
						matched++;
					}
				}

				if (matched == 0) { info.sendFailure("scenes.add_to.multiple.not_found"); }
				else if (successes == matched) { info.sendSuccess("scenes.add_to.multiple.success"); }
				else { info.sendFailure("scenes.add_to.multiple.error"); }
				return (successes == matched && matched != 0);
			}
		}
		catch (IllegalArgumentException e) { return info.sendException(e, "error.unable_to_get_argument"); }
	}

	private static boolean addTo(FullCommandInfo info)
	{
		try
		{
			String name = info.getString("scene_name");
			String toAdd = info.getString("to_add");

			if (toAdd.contains("*"))
			{
				info.sendFailure("scenes.add_to.multiple.pattern_with_arguments");
				return false;
			}

			double waitOnStart = 0.0;
			try
			{
				waitOnStart = info.getDouble("wait_on_start");
			}
			catch (IllegalArgumentException ignore) {}

			MocapModifiers modifiers = info.getSimpleModifiers(info);
			if (modifiers == null) { return false; }

			MocapTimeModifiers timeModifiers = modifiers.getTimeModifiers().withWaitOnStart(MocapTime.fromSeconds(waitOnStart));
			SceneData.Element element = new SceneData.Element(toAdd, modifiers.withTimeModifiers(timeModifiers));
			return SceneFiles.addElement(info, name, element);
		}
		catch (IllegalArgumentException e) { return info.sendException(e, "error.unable_to_get_argument"); }
	}

	private static boolean modify(FullCommandInfo info)
	{
		try
		{
			String name = info.getString("scene_name");
			String toModify = info.getNullableString("to_modify");

			if (toModify == null) {
				return SceneFiles.modifyAll(info, name);
			} else {
				Pair<Integer, String> posPair = CommandUtils.splitPosStr(toModify);
				return SceneFiles.modify(info, name, posPair.getFirst(), posPair.getSecond());
			}
		}
		catch (IllegalArgumentException e)
		{
			info.sendException(e, "error.unable_to_get_argument");
			return false;
		}
	}

	public static boolean list(CommandOutput out)
	{
		StringBuilder scenesListStr = new StringBuilder();
		List<String> scenesList = SceneFiles.list();

		if (scenesList == null)
		{
			scenesListStr.append(" ").append(Utils.stringFromComponent("list.error"));
		}
		else if (!scenesList.isEmpty())
		{
			scenesList.forEach((name) -> scenesListStr.append(" ").append(name));
		}
		else
		{
			scenesListStr.append(" ").append(Utils.stringFromComponent("list.empty"));
		}

		return out.sendSuccess("scenes.list", new String(scenesListStr));
	}
}
