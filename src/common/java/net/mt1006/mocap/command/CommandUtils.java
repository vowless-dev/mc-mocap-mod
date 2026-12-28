package net.mt1006.mocap.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.mt1006.mocap.mocap.settings.Settings;
import net.mt1006.mocap.mocap.settings.AddonSettings;
import org.apache.commons.lang3.StringUtils;
import net.mt1006.mocap.api.v1.io.CommandOutput;
import com.mojang.brigadier.Command;
//? if >=26.4 {
import net.minecraft.commands.arguments.BooleanArgument;
import net.minecraft.commands.arguments.DoubleArgument;
import net.minecraft.commands.arguments.StringArgument;
//?} elif <26.4 {
/*import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
*///?}
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.context.ParsedCommandNode;
import com.mojang.datafixers.util.Pair;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.NbtTagArgument;
import net.minecraft.commands.arguments.ResourceArgument;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.mt1006.mocap.utils.Utils;
import net.mt1006.mocap.command.io.FullCommandInfo;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Locale;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class CommandUtils
{
	private static final Pattern DURATION_PATTERN = Pattern.compile("(\\d+(?:\\.\\d+)?)([smt]?)");

	public static ArgumentBuilder<CommandSourceStack, ?> playerNameArgument(Command<CommandSourceStack> command)
	{
		//? if >=26.4 {
		return Commands.argument("player_name", StringArgument.string()).suggests(CommandSuggestions.of(CommandSuggestions::playerNames)).executes(command);
		//?} elif <26.4 {
		/*return Commands.argument("player_name", StringArgumentType.string()).suggests(CommandSuggestions.of(CommandSuggestions::playerNames)).executes(command);
		*///?}
	}

	public static ArgumentBuilder<CommandSourceStack, ?> playerArguments(CommandBuildContext buildContext, Command<CommandSourceStack> command)
	{
		return withModelArguments(buildContext, playerNameArgument(command), command, true);
	}

	public static ArgumentBuilder<CommandSourceStack, ?> withModelArguments(CommandBuildContext buildContext, ArgumentBuilder<CommandSourceStack, ?> builder,
																			Command<CommandSourceStack> command, boolean simpleModifiersMode)
	{
		String prefix = simpleModifiersMode ? "skin_" : "";

		//? if >=26.4 {
		builder.then(Commands.literal(prefix + "from_player").then(Commands.argument("skin_player_name", StringArgument.greedyString()).suggests(CommandSuggestions.of(CommandSuggestions::onlinePlayers)).executes(command)));
		//?} elif <26.4 {
		/*builder.then(Commands.literal(prefix + "from_player").then(Commands.argument("skin_player_name", StringArgumentType.greedyString()).suggests(CommandSuggestions.of(CommandSuggestions::onlinePlayers)).executes(command)));
		*///?}
		builder.then(Commands.literal(prefix + "from_file").
			//? if >=26.4 {
			then(Commands.argument("skin_filename", StringArgument.greedyString()).suggests(CommandSuggestions.of(CommandSuggestions::skinFile)).executes(command)));
		builder.then(Commands.literal(prefix + "from_mineskin").then(Commands.argument("mineskin_url", StringArgument.greedyString()).executes(command)));
			//?} elif <26.4 {
			/*then(Commands.argument("skin_filename", StringArgumentType.greedyString()).suggests(CommandSuggestions.of(CommandSuggestions::skinFile)).executes(command)));
		builder.then(Commands.literal(prefix + "from_mineskin").then(Commands.argument("mineskin_url", StringArgumentType.greedyString()).executes(command)));
			*///?}

		if (!simpleModifiersMode)
		{
			builder.then(Commands.literal("default").executes(command));
		}
		else
		{
			builder.then(Commands.literal("player_as_entity").
				//? if >=26.4 {
				then(Commands.argument("entity", ResourceArgument.resource(Registries.ENTITY_TYPE)).executes(command).
				//?} elif <26.4 {
				/*then(Commands.argument("entity", ResourceArgument.resource(buildContext, Registries.ENTITY_TYPE)).executes(command).
				*///?}
				then(Commands.argument("nbt", NbtTagArgument.nbtTag()).executes(command))));
		}
		return builder;
	}

	public static ArgumentBuilder<CommandSourceStack, ?> withModifiers(CommandBuildContext buildContext,
																	   ArgumentBuilder<CommandSourceStack, ?> builder,
																	   Command<CommandSourceStack> command, boolean isScene)
	{
		builder.then(Commands.literal("time").
			//? if >=26.4 {
			then(Commands.literal("start_delay").then(Commands.argument("seconds", DoubleArgument.doubleArg(0.0)).executes(command))).
			then(Commands.literal("wait_on_start").then(Commands.argument("seconds", DoubleArgument.doubleArg(0.0)).executes(command))).
			then(Commands.literal("wait_on_end").then(Commands.argument("seconds", DoubleArgument.doubleArg(0.0)).executes(command))).
			//?} elif <26.4 {
			/*then(Commands.literal("start_delay").then(Commands.argument("seconds", DoubleArgumentType.doubleArg(0.0)).executes(command))).
			then(Commands.literal("wait_on_start").then(Commands.argument("seconds", DoubleArgumentType.doubleArg(0.0)).executes(command))).
			then(Commands.literal("wait_on_end").then(Commands.argument("seconds", DoubleArgumentType.doubleArg(0.0)).executes(command))).
			*///?}
			then(Commands.literal("wait_for_parent_end").
				//? if >=26.4 {
				then(Commands.argument("wait_for_parent_end", BooleanArgument.bool()).executes(command))).
				//?} elif <26.4 {
				/*then(Commands.argument("wait_for_parent_end", BoolArgumentType.bool()).executes(command))).
				*///?}
			then(Commands.literal("loop").
				//? if >=26.4 {
				then(Commands.argument("loop", BooleanArgument.bool()).executes(command))).
				//?} elif <26.4 {
				/*then(Commands.argument("loop", BoolArgumentType.bool()).executes(command))).
				*///?}
			then(Commands.literal("speed").
				//? if >=26.4 {
				then(Commands.argument("speed", DoubleArgument.doubleArg(0.01, 20.0)).executes(command))));
				//?} elif <26.4 {
				/*then(Commands.argument("speed", DoubleArgumentType.doubleArg(0.01, 20.0)).executes(command))));
				*///?}
		builder.then(Commands.literal("transformations").
			then(Commands.literal("rotation").
				//? if >=26.4 {
				then(Commands.argument("deg", DoubleArgument.doubleArg()).executes(command))).
				//?} elif <26.4 {
				/*then(Commands.argument("deg", DoubleArgumentType.doubleArg()).executes(command))).
				*///?}
			then(Commands.literal("mirror").
				then(Commands.literal("none").executes(command)).
				then(Commands.literal("x").executes(command)).
				then(Commands.literal("z").executes(command)).
				then(Commands.literal("xz").executes(command))).
			then(Commands.literal("scale").
				then(Commands.literal("of_player").
					//? if >=26.4 {
					then(Commands.argument("scale", DoubleArgument.doubleArg(0.0)).executes(command))).
					//?} elif <26.4 {
					/*then(Commands.argument("scale", DoubleArgumentType.doubleArg(0.0)).executes(command))).
					*///?}
				then(Commands.literal("of_scene").
					//? if >=26.4 {
					then(Commands.argument("scale", DoubleArgument.doubleArg(0.0)).executes(command)))).
					//?} elif <26.4 {
					/*then(Commands.argument("scale", DoubleArgumentType.doubleArg(0.0)).executes(command)))).
					*///?}
			then(Commands.literal("offset").
				//? if >=26.4 {
				then(Commands.argument("offset_x", DoubleArgument.doubleArg()).
				then(Commands.argument("offset_y", DoubleArgument.doubleArg()).
				then(Commands.argument("offset_z", DoubleArgument.doubleArg()).executes(command))))).
				//?} elif <26.4 {
				/*then(Commands.argument("offset_x", DoubleArgumentType.doubleArg()).
				then(Commands.argument("offset_y", DoubleArgumentType.doubleArg()).
				then(Commands.argument("offset_z", DoubleArgumentType.doubleArg()).executes(command))))).
				*///?}
			then(Commands.literal("config").
				then(Commands.literal("round_block_pos").
					//? if >=26.4 {
					then(Commands.argument("round", BooleanArgument.bool()).executes(command))).
					//?} elif <26.4 {
					/*then(Commands.argument("round", BoolArgumentType.bool()).executes(command))).
					*///?}
				then(Commands.literal("recording_center").
					then(Commands.literal("auto").executes(command)).
					then(Commands.literal("block_center").executes(command)).
					then(Commands.literal("block_corner").executes(command)).
					then(Commands.literal("actual").executes(command))).
				then(Commands.literal("scene_center").
					then(Commands.literal("common_first").executes(command)).
					then(Commands.literal("common_last").executes(command)).
					then(Commands.literal("common_specific").
						//? if >=26.4 {
						then(Commands.argument("specific_scene_element", StringArgument.string()).executes(command))). //TODO: add suggestions
						//?} elif <26.4 {
						/*then(Commands.argument("specific_scene_element", StringArgumentType.string()).executes(command))). //TODO: add suggestions
						*///?}
					then(Commands.literal("individual").executes(command))).
				then(Commands.literal("center_offset").
					//? if >=26.4 {
					then(Commands.argument("offset_x", DoubleArgument.doubleArg()).
					then(Commands.argument("offset_y", DoubleArgument.doubleArg()).
					then(Commands.argument("offset_z", DoubleArgument.doubleArg()).executes(command)))))));
					//?} elif <26.4 {
					/*then(Commands.argument("offset_x", DoubleArgumentType.doubleArg()).
					then(Commands.argument("offset_y", DoubleArgumentType.doubleArg()).
					then(Commands.argument("offset_z", DoubleArgumentType.doubleArg()).executes(command)))))));
					*///?}
		builder.then(Commands.literal("player_name").
			then(Commands.literal("inherited").executes(command)).
			then(Commands.literal("blank").executes(command)).
			then(Commands.literal("set").then(playerNameArgument(command))));
		builder.then(withModelArguments(buildContext, Commands.literal("player_skin"), command, false));
		builder.then(Commands.literal("player_as_entity").
			then(Commands.literal("disabled").executes(command)).
			then(Commands.literal("enabled").
				//? if >=26.4 {
				then(Commands.argument("entity", ResourceArgument.resource(Registries.ENTITY_TYPE)).executes(command).
				//?} elif <26.4 {
				/*then(Commands.argument("entity", ResourceArgument.resource(buildContext, Registries.ENTITY_TYPE)).executes(command).
				*///?}
				then(Commands.argument("nbt", NbtTagArgument.nbtTag()).executes(command)))));
		builder.then(Commands.literal("entity_filter").
			then(Commands.literal("disabled").executes(command)).
			then(Commands.literal("enabled").
				//? if >=26.4 {
				then(Commands.argument("entity_filter", StringArgument.greedyString()).
				//?} elif <26.4 {
				/*then(Commands.argument("entity_filter", StringArgumentType.greedyString()).
				*///?}
					suggests(CommandSuggestions.of(CommandSuggestions::entityFilter)).executes(command))));
		builder.then(Commands.literal("hide_nametag").
			//? if >=26.4 {
			then(Commands.argument("hide_nametag", BooleanArgument.bool()).executes(command)));
			//?} elif <26.4 {
			/*then(Commands.argument("hide_nametag", BoolArgumentType.bool()).executes(command)));
			*///?}

		if (!Settings.getAddonGroups().isEmpty())
		{
			LiteralArgumentBuilder<CommandSourceStack> addonSettings = Commands.literal("addon_setting");
			for (AddonSettings group : Settings.getAddonGroups())
			{
				LiteralArgumentBuilder<CommandSourceStack> addon = Commands.literal(group.id);
				for (AddonSettings.Setting<?> setting : group.getSettings())
				{
					RequiredArgumentBuilder<CommandSourceStack, ?> value = Commands.argument("new_value", setting.field.getArgumentType());
					if (setting.field.getSuggestionProvider() != null) { value.suggests(CommandSuggestions.of(setting.field.getSuggestionProvider())); }
					addon.then(Commands.literal(setting.getName()).then(Commands.literal("inherited").executes(command)).then(value.executes(command)));
				}
				addonSettings.then(addon);
			}
			builder.then(addonSettings);
		}

		if (isScene)
		{
			builder.then(Commands.literal("subscene_name").
				//? if >=26.4 {
				then(Commands.argument("new_name", StringArgument.string()).
				//?} elif <26.4 {
				/*then(Commands.argument("new_name", StringArgumentType.string()).
				*///?}
					suggests(CommandSuggestions.of(CommandSuggestions::playable)).executes(command)));
		}
		return builder;
	}

	public static Command<CommandSourceStack> command(Function<FullCommandInfo, Boolean> function)
	{
		return (ctx) -> (function.apply(new FullCommandInfo(ctx)) ? 1 : 0);
	}

	public static RequiredArgumentBuilder<CommandSourceStack, String> withStringArgument(BiFunction<FullCommandInfo, String, Boolean> function, String arg)
	{
		//? if >=26.4 {
		return Commands.argument(arg, StringArgument.string()).executes((ctx) -> stringCommand(function, ctx, arg, false));
		//?} elif <26.4 {
		/*return Commands.argument(arg, StringArgumentType.string()).executes((ctx) -> stringCommand(function, ctx, arg, false));
		*///?}
	}

	public static RequiredArgumentBuilder<CommandSourceStack, String> withInputArgument(BiFunction<FullCommandInfo, String, Boolean> function, CommandSuggestions.Provider suggestions, String arg)
	{
		return withStringArgument(function, arg).suggests(CommandSuggestions.of(suggestions));
	}

	public static RequiredArgumentBuilder<CommandSourceStack, String> withInputAndStringArgument(TriFunction<FullCommandInfo, String, String, Boolean> function,
																								 CommandSuggestions.Provider suggestions, String arg1, String arg2)
	{
		//? if >=26.4 {
		return Commands.argument(arg1, StringArgument.string())
		//?} elif <26.4 {
		/*return Commands.argument(arg1, StringArgumentType.string())
		*///?}
				.suggests(CommandSuggestions.of(suggestions))
				//? if >=26.4 {
				.then(Commands.argument(arg2, StringArgument.string())
				//?} elif <26.4 {
				/*.then(Commands.argument(arg2, StringArgumentType.string())
				*///?}
				.executes((ctx) -> twoStringCommand(function, ctx, arg1, arg2)));
	}

	public static RequiredArgumentBuilder<CommandSourceStack, String> withTwoInputArguments(TriFunction<FullCommandInfo, String, String, Boolean> function,
																							CommandSuggestions.Provider suggestions1,
																							CommandSuggestions.Provider suggestions2,
																							String arg1, String arg2)
	{
		//? if >=26.4 {
		return Commands.argument(arg1, StringArgument.string())
		//?} elif <26.4 {
		/*return Commands.argument(arg1, StringArgumentType.string())
		*///?}
				.suggests(CommandSuggestions.of(suggestions1))
				//? if >=26.4 {
				.then(Commands.argument(arg2, StringArgument.string())
				//?} elif <26.4 {
				/*.then(Commands.argument(arg2, StringArgumentType.string())
				*///?}
				.suggests(CommandSuggestions.of(suggestions2))
				.executes((ctx) -> twoStringCommand(function, ctx, arg1, arg2)));
	}

	private static int stringCommand(BiFunction<FullCommandInfo, String, Boolean> function, CommandContext<CommandSourceStack> ctx, String arg, boolean nullable)
	{
		FullCommandInfo info = new FullCommandInfo(ctx);
		try
		{
			String str = info.getString(arg);
			return function.apply(info, str) ? 1 : 0;
		}
		catch (IllegalArgumentException e)
		{
			if (nullable)
			{
				return function.apply(info, null) ? 1 : 0;
			}
			else
			{
				info.sendException(e, "error.unable_to_get_argument");
				return 0;
			}
		}
	}

	private static int twoStringCommand(TriFunction<FullCommandInfo, String, String, Boolean> function, CommandContext<CommandSourceStack> ctx, String arg1, String arg2)
	{
		FullCommandInfo info = new FullCommandInfo(ctx);
		try
		{
			String str1 = info.getString(arg1);
			String str2 = info.getString(arg2);
			return function.apply(info, str1, str2) ? 1 : 0;
		}
		catch (IllegalArgumentException e)
		{
			info.sendException(e, "error.unable_to_get_argument");
			return 0;
		}
	}

	public static Pair<String, @Nullable String> splitIdStr(String str)
	{
		int dashPos = str.indexOf('-');
		int pos = Integer.parseInt(dashPos != -1 ? str.substring(0, dashPos) : str);
		String expectedName = dashPos != -1 ? str.substring(dashPos + 1) : null;
		return Pair.of(Integer.toString(pos), expectedName);
	}

	public static Pair<Integer, @Nullable String> splitPosStr(String str)
	{
		int dashPos = str.indexOf('-');
		int pos = Integer.parseInt(dashPos != -1 ? str.substring(0, dashPos) : str);
		String expectedName = dashPos != -1 ? str.substring(dashPos + 1) : null;
		return Pair.of(pos, expectedName);
	}

	/** Parses duration (e.g. "2.5s", "1m" or "30t", seconds by default) and returns number of ticks or -1 if it's not valid. */
	public static int parseDuration(String str)
	{
		Matcher matcher = DURATION_PATTERN.matcher(str.toLowerCase(Locale.ROOT));
		if (!matcher.matches()) { return -1; }

		double ticksPerUnit = switch (matcher.group(2))
		{
			case "t" -> 1.0;
			case "m" -> 1200.0;
			default -> 20.0;
		};
		return (int)Math.round(Double.parseDouble(matcher.group(1)) * ticksPerUnit);
	}

	/** Finds existing recording or scene. Dot before name of a scene may be omitted, if there is no recording with the same name. */
	public static @Nullable String findPlayable(CommandOutput out, String name)
	{
		// names of extension playables aren't known
		if (name.startsWith("+") || CommandSuggestions.inputSet.contains(name)) { return name; }
		if (CommandSuggestions.inputSet.contains("." + name)) { return "." + name; }

		String similarName = findSimilarName(name);
		if (similarName == null) { out.sendFailure("playback.start.error.not_found", name); }
		else { out.sendFailure("playback.start.error.not_found.similar", name, similarName); }
		return null;
	}

	private static @Nullable String findSimilarName(String name)
	{
		String withoutDot = name.startsWith(".") ? name.substring(1) : name;
		String bestName = null;
		// swapping two letters counts as two changes
		int maxDistance = withoutDot.length() < 4 ? 1 : Math.max(withoutDot.length() / 3, 2);
		int bestDistance = maxDistance + 1;

		for (String input : CommandSuggestions.inputSet)
		{
			if (input.startsWith("-") || input.startsWith("+")) { continue; }
			int distance = StringUtils.getLevenshteinDistance(withoutDot, input.startsWith(".") ? input.substring(1) : input);
			if (distance < bestDistance)
			{
				bestDistance = distance;
				bestName = input;
			}
		}
		return bestName;
	}

	public static @Nullable String getNode(List<? extends ParsedCommandNode<?>> nodes, int pos)
	{
		int size = nodes.size();
		if (pos < 0) { pos += size; }
		if (pos >= size || pos < 0) { return null; }
		return nodes.get(pos).getNode().getName();
	}

	/** NBT is often passed in quotes, in such case it's parsed as a string and has to be parsed once more. */
	public static @Nullable CompoundTag getNbtArgument(CommandContext<CommandSourceStack> ctx, String name) throws CommandSyntaxException
	{
		Tag tag;
		try { tag = NbtTagArgument.getNbtTag(ctx, name); }
		catch (IllegalArgumentException e) { return null; }

		//? if >=1.21.5 {
		if (tag instanceof StringTag stringTag) { return Utils.nbtFromString(stringTag.value()); }
		//?} elif <1.21.5 {
		/*if (tag instanceof StringTag stringTag) { return Utils.nbtFromString(stringTag.getAsString()); }
		*///?}
		return tag instanceof CompoundTag compoundTag ? compoundTag : null;
	}

	public static @Nullable String getRawArgument(CommandContext<?> ctx, String name)
	{
		for (ParsedCommandNode<?> node : ctx.getNodes())
		{
			if (node.getNode().getName().equals(name))
			{
				return node.getRange().get(ctx.getInput());
			}
		}
		return null;
	}

	public interface TriFunction<T, U, V, R>
	{
		R apply(T t, U u, V v);
	}
}
