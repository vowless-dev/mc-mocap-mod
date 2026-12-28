package net.mt1006.mocap.mocap.actions;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
//? if >=1.21.8 {
import com.mojang.serialization.DynamicOps;
//?} elif >=1.20.6 && <1.21.8 {
/*import net.minecraft.core.RegistryAccess;
*///?}
import net.minecraft.core.registries.BuiltInRegistries;
//? if >=1.21.8 {
import net.minecraft.nbt.*;
//?} elif <1.21.8 {
/*import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
*///?}
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.mt1006.mocap.api.v1.extension.MocapRecordingData;
import net.mt1006.mocap.api.v1.extension.actions.MocapActionContext;
import net.mt1006.mocap.api.v1.extension.actions.MocapStateAction;
import net.mt1006.mocap.mixin.fields.LivingEntityFields;
import net.mt1006.mocap.utils.Utils;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class ChangeItem implements MocapStateAction
{
	private static final int ITEM_COUNT_LEGACY = 6;
	//? if >=1.21.5 {
	private static final int ITEM_COUNT = 8;
	//?} elif <1.21.5 {
	/*private static final int ITEM_COUNT = 7;
	*///?}
	private final byte itemCount;
	private final List<ItemData> items = new ArrayList<>();

	public static @Nullable ChangeItem fromEntity(Entity entity)
	{
		return (entity instanceof LivingEntity livingEntity) ? new ChangeItem(livingEntity) : null;
	}

	private ChangeItem(LivingEntity entity)
	{
		//? if >=1.21.8 {
		DynamicOps<Tag> ops = entity.registryAccess().createSerializationContext(NbtOps.INSTANCE);

		addItem(entity.getMainHandItem(), ops);
		addItem(entity.getOffhandItem(), ops);
		addItem(entity.getItemBySlot(EquipmentSlot.FEET), ops);
		addItem(entity.getItemBySlot(EquipmentSlot.LEGS), ops);
		addItem(entity.getItemBySlot(EquipmentSlot.CHEST), ops);
		addItem(entity.getItemBySlot(EquipmentSlot.HEAD), ops);
		addItem(entity.getItemBySlot(EquipmentSlot.BODY), ops);
		addItem(entity.getItemBySlot(EquipmentSlot.SADDLE), ops);
		//?} elif <1.20.6 {
		/*addItem(entity.getMainHandItem(), entity);
		addItem(entity.getOffhandItem(), entity);
		addItem(entity.getItemBySlot(EquipmentSlot.FEET), entity);
		addItem(entity.getItemBySlot(EquipmentSlot.LEGS), entity);
		addItem(entity.getItemBySlot(EquipmentSlot.CHEST), entity);
		addItem(entity.getItemBySlot(EquipmentSlot.HEAD), entity);
		addItem(null, entity); // body armor of animals is in the chest slot in this version
		*///?} elif >=1.20.6 && <1.21.5 {
		/*addItem(entity.getMainHandItem(), entity);
		addItem(entity.getOffhandItem(), entity);
		addItem(entity.getItemBySlot(EquipmentSlot.FEET), entity);
		addItem(entity.getItemBySlot(EquipmentSlot.LEGS), entity);
		addItem(entity.getItemBySlot(EquipmentSlot.CHEST), entity);
		addItem(entity.getItemBySlot(EquipmentSlot.HEAD), entity);
		addItem(entity.getItemBySlot(EquipmentSlot.BODY), entity);
		*///?} elif =1.21.5 {
		/*addItem(entity.getMainHandItem(), entity);
		addItem(entity.getOffhandItem(), entity);
		addItem(entity.getItemBySlot(EquipmentSlot.FEET), entity);
		addItem(entity.getItemBySlot(EquipmentSlot.LEGS), entity);
		addItem(entity.getItemBySlot(EquipmentSlot.CHEST), entity);
		addItem(entity.getItemBySlot(EquipmentSlot.HEAD), entity);
		addItem(entity.getItemBySlot(EquipmentSlot.BODY), entity);
		addItem(entity.getItemBySlot(EquipmentSlot.SADDLE), entity);
		*///?}

		int itemCounter = 0;
		for (int i = 0; i < ITEM_COUNT; i++)
		{
			if (items.get(i).type != ItemDataType.NO_ITEM) { itemCounter = i + 1; }
		}
		itemCount = (byte)itemCounter;
	}

	public ChangeItem(Reader reader, MocapRecordingData data)
	{
		byte firstByte = reader.readByte();

		if (firstByte >= 0)
		{
			// backwards compatibility
			reader.shift(-1);
			itemCount = ITEM_COUNT_LEGACY;
		}
		else
		{
			itemCount = (byte)(firstByte != Byte.MIN_VALUE ? -firstByte : 0);
		}

		for (int i = 0; i < itemCount; i++) { items.add(new ItemData(reader, data)); }
	}

	//? if >=1.21.8 {
	private void addItem(@Nullable ItemStack itemStack, DynamicOps<Tag> ops)
	//?} elif <1.21.8 {
	/*private void addItem(@Nullable ItemStack itemStack, Entity entity)
	*///?}
	{
		//? if >=1.21.8 {
		items.add(ItemData.get(itemStack, ops));
		//?} elif <1.20.6 {
		/*items.add(ItemData.get(itemStack));
		*///?} elif >=1.20.6 && <1.21.8 {
		/*items.add(ItemData.get(itemStack, entity.registryAccess()));
		*///?}
	}

	private void setEntityItems(LivingEntity entity)
	{
		//? if >=1.21.8 {
		DynamicOps<Tag> ops = entity.registryAccess().createSerializationContext(NbtOps.INSTANCE);
		//?}
		for (int i = 0; i < ITEM_COUNT; i++)
		{
			ItemData item = i < itemCount ? items.get(i) : ItemData.EMPTY;
			//? if >=1.21.8 {
			ItemStack itemStack = item.getItemStack(ops);
			//?} elif <1.20.6 {
			/*ItemStack itemStack = item.getItemStack();
			*///?} elif >=1.20.6 && <1.21.8 {
			/*ItemStack itemStack = item.getItemStack(entity.registryAccess());
			*///?}

			switch (i)
			{
				case 0 -> entity.setItemSlot(EquipmentSlot.MAINHAND, itemStack);
				case 1 -> entity.setItemSlot(EquipmentSlot.OFFHAND, itemStack);
				case 2 -> entity.setItemSlot(EquipmentSlot.FEET, itemStack);
				case 3 -> entity.setItemSlot(EquipmentSlot.LEGS, itemStack);
				case 4 -> entity.setItemSlot(EquipmentSlot.CHEST, itemStack);
				case 5 -> entity.setItemSlot(EquipmentSlot.HEAD, itemStack);
				//? if >=1.21.5 {
				case 6 -> entity.setItemSlot(EquipmentSlot.BODY, itemStack);
				case 7 -> entity.setItemSlot(EquipmentSlot.SADDLE, itemStack);
				//?} elif <1.20.6 {
				/*case 6 -> { if (!itemStack.isEmpty()) { entity.setItemSlot(EquipmentSlot.CHEST, itemStack); } }
				*///?} elif >=1.20.6 && <1.21.5 {
				/*case 6 -> entity.setItemSlot(EquipmentSlot.BODY, itemStack);
				*///?}
			}

			// for non-player living entities it's detected in their "tick" method
			if (entity instanceof Player) { ((LivingEntityFields)entity).callDetectEquipmentUpdates(); }
		}
	}

	@Override public boolean differs(MocapStateAction previousAction)
	{
		if (itemCount != ((ChangeItem)previousAction).itemCount) { return true; }

		for (int i = 0; i < itemCount; i++)
		{
			ItemData item1 = items.get(i);
			ItemData item2 = ((ChangeItem)previousAction).items.get(i);
			if (item1.differs(item2)) { return true; }
		}
		return false;
	}

	@Override public boolean shouldBeInitialized()
	{
		return itemCount != 0;
	}

	@Override public void prepareWrite(MocapRecordingData data)
	{
		if (itemCount > items.size()) { throw new RuntimeException(); }

		for (int i = 0; i < itemCount; i++)
		{
			items.get(i).prepareWrite(data);
		}
	}

	@Override public void write(Writer writer, MocapRecordingData data)
	{
		writer.addByte(itemCount > 0 ? (byte)(-itemCount) : Byte.MIN_VALUE);

		for (int i = 0; i < itemCount; i++)
		{
			items.get(i).write(writer);
		}
	}

	@Override public Result execute(MocapActionContext ctx)
	{
		LivingEntity livingEntity = ctx.getLivingEntityOrDummyPlayer();
		if (livingEntity == null) { return Result.IGNORED; }

		setEntityItems(livingEntity);
		return Result.OK;
	}

	private enum ItemDataType
	{
		NO_ITEM(0, false, false),
		ID_ONLY(1, true, false),
		ID_AND_NBT(2, true, true),
		ID_AND_COMPONENTS(3, true, true),
		WITH_COUNT(4, true, true); // read-only, replaced with ItemCounts

		private static final ItemDataType[] VALUES = values();
		public final byte id;
		public final boolean hasId;
		public final boolean hasData;

		ItemDataType(int id, boolean hasId, boolean hasData)
		{
			this.id = (byte)id;
			this.hasId = hasId;
			this.hasData = hasData;
		}

		public static ItemDataType get(byte id)
		{
			if (id < 0 || id >= VALUES.length) { return NO_ITEM; }

			ItemDataType type = VALUES[id];
			if (type.id != id) { throw new RuntimeException("ChangeItem.ItemDataType VALUES out of order!"); }
			return type;
		}
	}

	private static class ItemData
	{
		public static final ItemData EMPTY = new ItemData();
		public final ItemDataType type;
		public final Item item;
		public final String data;
		public final int count;
		private int idToWrite = -1;

		private ItemData()
		{
			type = ItemDataType.NO_ITEM;
			item = Items.AIR;
			data = "";
			count = 1;
		}

		//? if >=1.21.8 {
		private ItemData(ItemStack itemStack, DynamicOps<Tag> ops)
		//?} elif <1.20.6 {
		/*private ItemData(ItemStack itemStack)
		*///?} elif >=1.20.6 && <1.21.8 {
		/*private ItemData(ItemStack itemStack, RegistryAccess registryAccess)
		*///?}
		{
			item = itemStack.getItem();
			count = 1;
			//? if >=1.21.8 {
			Tag tag;
			try { tag = ItemStack.CODEC.encodeStart(ops, itemStack).getOrThrow(); }
			catch (Exception exception) { tag = null; }

			if (!(tag instanceof CompoundTag) || !((CompoundTag)tag).contains("components"))
			{
				type = ItemDataType.ID_ONLY;
				data = "";
				return;
			}

			Tag componentsTag = ((CompoundTag)tag).get("components");
			if (!(componentsTag instanceof CompoundTag))
			{
				type = ItemDataType.ID_ONLY;
				data = "";
				return;
			}

			type = ItemDataType.ID_AND_COMPONENTS;
			data = componentsTag.toString();
			//?} elif <1.20.6 {
			/*CompoundTag tag = itemStack.getTag();
			boolean hasTag = tag != null && !tag.isEmpty();
			type = hasTag ? ItemDataType.ID_AND_NBT : ItemDataType.ID_ONLY;
			data = hasTag ? tag.toString() : "";
			*///?} elif >=1.20.6 && <1.21.5 {
			/*Tag tag;
			try { tag = itemStack.save(registryAccess); }
			catch (Exception exception) { tag = null; }

			if (!(tag instanceof CompoundTag) || !((CompoundTag)tag).contains("components", Tag.TAG_COMPOUND))
			{
				type = ItemDataType.ID_ONLY;
				data = "";
				return;
			}

			Tag componentsTag = ((CompoundTag)tag).get("components");
			if (!(componentsTag instanceof CompoundTag))
			{
				type = ItemDataType.ID_ONLY;
				data = "";
				return;
			}

			type = ItemDataType.ID_AND_COMPONENTS;
			data = componentsTag.toString();
			*///?} elif =1.21.5 {
			/*Tag tag;
			try { tag = itemStack.save(registryAccess); }
			catch (Exception exception) { tag = null; }

			if (!(tag instanceof CompoundTag) || !((CompoundTag)tag).contains("components"))
			{
				type = ItemDataType.ID_ONLY;
				data = "";
				return;
			}

			Tag componentsTag = ((CompoundTag)tag).get("components");
			if (!(componentsTag instanceof CompoundTag))
			{
				type = ItemDataType.ID_ONLY;
				data = "";
				return;
			}

			type = ItemDataType.ID_AND_COMPONENTS;
			data = componentsTag.toString();
			*///?}
		}

		public ItemData(Reader reader, MocapRecordingData recordingData)
		{
			type = ItemDataType.get(reader.readByte());
			int itemId = type.hasId ? reader.readInt() : 0;
			data = type.hasData ? reader.readString() : "";
			count = type == ItemDataType.WITH_COUNT ? reader.readPackedInt() : 1;

			if (recordingData == null)
			{
				item = Items.AIR;
				return;
			}

			item = recordingData.itemFromId(itemId);
		}

		//? if >=1.21.8 {
		public static ItemData get(@Nullable ItemStack itemStack, DynamicOps<Tag> ops)
		//?} elif <1.20.6 {
		/*public static ItemData get(@Nullable ItemStack itemStack)
		*///?} elif >=1.20.6 && <1.21.8 {
		/*public static ItemData get(@Nullable ItemStack itemStack, RegistryAccess registryAccess)
		*///?}
		{
			//? if >=1.21.8 {
			return (itemStack == null || itemStack.isEmpty()) ? EMPTY : new ItemData(itemStack, ops);
			//?} elif <1.20.6 {
			/*return (itemStack == null || itemStack.isEmpty()) ? EMPTY : new ItemData(itemStack);
			*///?} elif >=1.20.6 && <1.21.8 {
			/*return (itemStack == null || itemStack.isEmpty()) ? EMPTY : new ItemData(itemStack, registryAccess);
			*///?}
		}

		public boolean differs(ItemData itemData)
		{
			return type != itemData.type || item != itemData.item || !data.equals(itemData.data);
		}

		public void prepareWrite(MocapRecordingData recordingData)
		{
			idToWrite = recordingData.provideItemId(item);
		}

		public void write(Writer writer)
		{
			if (idToWrite == -1) { throw new RuntimeException("ItemData write wasn't prepared!"); }

			ItemDataType writtenType = type != ItemDataType.WITH_COUNT ? type
					: (data.isEmpty() ? ItemDataType.ID_ONLY : ItemDataType.ID_AND_COMPONENTS);

			writer.addByte(writtenType.id);
			if (writtenType.hasId) { writer.addInt(idToWrite); }
			if (writtenType.hasData) { writer.addString(data); }
		}

		//? if >=1.21.8 {
		public ItemStack getItemStack(DynamicOps<Tag> ops)
		//?} elif <1.20.6 {
		/*public ItemStack getItemStack()
		*///?} elif >=1.20.6 && <1.21.8 {
		/*public ItemStack getItemStack(RegistryAccess registryAccess)
		*///?}
		{
			switch (type)
			{
				case NO_ITEM:
					return ItemStack.EMPTY;

				//? if <1.20.6 {
				/*case ID_AND_NBT:
					ItemStack itemStack = new ItemStack(item);
					try { itemStack.setTag(Utils.nbtFromString(data)); }
					catch (CommandSyntaxException ignored) {}
					return itemStack;

				*///?}
				case ID_ONLY:
				//? if >=1.20.6 {
				case ID_AND_NBT:
					return new ItemStack(item);

				//?} elif <1.20.6 {
				/*case ID_AND_COMPONENTS:
				*///?}
				case WITH_COUNT:
					//? if >=1.21.8 {
					if (data.isEmpty()) { return new ItemStack(item, count); }

				case ID_AND_COMPONENTS:
					CompoundTag tag = tagFromIdAndComponents();
					if (tag == null) { return ItemStack.EMPTY; }
					try { return ItemStack.CODEC.parse(ops, tag).getOrThrow(); }
					catch (Exception e) { return ItemStack.EMPTY; }
					//?} elif <1.20.6 {
					/*return new ItemStack(item, count);
					*///?} elif >=1.20.6 && <1.21.8 {
					/*if (data.isEmpty()) { return new ItemStack(item, count); }

				case ID_AND_COMPONENTS:
					CompoundTag tag = tagFromIdAndComponents();
					if (tag == null) { return ItemStack.EMPTY; }
					return ItemStack.parse(registryAccess, tag).orElse(ItemStack.EMPTY);
					*///?}
			}
			//? if >=1.20.6 {
			return null;
		}

		private @Nullable CompoundTag tagFromIdAndComponents()
		{
			CompoundTag tag = new CompoundTag();

			try { tag.put("components", Utils.nbtFromString(data)); }
			catch (CommandSyntaxException e) { return null; }

			tag.put("id", StringTag.valueOf(BuiltInRegistries.ITEM.getKey(item).toString()));
			tag.put("count", IntTag.valueOf(count));
			return tag;
			//?} elif <1.20.6 {
			/*return ItemStack.EMPTY;
			*///?}
		}
	}
}
