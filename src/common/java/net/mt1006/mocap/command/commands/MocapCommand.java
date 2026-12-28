package net.mt1006.mocap.command.commands;

import net.mt1006.mocap.mocap.settings.Settings;
import java.util.function.Predicate;
import java.util.List;
import net.mt1006.mocap.mocap.recording.RecordingManager;
import net.mt1006.mocap.mocap.recording.RecordingContext;
import net.mt1006.mocap.mocap.playing.PlaybackManager;
import net.mt1006.mocap.command.io.FullCommandInfo;
import net.minecraft.server.level.ServerPlayer;
//? if >=26.4 {
import net.minecraft.commands.arguments.StringArgument;
//?} elif <26.4 {
/*import com.mojang.brigadier.arguments.StringArgumentType;
*///?}
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
//? if >=1.21.11 {
import net.minecraft.server.permissions.PermissionLevel;
//?}
import net.mt1006.mocap.MocapMod;
import net.mt1006.mocap.api.v1.io.CommandOutput;
import net.mt1006.mocap.command.CommandUtils;

public class MocapCommand
{
	//? if >=26.4 {
	public static final Predicate<CommandSourceStack> OPERATOR = MocapMod.loaderInterface.requirePermission("command", PermissionLevel.GAMEMASTERS);
	public static final Predicate<CommandSourceStack> ALLOWED =
			MocapMod.loaderInterface.requirePermissionOr("command", PermissionLevel.GAMEMASTERS, () -> Settings.ALLOW_EVERYONE.val);
	//?} elif <1.21.11 {
	/*private static final Predicate<CommandSourceStack> OPERATOR = MocapMod.loaderInterface.requirePermission("command", 2);
	*///?} elif >=1.21.11 && <26.4 {
	/*private static final Predicate<CommandSourceStack> OPERATOR = MocapMod.loaderInterface.requirePermission("command", PermissionLevel.GAMEMASTERS);
	*///?}

	public static boolean isOperator(CommandSourceStack source)
	{
		return OPERATOR.test(source);
	}

	public static boolean isAllowed(CommandSourceStack source)
	{
		//? if >=26.4 {
		return ALLOWED.test(source);
		//?} elif <26.4 {
		/*return OPERATOR.test(source) || (Settings.ALLOW_EVERYONE.val && source.getPlayer() != null);
		*///?}
	}

	public static void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext buildContext)
	{
		LiteralArgumentBuilder<CommandSourceStack> commandBuilder = Commands.literal("mocap")
				//? if >=26.4 {
				.requires(ALLOWED);
				//?} elif <26.4 {
				/*.requires(MocapCommand::isAllowed);
				*///?}

		commandBuilder.then(RecordingCommand.getArgumentBuilder());
		commandBuilder.then(PlaybackCommand.getArgumentBuilder(buildContext));
		commandBuilder.then(RecordingsCommand.getArgumentBuilder());
		commandBuilder.then(ScenesCommand.getArgumentBuilder(buildContext));
		commandBuilder.then(SettingsCommand.getArgumentBuilder());
		commandBuilder.then(MiscCommand.getArgumentBuilder());

		// shorter versions of the most used commands
		commandBuilder.then(Commands.literal("record").executes(CommandUtils.command(RecordingCommand::record)).
				//? if >=26.4 {
				then(Commands.argument("name", StringArgument.string()).executes(CommandUtils.command(RecordingCommand::record))));
				//?} elif <26.4 {
				/*then(Commands.argument("name", StringArgumentType.string()).executes(CommandUtils.command(RecordingCommand::record))));
				*///?}
		commandBuilder.then(PlaybackCommand.getStartBuilder(buildContext, "play"));
		commandBuilder.then(Commands.literal("stop").executes(CommandUtils.command(MocapCommand::stop)));

		commandBuilder.executes(CommandUtils.command(MocapCommand::help));
		commandBuilder.then(Commands.literal("info").executes(CommandUtils.command(MocapCommand::info)));
		commandBuilder.then(Commands.literal("help").executes(CommandUtils.command(MocapCommand::help)));

		dispatcher.register(commandBuilder);
	}

	/** Stops recording or, if nothing is being recorded, playbacks. */
	private static boolean stop(FullCommandInfo info)
	{
		ServerPlayer player = info.getSourcePlayer();
		if (player != null)
		{
			for (RecordingContext ctx : List.copyOf(RecordingManager.bySourcePlayer(player)))
			{
				if (ctx.getState() != RecordingContext.State.WAITING_FOR_DECISION) { return RecordingManager.stop(info, ctx.id.str); }
			}
		}
		PlaybackManager.stopAll(info, player);
		return true;
	}

	private static boolean info(CommandOutput out)
	{
		out.sendSuccessLiteral(MocapMod.getFullName());
		out.sendSuccessLiteral("Author: mt1006");
		return true;
	}

	private static boolean help(CommandOutput out)
	{
		return out.sendSuccess("help", MocapMod.getName());
	}
}
