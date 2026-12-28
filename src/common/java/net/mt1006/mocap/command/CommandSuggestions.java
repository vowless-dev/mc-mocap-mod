package net.mt1006.mocap.command;

import net.minecraft.commands.CommandSourceStack;
//? if >=26.4 {
import net.minecraft.commands.suggestions.SuggestionProviders;
//?}
import net.minecraft.server.level.ServerPlayer;
//? if >=26.4 {
import net.minecraft.commands.arguments.StringArgument;
//?} elif <26.4 {
/*import com.mojang.brigadier.arguments.StringArgumentType;
*///?}
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
//? if >=1.21.11 {
import net.minecraft.resources.Identifier;
//?} elif <1.21.11 {
/*import net.minecraft.resources.ResourceLocation;
*///?}
import net.mt1006.mocap.MocapMod;
import net.mt1006.mocap.api.v1.io.CommandOutput;
import net.mt1006.mocap.api.v1.modifiers.MocapEntityFilterBuilder;
import net.mt1006.mocap.mocap.files.Files;
import net.mt1006.mocap.mocap.files.RecordingFiles;
import net.mt1006.mocap.mocap.files.SceneData;
import net.mt1006.mocap.mocap.files.SceneFiles;
import net.mt1006.mocap.mocap.playing.PlaybackManager;
import net.mt1006.mocap.mocap.playing.playable.SceneFile;
import net.mt1006.mocap.mocap.playing.playback.PlaybackRoot;
import net.mt1006.mocap.mocap.recording.RecordingManager;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;

public class CommandSuggestions
{
	private static final int RECORDINGS = 1;
	private static final int SCENES = 2;
	private static final int CURRENTLY_RECORDED = 4;
	private static final int VIRTUAL = 8;
	private static final int PLAYABLE = RECORDINGS | SCENES | CURRENTLY_RECORDED | VIRTUAL;

	public static final Set<String> inputSet = new HashSet<>();
	public static final Set<String> skinFileSet = new HashSet<>();
	public static final Map<String, List<String>> sceneElementCache = new HashMap<>();

	@FunctionalInterface
	public interface Provider
	{
		CompletableFuture<Suggestions> getSuggestions(CommandContext<?> ctx, SuggestionsBuilder builder);
	}

	//? if >=26.4 {
	/** Every provider needs to be wrapped with it, as the game rejects plain Brigadier lambdas since 26.4. */
	public static SuggestionProvider<CommandSourceStack> of(Provider provider)
	//?} elif <26.4 {
	/*public static SuggestionProvider<CommandSourceStack> of(Provider provider)
	*///?}
	{
		//? if >=26.4 {
		return SuggestionProviders.serverOnly((server, ctx, builder) -> provider.getSuggestions(ctx, builder));
		//?} elif <26.4 {
		/*return provider::getSuggestions;
		*///?}
	}

	private static CompletableFuture<Suggestions> inputSuggestions(SuggestionsBuilder builder, int suggestionFlags)
	{
		String remaining = builder.getRemaining();

		if (suggestionFlags == SCENES && !remaining.startsWith(".")) { remaining = "." + remaining; }
		else if (suggestionFlags == CURRENTLY_RECORDED && !remaining.startsWith("-")) { remaining = "-" + remaining; }
		else if (suggestionFlags == VIRTUAL && !remaining.startsWith("+")) { remaining = "+" + remaining; }

		for (String input : inputSet)
		{
			int type = switch (input.charAt(0))
			{
				case '.' -> SCENES;
				case '-' -> CURRENTLY_RECORDED;
				case '+' -> VIRTUAL;
				default -> RECORDINGS;
			};

			if ((suggestionFlags & type) != 0 && input.startsWith(remaining))
			{
				builder.suggest(input);
			}
		}
		return builder.buildFuture();
	}

	public static CompletableFuture<Suggestions> onlinePlayers(CommandContext<?> ctx, SuggestionsBuilder builder)
	{
		if (MocapMod.server == null) { return builder.buildFuture(); }
		String remaining = builder.getRemaining().toLowerCase(java.util.Locale.ROOT);
		for (ServerPlayer player : MocapMod.server.getPlayerList().getPlayers())
		{
			//? if >=1.21.10 {
			String name = player.getGameProfile().name();
			//?} elif <1.21.10 {
			/*String name = player.getGameProfile().getName();
			*///?}
			if (name.toLowerCase(java.util.Locale.ROOT).startsWith(remaining))
			{
				builder.suggest(name);
			}
		}
		return builder.buildFuture();
	}

	/** Online players and name lists. */
	public static CompletableFuture<Suggestions> playerNames(CommandContext<?> ctx, SuggestionsBuilder builder)
	{
		String[] nameLists = Files.initialized ? Files.nameListDirectory.list(Files::isSkinListFile) : null;
		if (nameLists != null)
		{
			String remaining = builder.getRemaining().toLowerCase(java.util.Locale.ROOT).replace("\"", "");
			for (String file : nameLists)
			{
				String name = Files.NAME_LIST_PREFIX + file.substring(0, file.lastIndexOf('.'));
				if (name.startsWith(remaining)) { builder.suggest("\"" + name + "\""); }
			}
		}
		return onlinePlayers(ctx, builder);
	}

	public static CompletableFuture<Suggestions> duration(CommandContext<?> ctx, SuggestionsBuilder builder)
	{
		String remaining = builder.getRemaining();
		if (remaining.isEmpty()) { return builder.suggest("5s").suggest("1m").suggest("100t").buildFuture(); }
		if (Character.isDigit(remaining.charAt(remaining.length() - 1)))
		{
			for (String unit : List.of("s", "m", "t")) { builder.suggest(remaining + unit); }
		}
		return builder.buildFuture();
	}

	public static CompletableFuture<Suggestions> durationOrEnd(CommandContext<?> ctx, SuggestionsBuilder builder)
	{
		if ("end".startsWith(builder.getRemaining())) { builder.suggest("end"); }
		return duration(ctx, builder);
	}

	public static CompletableFuture<Suggestions> recording(CommandContext<?> ctx, SuggestionsBuilder builder)
	{
		return inputSuggestions(builder, RECORDINGS);
	}

	public static CompletableFuture<Suggestions> scene(CommandContext<?> ctx, SuggestionsBuilder builder)
	{
		return inputSuggestions(builder, SCENES);
	}

	public static CompletableFuture<Suggestions> currentlyRecorded(CommandContext<?> ctx, SuggestionsBuilder builder)
	{
		return inputSuggestions(builder, CURRENTLY_RECORDED);
	}

	public static CompletableFuture<Suggestions> playable(CommandContext<?> ctx, SuggestionsBuilder builder)
	{
		return inputSuggestions(builder, PLAYABLE);
	}

	public static CompletableFuture<Suggestions> playbackId(CommandContext<?> ctx, SuggestionsBuilder builder)
	{
		String remaining = builder.getRemaining();
		for (PlaybackRoot playback : PlaybackManager.playbacks)
		{
			String str = playback.getSuggestedId();
			if (str.startsWith(remaining)) { builder.suggest(str); }
		}
		return builder.buildFuture();
	}

	public static CompletableFuture<Suggestions> sceneElement(CommandContext<?> ctx, SuggestionsBuilder builder)
	{
		//? if >=26.4 {
		String sceneName = StringArgument.getString(ctx, "scene_name");
		//?} elif <26.4 {
		/*String sceneName = StringArgumentType.getString(ctx, "scene_name");
		*///?}
		if (sceneName.isEmpty()) { return builder.buildFuture(); }
		if (sceneName.charAt(0) != '.') { sceneName = "." + sceneName; }

		if (!inputSet.contains(sceneName)) { return builder.buildFuture(); }
		List<String> elements = sceneElementCache.get(sceneName);

		if (elements == null)
		{
			SceneData sceneData = new SceneData();
			if (!sceneData.load(CommandOutput.LOGS, SceneFile.get(CommandOutput.LOGS, sceneName))) { return builder.buildFuture(); }
			elements = sceneData.saveToSceneElementCache(sceneName);
		}
		if (elements == null) { return builder.buildFuture(); }

		String remaining = builder.getRemaining();
		for (String str : elements)
		{
			if (str.startsWith(remaining)) { builder.suggest(str); }
		}
		return builder.buildFuture();
	}

	public static CompletableFuture<Suggestions> skinFile(CommandContext<?> ctx, SuggestionsBuilder builder)
	{
		String remaining = builder.getRemaining();
		for (String input : skinFileSet)
		{
			if (input.startsWith(remaining)) { builder.suggest(input); }
		}
		return builder.buildFuture();
	}

	public static CompletableFuture<Suggestions> entityFilter(CommandContext<?> ctx, SuggestionsBuilder builder)
	{
		String remaining = builder.getRemaining();
		int entryStart = remaining.lastIndexOf(';') + 1;
		String entry = remaining.substring(entryStart);

		boolean startsWithMinus = entry.startsWith("-");
		if (startsWithMinus)
		{
			entry = entry.substring(1);
			entryStart++;
		}

		builder = builder.createOffset(builder.getStart() + entryStart);
		List<String> list = new ArrayList<>();

		for (MocapEntityFilterBuilder.Group group : MocapEntityFilterBuilder.Group.values())
		{
			list.add("@" + group.name().toLowerCase(Locale.ROOT));
		}

		Set<String> namespaces = new HashSet<>();
		//? if >=1.21.11 {
		for (Identifier id : BuiltInRegistries.ENTITY_TYPE.keySet())
		//?} elif <1.21.11 {
		/*for (ResourceLocation id : BuiltInRegistries.ENTITY_TYPE.keySet())
		*///?}
		{
			list.add(id.toString());
			namespaces.add(id.getNamespace());
		}
		namespaces.forEach((n) -> list.add(n + ":*"));
		list.add("*");

		String withMcNamespace = "minecraft:" + entry;
		for (String str : list)
		{
			if (str.startsWith(entry) || str.startsWith(withMcNamespace))
			{
				builder.suggest(str);
				if (str.equals(entry))
				{
					builder = builder.createOffset(builder.getStart() + str.length());
					builder.suggest(";");
					return builder.buildFuture();
				}
			}
		}

		if (entry.isEmpty())
		{
			if (!startsWithMinus) { builder.suggest("-"); }
			builder.suggest("$");
		}

		return builder.buildFuture();
	}

	public static void refresh()
	{
		initInputSet();
		initSkinSet();
	}

	public static void clearCache()
	{
		sceneElementCache.clear();
	}

	private static void initInputSet()
	{
		inputSet.clear();

		List<String> recordingList = RecordingFiles.list();
		if (recordingList != null) { inputSet.addAll(recordingList); }

		List<String> sceneList = SceneFiles.list();
		if (sceneList != null) { inputSet.addAll(sceneList); }

		RecordingManager.allContexts().forEach((ctx) -> inputSet.add(ctx.id.str));
	}

	private static void initSkinSet()
	{
		skinFileSet.clear();
		if (!Files.initialized) { return; }

		String[] skins = Files.skinDirectory.list(Files::isSkinFile);
		String[] slimSkins = Files.slimSkinDirectory.list(Files::isSkinFile);
		String[] skinLists = Files.skinListDirectory.list(Files::isSkinListFile);

		if (skins != null) { Stream.of(skins).forEach((f) -> skinFileSet.add(f.substring(0, f.lastIndexOf('.')))); }
		if (slimSkins != null) { Stream.of(slimSkins).forEach((f) -> skinFileSet.add("slim/" + f.substring(0, f.lastIndexOf('.')))); }
		if (skinLists != null) { Stream.of(skinLists).forEach((f) -> skinFileSet.add("list/" + f.substring(0, f.lastIndexOf('.')))); }
	}
}
