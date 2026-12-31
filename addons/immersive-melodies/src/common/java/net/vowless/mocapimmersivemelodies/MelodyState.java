package net.vowless.mocapimmersivemelodies;

import immersive_melodies.item.InstrumentItem;
import com.mojang.datafixers.util.Pair;
import net.minecraft.network.protocol.game.ClientboundSetEquipmentPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.mt1006.mocap.api.v1.extension.MocapRecordingData;
import net.mt1006.mocap.api.v1.extension.actions.MocapActionContext;
import net.mt1006.mocap.api.v1.extension.actions.MocapStateAction;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Instruments remember when their song started as a game time, and players hear the part at "now - start".
 * The recorded items keep the start from the recording, so actors would play from the wrong point.
 * This state stores how far into the song each hand was, and moves the start of the actor's instrument to match.
 */
public class MelodyState implements MocapStateAction
{
	private static final InteractionHand[] HANDS = InteractionHand.values();

	// per hand: start and pause in the recording (only to see changes), how far the song was, whether it's paused
	private final long[] start = new long[HANDS.length], paused = new long[HANDS.length], elapsed = new long[HANDS.length];
	private final boolean[] has = new boolean[HANDS.length], isPaused = new boolean[HANDS.length];

	private MelodyState() {}

	public static MelodyState read(Reader reader, MocapRecordingData data)
	{
		MelodyState state = new MelodyState();
		int count = reader.readPackedInt();
		for (int i = 0; i < count; i++)
		{
			boolean has = reader.readBoolean();
			if (!has) { continue; }
			long elapsed = reader.readLong();
			boolean paused = reader.readBoolean();
			if (i >= HANDS.length) { continue; }
			state.has[i] = true;
			state.elapsed[i] = elapsed;
			state.isPaused[i] = paused;
		}
		return state;
	}

	public static @Nullable MelodyState fromEntity(Entity entity)
	{
		if (!(entity instanceof LivingEntity living)) { return null; }
		MelodyState state = new MelodyState();
		long now = entity.level().getGameTime();
		for (int i = 0; i < HANDS.length; i++)
		{
			ItemStack stack = living.getItemInHand(HANDS[i]);
			Long start = stack.getItem() instanceof InstrumentItem ? getStart(stack) : null;
			if (start == null) { continue; }
			Long paused = getPaused(stack);
			state.has[i] = true;
			state.start[i] = start;
			state.paused[i] = paused != null ? paused : -1;
			state.isPaused[i] = paused != null;
			state.elapsed[i] = (paused != null ? paused : now) - start;
		}
		return state;
	}

	@Override public boolean differs(MocapStateAction previousAction)
	{
		MelodyState previous = (MelodyState)previousAction;
		for (int i = 0; i < HANDS.length; i++)
		{
			if (has[i] != previous.has[i] || start[i] != previous.start[i] || paused[i] != previous.paused[i]) { return true; }
		}
		return false;
	}

	@Override public boolean shouldBeInitialized()
	{
		for (boolean h : has) { if (h) { return true; } }
		return false;
	}

	@Override public void write(Writer writer, MocapRecordingData recordingData)
	{
		writer.addPackedInt(HANDS.length);
		for (int i = 0; i < HANDS.length; i++)
		{
			writer.addBoolean(has[i]);
			if (!has[i]) { continue; }
			writer.addLong(elapsed[i]);
			writer.addBoolean(isPaused[i]);
		}
	}

	@Override public Result execute(MocapActionContext ctx)
	{
		if (!(ctx.getEntity() instanceof LivingEntity living)) { return Result.IGNORED; }
		long now = living.level().getGameTime();
		for (int i = 0; i < HANDS.length; i++)
		{
			if (!has[i]) { continue; }
			ItemStack stack = living.getItemInHand(HANDS[i]);
			if (!(stack.getItem() instanceof InstrumentItem)) { continue; }

			// a copy, so that the change of the item is noticed and sent to the players
			ItemStack copy = stack.copy();
			setTimes(copy, now - elapsed[i], isPaused[i] ? now : null);
			living.setItemInHand(HANDS[i], copy);

			// actors aren't ticked like players, so the change has to be sent to the players watching
			EquipmentSlot slot = HANDS[i] == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
			ctx.broadcast(new ClientboundSetEquipmentPacket(living.getId(), List.of(Pair.of(slot, copy.copy()))));
		}
		return Result.OK;
	}

	private static @Nullable Long getStart(ItemStack stack)
	{
		//? if >=1.20.6 {
		return stack.get(InstrumentItem.START_TIME);
		//?} else {
		/*return stack.getTag() != null && stack.getTag().contains(InstrumentItem.TAG_START_TIME) ? stack.getTag().getLong(InstrumentItem.TAG_START_TIME) : null;
		*///?}
	}

	private static @Nullable Long getPaused(ItemStack stack)
	{
		//? if >=1.20.6 {
		return stack.get(InstrumentItem.PAUSED_TIME);
		//?} else {
		/*return stack.getTag() != null && stack.getTag().contains(InstrumentItem.TAG_PAUSED_TIME) ? stack.getTag().getLong(InstrumentItem.TAG_PAUSED_TIME) : null;
		*///?}
	}

	private static void setTimes(ItemStack stack, long start, @Nullable Long paused)
	{
		//? if >=1.20.6 {
		stack.set(InstrumentItem.START_TIME, start);
		if (paused != null) { stack.set(InstrumentItem.PAUSED_TIME, paused); }
		else { stack.remove(InstrumentItem.PAUSED_TIME); }
		//?} else {
		/*stack.getOrCreateTag().putLong(InstrumentItem.TAG_START_TIME, start);
		if (paused != null) { stack.getOrCreateTag().putLong(InstrumentItem.TAG_PAUSED_TIME, paused); }
		else { stack.getOrCreateTag().remove(InstrumentItem.TAG_PAUSED_TIME); }
		*///?}
	}
}
