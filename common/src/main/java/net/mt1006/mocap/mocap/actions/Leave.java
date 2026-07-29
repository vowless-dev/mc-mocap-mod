package net.mt1006.mocap.mocap.actions;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.chat.MutableComponent;
import net.mt1006.mocap.api.v1.extension.MocapRecordingData;
import net.mt1006.mocap.api.v1.extension.actions.MocapAction;
import net.mt1006.mocap.api.v1.extension.actions.MocapActionContext;
import net.mt1006.mocap.mocap.files.RecordingData;
import org.jetbrains.annotations.Nullable;

public class Leave implements MocapAction {

	private final @Nullable String leaveMessageJson;
	private static final java.util.concurrent.ConcurrentHashMap<String, Long> broadcastHistory = new java.util.concurrent.ConcurrentHashMap<>();

	public Leave(@Nullable String leaveMessageJson) {
		this.leaveMessageJson = leaveMessageJson;
	}

	public Leave(Reader reader) {
		this.leaveMessageJson = reader.readBoolean() ? reader.readString() : null;
	}

	@Override public void write(Writer writer, MocapRecordingData data) {
		writer.addBoolean(leaveMessageJson != null);
		if (leaveMessageJson != null) writer.addString(leaveMessageJson);
	}

		@Override public Result execute(MocapActionContext ctx) {
		if (leaveMessageJson != null && ctx.getLevel().getServer() != null && ctx.getConfig().getChatPlayback()) {
			try {
				Component msg = ComponentSerialization.CODEC.decode(JsonOps.INSTANCE, new JsonParser().parse(leaveMessageJson)).getOrThrow().getFirst();
				if (msg != null) {
										String flatText = msg.getString();
					net.mt1006.mocap.mocap.playing.PlaybackDataManager activeDataManager = (ctx.getEntity() instanceof net.mt1006.mocap.utils.FakePlayer f) ? f.dataManager : null;

					// Priority replacement for the leaving entity
					if (ctx.getEntity() instanceof net.mt1006.mocap.utils.FakePlayer leavingPlayer) {
						String originalName = leavingPlayer.originalName;
						String currentName = leavingPlayer.getName().getString();
						if (originalName != null && !originalName.isEmpty() && !originalName.equals(currentName)) {
							flatText = flatText.replaceFirst("\\b" + java.util.regex.Pattern.quote(originalName) + "\\b", java.util.regex.Matcher.quoteReplacement(currentName));
						}
					}

					for (net.minecraft.server.level.ServerLevel level : ctx.getLevel().getServer().getAllLevels()) {
						for (net.minecraft.server.level.ServerPlayer p : level.players()) {
							if (p instanceof net.mt1006.mocap.utils.FakePlayer fakePlayer && p != ctx.getEntity()) {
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
						MutableComponent safeMsg = Component.literal(flatText).withStyle(msg.getStyle());
						ctx.getLevel().getServer().getPlayerList().broadcastSystemMessage(safeMsg, false);
					}
				}
			} catch (Exception ignored) {}
		}

		ctx.getEntity().discard();
		return Result.OK;
	}
}