package net.mt1006.mocap.mocap.actions;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.chat.MutableComponent;
import net.mt1006.mocap.MocapMod;
import net.mt1006.mocap.api.v1.extension.MocapRecordingData;
import net.mt1006.mocap.api.v1.extension.actions.MocapAction;
import net.mt1006.mocap.api.v1.extension.actions.MocapActionContext;
import net.mt1006.mocap.utils.FakePlayer;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

public class Die implements MocapAction
{

	private final @Nullable String deathMessageJson;
	private static final java.util.concurrent.ConcurrentHashMap<String, Long> broadcastHistory = new java.util.concurrent.ConcurrentHashMap<>();

	private Die() {
		this.deathMessageJson = null;
	}

	public Die(@Nullable String deathMessageJson) {
		MocapMod.LOGGER.info(deathMessageJson);
		this.deathMessageJson = deathMessageJson;
	}

	public Die(Reader reader) {
		this.deathMessageJson = reader.readBoolean() ? reader.readString() : null;
	}

	public static Die readLegacy(Reader reader) {
		return new Die((String)null);
	}

	@Override public void write(Writer writer, MocapRecordingData data) {
		writer.addBoolean(deathMessageJson != null);
		if (deathMessageJson != null) writer.addString(deathMessageJson);
	}

		@Override public Result execute(MocapActionContext ctx)
	{
		if (deathMessageJson != null && ctx.getLevel().getServer() != null && ctx.getConfig().getChatPlayback()) {
			try {
				Component msg = ComponentSerialization.CODEC.decode(JsonOps.INSTANCE, new JsonParser().parse(deathMessageJson)).getOrThrow().getFirst();
				if (msg != null) {
										String flatText = msg.getString();
					net.mt1006.mocap.mocap.playing.PlaybackDataManager activeDataManager = (ctx.getEntity() instanceof net.mt1006.mocap.utils.FakePlayer f) ? f.dataManager : null;

					// Priority replacement for the dying entity
					if (ctx.getEntity() instanceof net.mt1006.mocap.utils.FakePlayer dyingPlayer) {
						String originalName = dyingPlayer.originalName;
						String currentName = dyingPlayer.getName().getString();
						if (originalName != null && !originalName.isEmpty() && !originalName.equals(currentName)) {
							flatText = flatText.replaceFirst("\\b" + java.util.regex.Pattern.quote(originalName) + "\\b", java.util.regex.Matcher.quoteReplacement(currentName));
						}
					}

					for (net.minecraft.server.level.ServerLevel level : ctx.getLevel().getServer().getAllLevels()) {
						for (net.minecraft.server.level.ServerPlayer p : level.players()) {
							if (p instanceof net.mt1006.mocap.utils.FakePlayer fakePlayer && p != ctx.getEntity()) {
								// Strictly limit replacements to fake players in the exact same scene execution
								if (activeDataManager != null && fakePlayer.dataManager != activeDataManager) continue;

								String originalName = fakePlayer.originalName;
								String currentName = fakePlayer.getName().getString();
								if (originalName != null && !originalName.isEmpty() && !originalName.equals(currentName)) {
									flatText = flatText.replaceFirst("\\b" + java.util.regex.Pattern.quote(originalName) + "\\b", java.util.regex.Matcher.quoteReplacement(currentName));
								}
							}
						}
					}

					long currentTime = System.currentTimeMillis();
					Long lastBroadcastTime = broadcastHistory.get(flatText);
					if (lastBroadcastTime == null || currentTime - lastBroadcastTime > 50) {
						broadcastHistory.put(flatText, currentTime);
						// Fully flatten the message into a pure string literal so Impersonate cannot crash while recursively modifying inner ImmutableList siblings
						MutableComponent safeMsg = Component.literal(flatText).withStyle(msg.getStyle());
						ctx.getLevel().getServer().getPlayerList().broadcastSystemMessage(safeMsg, false);
					}
				}
			} catch (Exception ignored) {}
		}

		if (ctx.getEntity() instanceof FakePlayer) { ((FakePlayer)ctx.getEntity()).fakeKill(); }
		else { ctx.getEntity().kill(ctx.getLevel()); }
		return Result.OK;
	}
}
