package net.mt1006.mocap.mocap.recording;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.mt1006.mocap.api.v1.controller.config.*;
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
import net.mt1006.mocap.utils.Utils;
import net.mt1006.mocap.voice.VoiceRecorder;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.util.List;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Locale;

public class RecordingContext implements MocapRecordingContext
{
	public final RecordingId id;
	public ServerPlayer recordedPlayer;
	public final RecordingSource source;
	public final MocapRecordingConfig config;
	public RecordingData data;
	private final List<Part> previousParts = new ArrayList<>(); // from other dimensions
	private int partStartTick = 0;
	private State state = State.WAITING_FOR_ACTION;
	private @Nullable RecordedEntityState entityState = null;
	private PositionTracker positionTracker;
	private EntityTracker entityTracker;
	public BlockDataTracker blockDataTracker;
	public BlockAreaTracker blockAreaTracker;
	public final @Nullable String instantSave;
	private int tick = 0, diedOnTick = 0;
	private boolean died = false;
	private int lastHandUse = Integer.MIN_VALUE / 2;
	private int lastEntityUse = Integer.MIN_VALUE / 2;
	private boolean isMining = false;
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
		this.instantSave = instantSave;
		startPart();
	}

	/** Every dimension is recorded separately. */
	private void startPart()
	{
		data = RecordingData.forWriting();
		entityState = null;
		partStartTick = tick;
		lastDimension = recordedPlayer.level().dimension();
		positionTracker = new PositionTracker(recordedPlayer, false, recordedPlayer.position());
		entityTracker = new EntityTracker(this);
		blockDataTracker = new BlockDataTracker(this);
		blockAreaTracker = new BlockAreaTracker(this);

		positionTracker.writeStartPos(data);
		data.assignedProfile = RecordingData.AssignedProfile.create(recordedPlayer.getGameProfile(), config.getAssignProfile());
		//? if >=1.21.11 {
		if (config.getAssignDimension()) { data.dimensionId = recordedPlayer.level().dimension().identifier(); }
		//?} elif <1.21.11 {
		/*if (config.getAssignDimension()) { data.dimensionId = recordedPlayer.level().dimension().location(); }
		*///?}
	}

	public void start(boolean sendMessage)
	{
		entityState = null;
		setState(State.RECORDING);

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
			boolean success = previousParts.isEmpty()
					? RecordingFiles.save(CommandOutput.LOGS, recordingFile, name, data)
					: RecordingFiles.saveParts(CommandOutput.LOGS, name, getParts());
			if (!success) { return; }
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
				addMessage(Component.translatable("multiplayer.player.left", recordedPlayer.getDisplayName()).withStyle(ChatFormatting.YELLOW));
				addAction(Leave.INSTANCE);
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

		int actionCount = data.actions.size();
		RecordedEntityState newEntityState = new RecordedEntityState(recordedPlayer);
		newEntityState.saveDifference(data.actions, entityState);
		markSwing(actionCount);
		entityState = newEntityState;
		blockAreaTracker.onTick();
		blockDataTracker.onTick(recordedPlayer);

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
			if (getOnChangeDimension() == MocapOnChangeDimension.CONTINUE_RECORDING)
			{
				positionTracker.teleportFarAway(data.actions); // it would stay there until the end of the scene
				addTickAction();
				previousParts.add(new Part(data, partStartTick));
				startPart();
				return;
			}
			onDimensionChange();
			lastDimension = recordedPlayer.level().dimension();
		}

		addTickAction();
	}

	private MocapOnChangeDimension getOnChangeDimension()
	{
		MocapOnChangeDimension val = config.getOnChangeDimension();
		return val == MocapOnChangeDimension.CONTINUE_RECORDING && source.isAPI ? MocapOnChangeDimension.END_RECORDING : val;
	}

	public boolean hasMultipleParts()
	{
		return !previousParts.isEmpty();
	}

	public List<Part> getParts()
	{
		List<Part> parts = new ArrayList<>(previousParts);
		parts.add(new Part(data, partStartTick));
		return parts;
	}

	private Component getTimerComponent()
	{
		return Component.literal(String.format(Locale.ROOT, "● %d:%05.2f (%d)", tick / 1200, (tick % 1200) / 20.0, tick)).withStyle(ChatFormatting.RED);
	}

	/** Swings also happen after e.g. placing a block, in such case actor shouldn't hit anything. */
	private void markSwing(int firstAction)
	{
		if (!isMining && tick - lastHandUse > 2) { return; }
		for (int i = firstAction; i < data.actions.size(); i++)
		{
			if (data.actions.get(i) instanceof Swing)
			{
				data.actions.add(i, SwingWithoutHit.INSTANCE);
				return;
			}
		}
	}

	/** Called when player uses, places, drops or starts mining something. */
	public void onHandUsed(boolean startedMining)
	{
		lastHandUse = tick;
		isMining = startedMining;
	}

	public void onEntityUsed()
	{
		lastEntityUse = tick;
	}

	/** Used or carrying a menu opened by the player, so its data might have been changed. */
	public boolean isUsingEntity(Entity entity)
	{
		boolean isMenuOpen = recordedPlayer.containerMenu != recordedPlayer.inventoryMenu;
		return (isMenuOpen || tick - lastEntityUse <= 2) && recordedPlayer.distanceToSqr(entity) < 16.0 * 16.0;
	}

	private void onDimensionChange()
	{
		if (getOnChangeDimension() != MocapOnChangeDimension.NOTHING)
		{
			positionTracker.teleportFarAway(data.actions);
		}

		switch (getOnChangeDimension())
		{
			case NOTHING -> {}
			case END_RECORDING -> selfStop(true);
			case SPLIT_RECORDING -> splitRecording(recordedPlayer);
			default -> throw new RuntimeException("Unknown state: " + getOnChangeDimension());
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
		positionTracker.onTick(data.actions, null); // moved before respawning, otherwise actor would be seen falling from the sky
		voiceRecorder.clear();
		addAction(Respawn.INSTANCE);
	}

	private void selfStop(boolean requiresSafeDiscard)
	{
		this.requiresSafeDiscard = requiresSafeDiscard;
		setState(State.WAITING_FOR_DECISION);

		// after death player has to decide, as it could be unintended
		if (instantSave != null && !requiresSafeDiscard && RecordingManager.saveSingle(CommandOutput.LOGS, this, instantSave, false))
		{
			if (source.player != null) { Utils.sendMessage(source.player, "recording.stop.instant_save", instantSave); }
			RecordingManager.removeContext(this);
			return;
		}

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

	private void addMessage(@Nullable Component component)
	{
		ActorMessage message = ActorMessage.create(component, recordedPlayer.getName().getString());
		if (message != null) { addAction(message); }
	}

	public void recordDeath(Component msg)
	{
		if (died) return;

		addMessage(msg);
		addAction(Die.INSTANCE);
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
		voiceRecorder.setActive(state == State.RECORDING && config.getRecordVoice());
		MocapEvents.RECORDING_CHANGE_STATE.invoker.onRecordingChangeState(ActiveRecording.get(this), prevState);
	}

	/** Part of the recording in a single dimension, start tick is counted from the beginning of the whole recording. */
	public record Part(RecordingData data, int startTick) {}
}
