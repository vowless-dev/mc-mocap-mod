//? if <1.20.2 {
/*package net.vowless.mocapcurios;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.mt1006.mocap.api.v1.extension.MocapRecordingData;
import net.mt1006.mocap.api.v1.extension.actions.MocapActionContext;
import net.mt1006.mocap.api.v1.extension.actions.MocapStateAction;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/^* Everything a player wears in these slots. Empty ones aren't saved. ^/
public class WornItems implements MocapStateAction
{
	private static final byte COSMETIC = 1, HIDDEN = 2;
	/^* Items in backpacks of Sophisticated Backpacks are saved in the world, players could take them out of the actor's backpack. ^/
	private static final String LINK_TO_CONTENTS = "contentsUuid";
	private static final Map<Player, Snapshot> cache = new WeakHashMap<>();
	private final List<Entry> entries;

	private WornItems(List<Entry> entries)
	{
		this.entries = entries;
	}

	public WornItems(Reader reader)
	{
		int size = reader.readPackedInt();
		entries = new ArrayList<>(size);
		for (int i = 0; i < size; i++)
		{
			entries.add(new Entry(reader.readString(), reader.readPackedInt(), reader.readByte(), reader.readString()));
		}
	}

	/^* Called every tick, so items are encoded only after something changed. ^/
	public static @Nullable WornItems fromEntity(Entity entity)
	{
		if (!(entity instanceof Player player)) { return null; }

		List<WornItem> items = SlotAccess.get(player);
		Snapshot last = cache.get(player);
		if (last != null && last.matches(items)) { return last.state; }

		WornItems state = new WornItems(new ArrayList<>(items.size()));
		for (WornItem item : items)
		{
			String data = item.itemStack().save(new CompoundTag()).toString();
			byte flags = (byte)((item.cosmetic() ? COSMETIC : 0) | (item.visible() ? 0 : HIDDEN));
			state.entries.add(new Entry(item.slot(), item.index(), flags, data));
		}
		cache.put(player, new Snapshot(items.stream().map(WornItem::copy).toList(), state));
		return state;
	}

	@Override public boolean differs(MocapStateAction previousAction)
	{
		return previousAction != this && !entries.equals(((WornItems)previousAction).entries);
	}

	@Override public void write(Writer writer, MocapRecordingData recordingData)
	{
		writer.addPackedInt(entries.size());
		for (Entry entry : entries)
		{
			writer.addString(entry.slot);
			writer.addPackedInt(entry.index);
			writer.addByte(entry.flags);
			writer.addString(entry.item);
		}
	}

	@Override public Result execute(MocapActionContext ctx)
	{
		if (!(ctx.getEntity() instanceof Player actor)) { return Result.IGNORED; }

		List<WornItem> items = new ArrayList<>(entries.size());
		for (Entry entry : entries)
		{
			ItemStack itemStack = decode(entry.item);
			if (itemStack.isEmpty()) { continue; }
			items.add(new WornItem(entry.slot, entry.index, (entry.flags & COSMETIC) != 0, (entry.flags & HIDDEN) == 0, itemStack));
		}
		SlotAccess.set(actor, items);
		return Result.OK;
	}

	/^* Empty if the item is from a mod that isn't installed. ^/
	private static ItemStack decode(String data)
	{
		try
		{
			ItemStack itemStack = ItemStack.of(TagParser.parseTag(data));
			if (itemStack.hasTag()) { itemStack.removeTagKey(LINK_TO_CONTENTS); }
			return itemStack;
		}
		catch (Exception e)
		{
			MocapCurios.LOGGER.warn("Skipped item that can't be loaded: {}", e.getMessage());
			return ItemStack.EMPTY;
		}
	}

	private record Entry(String slot, int index, byte flags, String item) {}

	private record Snapshot(List<WornItem> items, WornItems state)
	{
		private boolean matches(List<WornItem> current)
		{
			if (items.size() != current.size()) { return false; }
			for (int i = 0; i < items.size(); i++)
			{
				if (!items.get(i).matches(current.get(i))) { return false; }
			}
			return true;
		}
	}
}

*///?}