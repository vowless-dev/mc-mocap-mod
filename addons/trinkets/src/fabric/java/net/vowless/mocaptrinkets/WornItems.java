//? if <26.1 {
/*package net.vowless.mocaptrinkets;

//? if >=1.20.6 && <26.1 {
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.NbtOps;
//?} elif <1.20.6 {
/^import net.minecraft.nbt.CompoundTag;
^///?}
import net.minecraft.nbt.TagParser;
//? if =1.21.11 {
import net.minecraft.resources.Identifier;
//?} elif >=1.20.6 && <1.21.11 {
/^import net.minecraft.resources.ResourceLocation;
^///?}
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
	/^* Items in backpacks of Sophisticated Backpacks are saved in the world, players could take them out of the actor's backpack. ^/
	//? if =1.21.11 {
	private static final List<Identifier> LINKS_TO_CONTENTS = List.of(Identifier.parse("sophisticatedcore:storage_uuid"),
			Identifier.parse("sophisticatedcore:linked_storage_endpoint"));
	//?} elif <1.20.6 {
	/^private static final String LINK_TO_CONTENTS = "contentsUuid";
	^///?} elif =1.20.6 {
	/^private static final List<ResourceLocation> LINKS_TO_CONTENTS = List.of(new ResourceLocation("sophisticatedcore:storage_uuid"),
			new ResourceLocation("sophisticatedcore:linked_storage_endpoint"));
	^///?} elif >=1.21.1 && <1.21.11 {
	/^private static final List<ResourceLocation> LINKS_TO_CONTENTS = List.of(ResourceLocation.parse("sophisticatedcore:storage_uuid"),
			ResourceLocation.parse("sophisticatedcore:linked_storage_endpoint"));
	^///?}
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
			entries.add(new Entry(reader.readString(), reader.readPackedInt(), reader.readString()));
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
			//? if >=1.20.6 && <26.1 {
			String data = encode(player, item.itemStack());
			if (data != null) { state.entries.add(new Entry(item.slot(), item.index(), data)); }
			//?} elif <1.20.6 {
			/^String data = item.itemStack().save(new CompoundTag()).toString();
			state.entries.add(new Entry(item.slot(), item.index(), data));
			^///?}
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
			writer.addString(entry.item);
		}
	}

	@Override public Result execute(MocapActionContext ctx)
	{
		if (!(ctx.getEntity() instanceof Player actor)) { return Result.IGNORED; }

		List<WornItem> items = new ArrayList<>(entries.size());
		for (Entry entry : entries)
		{
			//? if >=1.20.6 && <26.1 {
			ItemStack itemStack = decode(actor, entry.item);
			//?} elif <1.20.6 {
			/^ItemStack itemStack = decode(entry.item);
			^///?}
			if (!itemStack.isEmpty()) { items.add(new WornItem(entry.slot, entry.index, itemStack)); }
		}
		SlotAccess.set(actor, items);
		return Result.OK;
	}

	//? if >=1.20.6 && <26.1 {
	private static @Nullable String encode(Player player, ItemStack itemStack)
	{
		return ItemStack.CODEC.encodeStart(player.registryAccess().createSerializationContext(NbtOps.INSTANCE), itemStack)
				.resultOrPartial((error) -> MocapTrinkets.LOGGER.warn("Failed to save item: {}", error)).map(String::valueOf).orElse(null);
	}

	//?}
	/^* Empty if the item is from a mod that isn't installed. ^/
	//? if >=1.20.6 && <26.1 {
	private static ItemStack decode(Player actor, String data)
	//?} elif <1.20.6 {
	/^private static ItemStack decode(String data)
	^///?}
	{
		try
		{
			//? if >=1.21.5 && <26.1 {
			ItemStack itemStack = ItemStack.CODEC.parse(actor.registryAccess().createSerializationContext(NbtOps.INSTANCE), TagParser.parseCompoundFully(data)).getOrThrow();
			LINKS_TO_CONTENTS.forEach((id) -> BuiltInRegistries.DATA_COMPONENT_TYPE.getOptional(id).ifPresent(itemStack::remove));
			//?} elif <1.20.6 {
			/^ItemStack itemStack = ItemStack.of(TagParser.parseTag(data));
			if (itemStack.hasTag()) { itemStack.removeTagKey(LINK_TO_CONTENTS); }
			^///?} elif >=1.20.6 && <1.21.5 {
			/^ItemStack itemStack = ItemStack.CODEC.parse(actor.registryAccess().createSerializationContext(NbtOps.INSTANCE), TagParser.parseTag(data)).getOrThrow();
			LINKS_TO_CONTENTS.forEach((id) -> BuiltInRegistries.DATA_COMPONENT_TYPE.getOptional(id).ifPresent(itemStack::remove));
			^///?}
			return itemStack;
		}
		catch (Exception e)
		{
			MocapTrinkets.LOGGER.warn("Skipped item that can't be loaded: {}", e.getMessage());
			return ItemStack.EMPTY;
		}
	}

	private record Entry(String slot, int index, String item) {}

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