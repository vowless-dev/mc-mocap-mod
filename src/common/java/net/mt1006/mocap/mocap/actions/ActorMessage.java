package net.mt1006.mocap.mocap.actions;

//? if >=1.20.4 {
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
//?}
import net.minecraft.network.chat.Component;
//? if >=1.20.4 {
import net.minecraft.network.chat.ComponentSerialization;
//?}
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.mt1006.mocap.api.v1.extension.MocapRecordingData;
import net.mt1006.mocap.api.v1.extension.actions.MocapAction;
import net.mt1006.mocap.api.v1.extension.actions.MocapActionContext;
import net.mt1006.mocap.mocap.playing.PlaybackDataManager;
import net.mt1006.mocap.utils.FakePlayer;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Chat message about the player (that they died or left), with names of recorded players replaced with names of actors. */
public class ActorMessage implements MocapAction
{
	private static final long REPEAT_COOLDOWN_MS = 50;
	private static final Map<String, Long> lastMessages = new HashMap<>();
	private final String json;
	private final String playerName; // empty if unknown

	private ActorMessage(String json, String playerName)
	{
		this.json = json;
		this.playerName = playerName;
	}

	public ActorMessage(Reader reader)
	{
		json = reader.readString();
		playerName = reader.readString();
	}

	/** Returns null if the message can't be saved. */
	public static @Nullable ActorMessage create(@Nullable Component component, String playerName)
	{
		if (component == null) { return null; }
		try { return new ActorMessage(toJson(component), playerName); }
		catch (Exception e) { /* may contain something that can't be saved without registries, only text is saved then */ }

		try { return new ActorMessage(toJson(Component.literal(component.getString())), playerName); }
		catch (Exception e) { return null; }
	}

	public static ActorMessage fromJson(String json)
	{
		return new ActorMessage(json, "");
	}

	private static String toJson(Component component)
	{
		//? if >=1.20.6 {
		return ComponentSerialization.CODEC.encodeStart(JsonOps.INSTANCE, component).getOrThrow().toString();
		//?} elif <1.20.4 {
		/*return Component.Serializer.toJson(component);
		*///?} elif =1.20.4 {
		/*return ComponentSerialization.CODEC.encodeStart(JsonOps.INSTANCE, component).getOrThrow(false, (error) -> {}).toString();
		*///?}
	}

	@Override public void write(Writer writer, MocapRecordingData data)
	{
		writer.addString(json);
		writer.addString(playerName);
	}

	@Override public Result execute(MocapActionContext ctx)
	{
		if (!ctx.getConfig().getChatPlayback()) { return Result.IGNORED; }
		//? if >=1.20.6 {
		Component message = ComponentSerialization.CODEC.parse(JsonOps.INSTANCE, new JsonParser().parse(json)).getOrThrow();
		//?} elif <1.20.4 {
		/*Component message = Component.Serializer.fromJson(json);
		*///?} elif =1.20.4 {
		/*Component message = ComponentSerialization.CODEC.parse(JsonOps.INSTANCE, new JsonParser().parse(json)).getOrThrow(false, (error) -> {});
		*///?}
		MinecraftServer server = ctx.getLevel().getServer();

		String text = replaceNames(server, ctx.getEntity(), message.getString());
		if (wasRecentlySent(text)) { return Result.IGNORED; }

		server.getPlayerList().broadcastSystemMessage(Component.literal(text).withStyle(message.getStyle()), false);
		return Result.OK;
	}

	private String replaceNames(MinecraftServer server, Entity actor, String text)
	{
		PlaybackDataManager dataManager = null;
		if (actor instanceof FakePlayer fakePlayer)
		{
			dataManager = fakePlayer.dataManager;
			text = replaceName(playerName.isEmpty() ? fakePlayer.originalName : playerName, fakePlayer, text);
		}

		for (ServerLevel level : server.getAllLevels())
		{
			for (ServerPlayer player : level.players())
			{
				// only actors from the same scene
				if (player == actor || !(player instanceof FakePlayer fakePlayer)) { continue; }
				if (dataManager == null || fakePlayer.dataManager == dataManager) { text = replaceName(fakePlayer.originalName, fakePlayer, text); }
			}
		}
		return text;
	}

	private static String replaceName(@Nullable String oldName, FakePlayer actor, String text)
	{
		String newName = actor.getName().getString();
		return oldName == null || oldName.isEmpty() || oldName.equals(newName)
				? text
				: text.replaceFirst("\\b" + Pattern.quote(oldName) + "\\b", Matcher.quoteReplacement(newName));
	}

	/** The same message may be recorded in multiple recordings of a scene. */
	private static boolean wasRecentlySent(String text)
	{
		long time = System.currentTimeMillis();
		lastMessages.values().removeIf((t) -> time - t > REPEAT_COOLDOWN_MS);
		return lastMessages.putIfAbsent(text, time) != null;
	}
}
