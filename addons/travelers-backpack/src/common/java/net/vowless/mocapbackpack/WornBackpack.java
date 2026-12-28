package net.vowless.mocapbackpack;

//? if >=1.20.6 {
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
//?}
import net.minecraft.nbt.CompoundTag;
//? if >=1.20.6 {
import net.minecraft.nbt.NbtOps;
//?}
import net.minecraft.nbt.TagParser;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.mt1006.mocap.api.v1.extension.MocapRecordingData;
import net.mt1006.mocap.api.v1.extension.actions.MocapActionContext;
import net.mt1006.mocap.api.v1.extension.actions.MocapStateAction;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/** Backpack on the back of the player, without items stored in it. */
public class WornBackpack implements MocapStateAction
{
	//? if >=1.20.6 {
	private static final String CONTENTS = "travelersbackpack:backpack_container";
	//?} elif <1.20.6 {
	/*private static final List<String> CONTENTS = List.of("Inventory", "CraftingInventory");
	*///?}
	private static final Map<Player, Encoded> cache = new WeakHashMap<>();
	private final String backpack;

	private WornBackpack(String backpack)
	{
		this.backpack = backpack;
	}

	public WornBackpack(Reader reader)
	{
		this(reader.readString());
	}

	public static @Nullable WornBackpack fromEntity(Entity entity)
	{
		return entity instanceof Player player ? new WornBackpack(encode(player, MocapBackpack.access.get(player))) : null;
	}

	/** Backpacks can have a lot of data, so it's encoded only after they change. */
	private static String encode(Player player, ItemStack itemStack)
	{
		if (itemStack.isEmpty()) { return ""; }

		Encoded last = cache.get(player);
		if (last != null && ItemStack.matches(last.itemStack, itemStack)) { return last.data; }

		ItemStack copy = itemStack.copy();
		//? if >=1.20.6 {
		List<DataComponentType<?>> contents = copy.getComponents().keySet().stream()
				.filter((type) -> CONTENTS.equals(String.valueOf(BuiltInRegistries.DATA_COMPONENT_TYPE.getKey(type)))).toList();
		contents.forEach(copy::remove);
		//?} elif <1.20.6 {
		/*if (copy.getTag() != null) { CONTENTS.forEach(copy.getTag()::remove); }
		copy.setCount(1);
		*///?}

		//? if >=1.20.6 {
		String data = ItemStack.CODEC.encodeStart(player.registryAccess().createSerializationContext(NbtOps.INSTANCE), copy)
				.resultOrPartial((error) -> MocapBackpack.LOGGER.warn("Failed to save backpack: {}", error)).map(String::valueOf).orElse("");
		//?} elif <1.20.6 {
		/*String data = copy.save(new CompoundTag()).toString();
		*///?}
		cache.put(player, new Encoded(itemStack.copy(), data));
		return data;
	}

	@Override public boolean differs(MocapStateAction previousAction)
	{
		return !backpack.equals(((WornBackpack)previousAction).backpack);
	}

	@Override public boolean shouldBeInitialized()
	{
		return !backpack.isEmpty();
	}

	@Override public void write(Writer writer, MocapRecordingData recordingData)
	{
		writer.addString(backpack);
	}

	@Override public Result execute(MocapActionContext ctx)
	{
		if (!(ctx.getEntity() instanceof Player actor)) { return Result.IGNORED; }

		try
		{
			ItemStack itemStack = ItemStack.EMPTY;
			//? if >=1.21.5 {
			if (!backpack.isEmpty())
			{
				CompoundTag tag = TagParser.parseCompoundFully(backpack);
				itemStack = ItemStack.CODEC.parse(actor.registryAccess().createSerializationContext(NbtOps.INSTANCE), tag).getOrThrow();
			}
			//?} elif <1.20.6 {
			/*if (!backpack.isEmpty()) { itemStack = ItemStack.of(TagParser.parseTag(backpack)); }
			*///?} elif >=1.20.6 && <1.21.5 {
			/*if (!backpack.isEmpty())
			{
				CompoundTag tag = TagParser.parseTag(backpack);
				itemStack = ItemStack.CODEC.parse(actor.registryAccess().createSerializationContext(NbtOps.INSTANCE), tag).getOrThrow();
			}
			*///?}
			MocapBackpack.access.set(actor, itemStack);
		}
		catch (Exception e)
		{
			MocapBackpack.LOGGER.warn("Failed to load backpack", e);
			return Result.ERROR;
		}
		return Result.OK;
	}

	private record Encoded(ItemStack itemStack, String data) {}
}
