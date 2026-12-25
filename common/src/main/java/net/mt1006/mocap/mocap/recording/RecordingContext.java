package net.mt1006.mocap.mocap.recording;

import com.google.common.collect.Iterables;
import com.mojang.authlib.properties.Property;
import com.mojang.serialization.JsonOps;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.mt1006.mocap.MocapMod;
import net.mt1006.mocap.api.v1.controller.config.*;
import net.mt1006.mocap.utils.ImpersonateCompat;
import com.mojang.authlib.GameProfile;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.mt1006.mocap.api.v1.controller.playable.MocapActiveRecording;
import net.mt1006.mocap.api.v1.events.MocapEvents;
import net.mt1006.mocap.api.v1.extension.MocapRecordingContext;
import net.mt1006.mocap.api.v1.extension.actions.MocapAction;
import net.mt1006.mocap.api.v1.extension.actions.MocapBlockAction;
import net.mt1006.mocap.api.v1.io.CommandOutput;
import net.mt1006.mocap.mocap.actions.*;
import net.mt1006.mocap.mocap.files.RecordingData;
import net.mt1006.mocap.mocap.files.RecordingFiles;
import net.mt1006.mocap.mocap.playing.playable.ActiveRecording;
import net.mt1006.mocap.mocap.settings.Settings;
import net.mt1006.mocap.utils.ProfileUtils;
import net.mt1006.mocap.utils.Utils;
import net.mt1006.mocap.voice.VoiceRecorder;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.util.Collection;
import java.util.Locale;

public class RecordingContext implements MocapRecordingContext
{
	public final RecordingId id;
	public ServerPlayer recordedPlayer;
	public final RecordingSource source;
	public final MocapRecordingConfig config;
	public final RecordingData data = RecordingData.forWriting();
	private State state = State.WAITING_FOR_ACTION;
	private @Nullable RecordedEntityState entityState = null;
	private final PositionTracker positionTracker;
	private final EntityTracker entityTracker = new EntityTracker(this);
	public final @Nullable String instantSave;
	private int tick = 0, diedOnTick = 0;
	private boolean died = false;
	private ResourceKey<Level> lastDimension;
	public boolean requiresSafeDiscard = false;
	private final int maxDurationTicks;
	private final VoiceRecorder voiceRecorder;

	public RecordingContext(RecordingId id, ServerPlayer recordedPlayer, RecordingSource source,
							MocapRecordingConfig config, @Nullable String instantSave, int maxDurationTicks)
	{
		this.id = id;
		this.maxDurationTicks = maxDurationTicks;
		this.recordedPlayer = recordedPlayer;
		this.voiceRecorder = new VoiceRecorder(recordedPlayer.getUUID());
		this.source = source;
		this.config = config;
		this.positionTracker = new PositionTracker(recordedPlayer, false, recordedPlayer.position());
		this.instantSave = instantSave;
		this.lastDimension = recordedPlayer.level().dimension();

		this.positionTracker.writeStartPos(data);

		GameProfile editedProfile = ImpersonateCompat.getEditedProfile(recordedPlayer).orElse(recordedPlayer.getGameProfile());
		data.assignedProfile = RecordingData.AssignedProfile.create(editedProfile, config.getAssignProfile());

		if (config.getAssignProfile() == MocapAssignProfile.FULL) {
			String fakeName = ImpersonateCompat.getShownName(recordedPlayer);
			ProfileUtils.Profile fetched = ProfileUtils.getProfile(recordedPlayer.level().getServer(), MocapPlayerNameHandling.IGNORE_AND_REPLACE_CASING, fakeName, true);
			Property skinProp = fetched.skin != null ? fetched.skin : Iterables.getFirst(editedProfile.properties().get("textures"), null);
			if (skinProp != null) {
				data.assignedProfile = new RecordingData.AssignedProfile(fakeName, recordedPlayer.getUUID(), skinProp.value(), skinProp.signature());
			}
		}
		if (config.getAssignDimension()) { data.dimensionId = recordedPlayer.level().dimension().identifier(); }
	}

	public void start(boolean sendMessage)
	{
		entityState = null;
		setState(State.RECORDING);

		net.minecraft.world.scores.Scoreboard scoreboard = recordedPlayer.level().getServer().getScoreboard();
		for (net.minecraft.world.scores.Objective obj : scoreboard.getObjectives()) {
			net.minecraft.world.scores.ReadOnlyScoreInfo scoreInfo = scoreboard.getPlayerScoreInfo(recordedPlayer, obj);
			if (scoreInfo != null) {
				addAction(new net.mt1006.mocap.mocap.actions.SetScoreboardScore(obj.getName(), scoreInfo.value()));
			}
		}

		MocapEvents.RECORDING_START_NOW.invoker.onRecordingStartNow(ActiveRecording.get(this));
		if (sendMessage) { Utils.sendMessage(source.player, "recording.start.recording_started"); }
	}

	public void stop(CommandOutput out)
	{
		State newState = switch (state)
		{
			case WAITING_FOR_ACTION -> State.CANCELED;
			case RECORDING, WAITING_FOR_DECISION -> State.WAITING_FOR_DECISION;
			default -> State.UNDEFINED;
		};
		setState(newState);

		if (state == State.WAITING_FOR_DECISION && instantSave != null)
		{
			RecordingManager.saveSingle(out, this, instantSave, false);
		}

		if (state.removed) { RecordingManager.removeContext(this); }
	}

	public void discard()
	{
		State newState = switch (state)
		{
			case WAITING_FOR_ACTION -> State.CANCELED;
			case WAITING_FOR_DECISION -> State.DISCARDED;
			default -> State.UNDEFINED;
		};
		setState(newState);

		if (state.removed) { RecordingManager.removeContext(this); }
	}

	public void save(File recordingFile, String name)
	{
		if (state == State.WAITING_FOR_DECISION)
		{
			if (!RecordingFiles.save(CommandOutput.LOGS, recordingFile, name, data)) { return; }
			setState(State.SAVED);
		}
		else
		{
			setState(State.UNDEFINED);
		}

		if (state.removed) { RecordingManager.removeContext(this); }
	}

	public void onTick()
	{
		switch (state)
		{
			case WAITING_FOR_ACTION -> onTickWaiting();
			case RECORDING -> onTickRecording();
		}
	}

	private void onTickWaiting()
	{
		RecordedEntityState newEntityState = new RecordedEntityState(recordedPlayer);

		if (newEntityState.differs(entityState) || positionTracker.getDelta() != null) { start(true); }
		else { entityState = newEntityState; }
	}

	private void onTickRecording()
	{
		tick++;
		if (Settings.SHOW_TIMER.val && source.player != null) { source.player.sendSystemMessage(getTimerComponent(), true); }
		if (maxDurationTicks > 0 && tick >= maxDurationTicks) {
			selfStop(false);
			return;
		}

		if (recordedPlayer.isRemoved())
		{
			boolean isFakePlayer = recordedPlayer instanceof net.mt1006.mocap.utils.FakePlayer;
			boolean isInPlayerList = recordedPlayer.level().getServer().getPlayerList().getPlayer(recordedPlayer.getUUID()) != null;

			// If it's a real player and their UUID is still in the PlayerList, they just died (on death screen) or changed dimension.
			// Only trigger the disconnect/leave sequence if it's a FakePlayer ending, or a real player actually logging off.
			if (isFakePlayer || !isInPlayerList)
			{
				String leaveJson = null;
				try {
					Component leaveMsg = Component.translatable("multiplayer.player.left", recordedPlayer.getDisplayName()).withStyle(ChatFormatting.YELLOW);
					Component fallbackMsg = Component.literal(leaveMsg.getString()).withStyle(ChatFormatting.YELLOW);
					leaveJson = ComponentSerialization.CODEC.encodeStart(JsonOps.INSTANCE, fallbackMsg).getOrThrow().toString();
				} catch (Exception ignored) {}
				addAction(new Leave(leaveJson));
				selfStop(false);
				return;
			}
		}

		if (died)
		{
			int tickDiff = tick - diedOnTick;
			if (config.getOnDeath() == MocapOnDeath.CONTINUE_SYNCED || tickDiff < 20)
			{
				entityTracker.onTick();
				addTickAction();
			}

			if (tickDiff == 20)
			{
				if (config.getOnDeath() == MocapOnDeath.END_RECORDING) { selfStop(true); }
				else if (config.getOnDeath() != MocapOnDeath.SPLIT_RECORDING) { positionTracker.teleportFarAway(data.actions); }
			}
			return;
		}

		RecordedEntityState newEntityState = new RecordedEntityState(recordedPlayer);
		newEntityState.saveDifference(data.actions, entityState);
		entityState = newEntityState;

		if (recordedPlayer.level().dimension() == lastDimension || config.getOnChangeDimension() == MocapOnChangeDimension.NOTHING)
		{
			positionTracker.onTick(data.actions, null);
			entityTracker.onTick();
		}

		if (recordedPlayer.isDeadOrDying())
		{
			if (!died) {
				recordDeath(recordedPlayer.getCombatTracker().getDeathMessage());
			}
		}
		else if (recordedPlayer.level().dimension() != lastDimension)
		{
			onDimensionChange();
			lastDimension = recordedPlayer.level().dimension();
		}

		addTickAction();
	}

	private Component getTimerComponent()
	{
		return Component.literal(String.format(Locale.ROOT, "● %d:%05.2f (%d)", tick / 1200, (tick % 1200) / 20.0, tick)).withStyle(ChatFormatting.RED);
	}

	private void onDimensionChange()
	{
		if (config.getOnChangeDimension() != MocapOnChangeDimension.NOTHING)
		{
			positionTracker.teleportFarAway(data.actions);
		}

		switch (config.getOnChangeDimension())
		{
			case NOTHING -> {}
			case END_RECORDING -> selfStop(true);
			case SPLIT_RECORDING -> splitRecording(recordedPlayer);
			default -> throw new RuntimeException("Unknown state: " + config.getOnChangeDimension());
		}
	}

	public void onRespawn(ServerPlayer newPlayer)
	{
		if (config.getOnDeath() == MocapOnDeath.SPLIT_RECORDING)
		{
			splitRecording(newPlayer);
			return;
		}

		died = false;
		recordedPlayer = newPlayer;
		positionTracker.setEntity(newPlayer);
		voiceRecorder.clear();
		addAction(Respawn.INSTANCE);
	}

	private void selfStop(boolean requiresSafeDiscard)
	{
		this.requiresSafeDiscard = requiresSafeDiscard;
		setState(State.WAITING_FOR_DECISION);

		RecordingManager.sendStopMessage((msg) -> Utils.sendMessage(source.player, msg), this, source.player);
	}

	public void splitRecording(ServerPlayer newPlayer)
	{
		setState(State.WAITING_FOR_DECISION);
		Utils.sendMessage(source.player, "recording.stop.split");

		boolean success = (RecordingManager.start(newPlayer, source, config, null, true, false, maxDurationTicks) != null);
		if (!success) { Utils.sendMessage(source.player, "recording.stop.split.error"); }
	}

	@Override public MocapActiveRecording asActiveRecording()
	{
		return ActiveRecording.get(this);
	}

	@Override public void addAction(MocapAction action)
	{
		if (state != State.RECORDING)
		{
			if (state == State.WAITING_FOR_ACTION) { start(true); }
			else { return; }
		}

		data.actions.add(action);
		if (action instanceof MocapBlockAction) { data.blockActions.add((MocapBlockAction)action); }
	}

	@Override public void addEntityAction(MocapAction action, int entityId)
	{
		addAction(new EntityAction(entityId, action));
	}

	@Override public Collection<? extends TrackedEntity> getTrackedEntities()
	{
		return entityTracker.getAll();
	}

	@Override public @Nullable EntityTracker.TrackedEntity getTrackedEntity(Entity entity)
	{
		return entityTracker.get(entity);
	}

	@Override public State getState()
	{
		return state;
	}

	@Override public int getTick()
	{
		return tick;
	}

	@Override public RecordingData getRecordingData()
	{
		return data;
	}

	public void recordDeath(Component msg)
	{
		if (died) return;

		String deathJson = null;
		try {
			if (msg != null) {
				try {
					deathJson = ComponentSerialization.CODEC.encodeStart(com.mojang.serialization.JsonOps.INSTANCE, msg).getOrThrow().toString();
				} catch (Exception e) {
					Component fallbackMsg = Component.literal(msg.getString());
					deathJson = ComponentSerialization.CODEC.encodeStart(com.mojang.serialization.JsonOps.INSTANCE, fallbackMsg).getOrThrow().toString();
				}
			}
		} catch (Exception ignored) {}

		addAction(new Die(deathJson));
		died = true;
		diedOnTick = tick;

		if (config.getOnDeath() != MocapOnDeath.END_RECORDING) { RecordingManager.waitingForRespawn.put(recordedPlayer, this); }
	}

	public void addTickAction()
	{
		voiceRecorder.collect((frame) -> addAction(new Voice(frame)));

		int lastElementPos = data.actions.size() - 1;
		if (lastElementPos < 0)
		{
			addAction(NextTick.INSTANCE);
			return;
		}

		MocapAction lastElement = data.actions.get(lastElementPos);

		if (lastElement instanceof NextTick)
		{
			data.actions.set(lastElementPos, new SkipTicks(2));
		}
		else if (lastElement instanceof SkipTicks skipTicks && skipTicks.canBeModified())
		{
			data.actions.set(lastElementPos, skipTicks.increment());
		}
		else
		{
			addAction(NextTick.INSTANCE);
		}
	}

	private void setState(State state)
	{
		State prevState = this.state;
		this.state = state;
		voiceRecorder.setActive(state == State.RECORDING);
		MocapEvents.RECORDING_CHANGE_STATE.invoker.onRecordingChangeState(ActiveRecording.get(this), prevState);
	}
}
