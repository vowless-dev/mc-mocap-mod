package net.mt1006.mocap.mocap.files;

import net.minecraft.world.phys.Vec3;
import net.mt1006.mocap.api.v1.extension.actions.MocapAction;
import net.mt1006.mocap.api.v1.extension.actions.MocapBlockAction;
import net.mt1006.mocap.api.v1.extension.actions.MocapStateAction;
import net.mt1006.mocap.api.v1.extension.actions.MocapTickAction;
import net.mt1006.mocap.mocap.actions.*;
import net.mt1006.mocap.mocap.actions.deprecated.HeadRotation;
import net.mt1006.mocap.mocap.actions.deprecated.MovementLegacy;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Creates a new recording from part of an existing one.
 * State from before the new start (position, pose, items, entities, blocks, etc.) is squashed into its first tick.
 */
public class RecordingTrimmer
{
	private static final int MAIN_ENTITY = Integer.MIN_VALUE;
	private record Key(int entityId, Class<?> type) {}

	private final RecordingData source;
	private final long start, end;
	private final Map<Object, MocapAction> initialActions = new LinkedHashMap<>();
	private final List<MocapAction> actions = new ArrayList<>();

	private RecordingTrimmer(RecordingData source, long start, long end)
	{
		this.source = source;
		this.start = start;
		this.end = end;
	}

	/** Old recordings use position format that can't be trimmed. */
	public static boolean isSupported(RecordingData data)
	{
		return data.actions.stream().noneMatch((a) -> a instanceof MovementLegacy || a instanceof HeadRotation
				|| (a instanceof EntityAction e && (e.getAction() instanceof MovementLegacy || e.getAction() instanceof HeadRotation)));
	}

	/** Keeps ticks from start (inclusive) to end (exclusive). */
	public static RecordingData trim(RecordingData source, long start, long end)
	{
		return new RecordingTrimmer(source, start, end).trim();
	}

	private RecordingData trim()
	{
		long tick = 0;
		for (MocapAction action : source.actions)
		{
			if (tick >= end) { break; }

			if (action instanceof MocapTickAction tickAction)
			{
				long nextTick = tick + tickAction.getTickCount();
				addTicks(Math.min(nextTick, end) - Math.max(tick, start));
				tick = nextTick;
			}
			else if (tick < start) { addInitialAction(action); }
			else { actions.add(action); }
		}

		RecordingData data = RecordingData.forWriting();
		data.dimensionId = source.dimensionId;
		data.assignedProfile = source.assignedProfile;
		data.endsWithDeath = source.endsWithDeath && end >= source.tickCount;
		data.startPos = source.startPos;
		data.startRot[0] = source.startRot[0];
		data.startRot[1] = source.startRot[1];

		if (initialActions.get(new Key(MAIN_ENTITY, Movement.class)) instanceof Movement movement)
		{
			data.startPos = movement.getNewPosition(source.startPos, source.startPos);
			movement.copyRotation(data.startRot);
		}

		initialActions.values().forEach((a) -> addRebased(data, a));
		actions.forEach((a) -> addRebased(data, a));
		return data;
	}

	private void addTicks(long count)
	{
		while (count > 0)
		{
			int number = (int)Math.min(count, 255);
			actions.add(number == 1 ? NextTick.INSTANCE : new SkipTicks(number));
			count -= number;
		}
	}

	private void addInitialAction(MocapAction action)
	{
		//? if >=1.20.6 {
		switch (action)
		//?} elif <1.20.6 {
		/*if (action instanceof EntityUpdate update && update.isHurt()) { return; }
		if (action instanceof EntityUpdate update && update.isRemoval())
		*///?}
		{
			//? if >=1.20.6 {
			case EntityUpdate update when update.isHurt() -> {}
			case EntityUpdate update when update.isRemoval() ->
					initialActions.values().removeIf((a) -> (a instanceof EntityUpdate u && !u.isDismount() && u.getId() == update.getId())
							|| (a instanceof EntityAction e && e.getId() == update.getId()));
			case EntityUpdate update when update.isMount() || update.isDismount() -> put("riding", action);
			case EntityAction entityAction -> addInitialState(entityAction.getId(), entityAction.getAction());
			case BreakBlock breakBlock -> put(new Object(), breakBlock.toSilentAction());
			case PlaceBlock placeBlock -> put(new Object(), placeBlock.toSilentAction());
			case Respawn ignored -> initialActions.values().removeIf((a) -> a instanceof Die);
			case ChatMessage ignored -> {}
			case BreakBlockProgress ignored -> {}
			case Hurt ignored -> {}
			case Explosion ignored -> {}
			case Voice ignored -> {}
			case PickUpItem ignored -> {}
			case SwingWithoutHit ignored -> {}
			case ActorMessage ignored -> {}
			default -> addInitialState(MAIN_ENTITY, action);
			//?} elif <1.20.6 {
			/*initialActions.values().removeIf((a) -> (a instanceof EntityUpdate u && !u.isDismount() && u.getId() == update.getId())
					|| (a instanceof EntityAction e && e.getId() == update.getId()));
			*///?}
		}
	//? if <1.20.6 {
		/*else if (action instanceof EntityUpdate update && (update.isMount() || update.isDismount())) { put("riding", action); }
		else if (action instanceof EntityAction entityAction) { addInitialState(entityAction.getId(), entityAction.getAction()); }
		else if (action instanceof BreakBlock breakBlock) { put(new Object(), breakBlock.toSilentAction()); }
		else if (action instanceof PlaceBlock placeBlock) { put(new Object(), placeBlock.toSilentAction()); }
		else if (action instanceof Respawn) { initialActions.values().removeIf((a) -> a instanceof Die); }
		else if (!isMomentary(action)) { addInitialState(MAIN_ENTITY, action); }
	}

	/^* They don't matter anymore after they happened. ^/
	private static boolean isMomentary(MocapAction action)
	{
		return action instanceof ChatMessage || action instanceof BreakBlockProgress || action instanceof Hurt || action instanceof Explosion
				|| action instanceof Voice || action instanceof PickUpItem || action instanceof SwingWithoutHit || action instanceof ActorMessage;
	*///?}
	}

	private void addInitialState(int entityId, MocapAction action)
	{
		if (action instanceof Swing || action instanceof Hurt) { return; }

		if (action instanceof Movement movement)
		{
			Key key = new Key(entityId, Movement.class);
			MocapAction previous = initialActions.get(key);
			if (previous instanceof EntityAction entityAction) { previous = entityAction.getAction(); }
			put(key, wrap(entityId, previous instanceof Movement older ? Movement.merge(older, movement) : movement));
		}
		else
		{
			put(action instanceof MocapStateAction ? new Key(entityId, action.getClass()) : new Object(), wrap(entityId, action));
		}
	}

	private void put(Object key, MocapAction action)
	{
		// removed first to change its order - entity needs to be added before any changes to its state
		initialActions.remove(key);
		initialActions.put(key, action);
	}

	private static MocapAction wrap(int entityId, MocapAction action)
	{
		return entityId == MAIN_ENTITY ? action : new EntityAction(entityId, action);
	}

	private void addRebased(RecordingData data, @Nullable MocapAction action)
	{
		Vec3 oldStart = source.startPos, newStart = data.startPos;

		if (action instanceof Movement movement) { action = movement.rebase(oldStart, newStart); }
		else if (action instanceof EntityAction entityAction && entityAction.getAction() instanceof Movement movement)
		{
			action = new EntityAction(entityAction.getId(), movement.rebase(oldStart, newStart));
		}

		data.actions.add(action);
		if (action instanceof MocapBlockAction blockAction) { data.blockActions.add(blockAction); }
	}
}
