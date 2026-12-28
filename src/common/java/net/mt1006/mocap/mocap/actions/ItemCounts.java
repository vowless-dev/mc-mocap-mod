package net.mt1006.mocap.mocap.actions;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.mt1006.mocap.api.v1.extension.MocapRecordingData;
import net.mt1006.mocap.api.v1.extension.actions.MocapActionContext;
import net.mt1006.mocap.api.v1.extension.actions.MocapStateAction;
import net.mt1006.mocap.mixin.fields.LivingEntityFields;
import org.jetbrains.annotations.Nullable;

/** Sizes of item stacks, as {@link ChangeItem} always sets them to 1. Has to be executed after it. */
public class ItemCounts implements MocapStateAction
{
	private static final EquipmentSlot[] SLOTS = {EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND, EquipmentSlot.FEET,
			//? if >=1.21.5 {
			EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD, EquipmentSlot.BODY, EquipmentSlot.SADDLE};
			//?} elif <1.20.6 {
			/*EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD};
			*///?} elif >=1.20.6 && <1.21.5 {
			/*EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD, EquipmentSlot.BODY};
			*///?}
	private final byte[] counts;
	private final ItemStack @Nullable[] itemStacks; // null if it was loaded from a file

	private ItemCounts(LivingEntity entity)
	{
		counts = new byte[SLOTS.length];
		itemStacks = new ItemStack[SLOTS.length];
		for (int i = 0; i < SLOTS.length; i++)
		{
			ItemStack itemStack = entity.getItemBySlot(SLOTS[i]);
			counts[i] = (byte)Math.max(Math.min(itemStack.getCount(), Byte.MAX_VALUE), 1);
			itemStacks[i] = counts[i] > 1 ? itemStack.copy() : ItemStack.EMPTY;
		}
	}

	public ItemCounts(Reader reader)
	{
		counts = new byte[reader.readByte()];
		for (int i = 0; i < counts.length; i++) { counts[i] = reader.readByte(); }
		itemStacks = null;
	}

	public static @Nullable ItemCounts fromEntity(Entity entity)
	{
		return entity instanceof LivingEntity livingEntity ? new ItemCounts(livingEntity) : null;
	}

	@Override public boolean differs(MocapStateAction previousAction)
	{
		ItemCounts previous = (ItemCounts)previousAction;
		if (itemStacks == null || previous.itemStacks == null) { return true; }

		for (int i = 0; i < SLOTS.length; i++)
		{
			// changing any item resets all counts
			if (counts[i] != previous.counts[i] || !ItemStack.matches(itemStacks[i], previous.itemStacks[i])) { return true; }
		}
		return false;
	}

	@Override public boolean shouldBeInitialized()
	{
		for (byte count : counts)
		{
			if (count > 1) { return true; }
		}
		return false;
	}

	@Override public void write(Writer writer, MocapRecordingData data)
	{
		writer.addByte((byte)counts.length);
		for (byte count : counts) { writer.addByte(count); }
	}

	@Override public Result execute(MocapActionContext ctx)
	{
		LivingEntity entity = ctx.getLivingEntityOrDummyPlayer();
		if (entity == null) { return Result.IGNORED; }

		for (int i = 0; i < Math.min(counts.length, SLOTS.length); i++)
		{
			ItemStack itemStack = entity.getItemBySlot(SLOTS[i]);
			if (!itemStack.isEmpty()) { itemStack.setCount(counts[i]); }
		}
		if (entity instanceof Player) { ((LivingEntityFields)entity).callDetectEquipmentUpdates(); }
		return Result.OK;
	}
}
