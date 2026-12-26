package net.mt1006.mocap.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

/** All settings with widgets for changing them, divided into groups. */
class SettingsList extends ContainerObjectSelectionList<SettingsList.Row>
{
	private static final int ROW_HEIGHT = 24;
	private static final int WIDGET_WIDTH = 130;
	private final BiConsumer<GuiClientData.Setting, String> onChange;

	SettingsList(Minecraft minecraft, int x, int y, int width, int height, BiConsumer<GuiClientData.Setting, String> onChange)
	{
		super(minecraft, width, height, y, y + height, ROW_HEIGHT);
		setLeftPos(x);
		this.onChange = onChange;
	}

	void setSettings(List<GuiClientData.Setting> settings)
	{
		double scroll = getScrollAmount();
		List<Row> rows = new ArrayList<>();

		String group = "";
		for (GuiClientData.Setting setting : settings)
		{
			if (!setting.group().equals(group))
			{
				group = setting.group();
				rows.add(new GroupRow(setting.addon() != null
						? Component.translatable("mocap.gui.settings.group.addons", setting.addon())
						: Component.translatable("mocap.gui.settings.group." + group)));
			}
			rows.add(new SettingRow(setting));
		}

		replaceEntries(rows);
		setScrollAmount(scroll);
	}

	@Override public int getRowWidth()
	{
		return width - 14;
	}

	@Override protected int getScrollbarPosition()
	{
		return x0 + width - 6;
	}

	/** Clicks the button of the setting, for text fields the value is entered at first. */
	void useRowForTest(String name, String value)
	{
		for (Row row : children())
		{
			if (!(row instanceof SettingRow settingRow) || !settingRow.setting.name().equals(name)) { continue; }
			if (settingRow.widgets.get(0) instanceof EditBox editBox) { editBox.setValue(value); }
			String newValue = value;
			if (settingRow.setting.options() != null)
			{
				List<String> options = settingRow.setting.options();
				newValue = options.get((options.indexOf(settingRow.setting.value()) + 1) % options.size());
			}
			onChange.accept(settingRow.setting, newValue);
			return;
		}
		throw new IllegalArgumentException("No row " + name);
	}

	static Component getDescription(GuiClientData.Setting setting)
	{
		return setting.description() != null
				? Component.literal(setting.description()) // sent by the server, addons don't have to be installed on the client
				: Component.translatable("mocap.settings.info.about." + setting.name());
	}

	abstract static class Row extends ContainerObjectSelectionList.Entry<Row>
	{
		protected final List<AbstractWidget> widgets = new ArrayList<>();
		private int contentX, contentY, contentWidth, contentHeight;

		protected int getContentX() { return contentX; }
		protected int getContentY() { return contentY; }
		protected int getContentWidth() { return contentWidth; }
		protected int getContentRight() { return contentX + contentWidth; }
		protected int getContentXMiddle() { return contentX + contentWidth / 2; }
		protected int getContentYMiddle() { return contentY + contentHeight / 2; }

		@Override public void render(GuiGraphics graphics, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean hovered, float partialTick)
		{
			contentX = left;
			contentY = top;
			contentWidth = width;
			contentHeight = height;
			renderContent(graphics, mouseX, mouseY, hovered, partialTick);
		}

		protected abstract void renderContent(GuiGraphics graphics, int mouseX, int mouseY, boolean hovered, float partialTick);

		@Override public List<? extends GuiEventListener> children()
		{
			return widgets;
		}

		@Override public List<? extends NarratableEntry> narratables()
		{
			return widgets;
		}
	}

	private static class GroupRow extends Row
	{
		private final Component name;

		private GroupRow(Component name)
		{
			this.name = name;
		}

		@Override protected void renderContent(GuiGraphics graphics, int mouseX, int mouseY, boolean hovered, float partialTick)
		{
			graphics.drawCenteredString(Minecraft.getInstance().font, name, getContentXMiddle(), getContentYMiddle() - 4, 0xFFFFD75E);
		}
	}

	private class SettingRow extends Row
	{
		private final GuiClientData.Setting setting;

		private SettingRow(GuiClientData.Setting setting)
		{
			this.setting = setting;

			if (setting.options() != null)
			{
				widgets.add(createOptionButton(setting, WIDGET_WIDTH, onChange));
			}
			else
			{
				EditBox editBox = new EditBox(Minecraft.getInstance().font, 0, 0, WIDGET_WIDTH - 42, 20, Component.literal(setting.name()));
				editBox.setMaxLength(1024);
				editBox.setValue(setting.value());
				editBox.moveCursorToStart(false);

				Button setButton = Button.builder(Component.translatable("mocap.gui.set"), (b) -> onChange.accept(setting, editBox.getValue()))
						.bounds(0, 0, 40, 20).build();
				widgets.add(editBox);
				widgets.add(setButton);
			}
		}

		@Override protected void renderContent(GuiGraphics graphics, int mouseX, int mouseY, boolean hovered, float partialTick)
		{
			int color = setting.isDefault() ? 0xFFFFFFFF : 0xFF8CE99A;
			graphics.drawString(Minecraft.getInstance().font, setting.name(), getContentX() + 2, getContentYMiddle() - 4, color);

			int x = getContentRight() - WIDGET_WIDTH;
			for (AbstractWidget widget : widgets)
			{
				widget.setPosition(x, getContentY());
				widget.render(graphics, mouseX, mouseY, partialTick);
				x += widget.getWidth() + 2;
			}

			if (hovered && mouseX < getContentRight() - WIDGET_WIDTH)
			{
				Minecraft minecraft = Minecraft.getInstance();
				if (minecraft.screen != null) { minecraft.screen.setTooltipForNextRenderPass(minecraft.font.split(getDescription(setting), 220)); }
			}
		}
	}

	/** Every click switches to the next allowed value. */
	static Button createOptionButton(GuiClientData.Setting setting, int width, BiConsumer<GuiClientData.Setting, String> onChange)
	{
		List<String> options = setting.options() != null ? setting.options() : List.of(setting.value());
		String nextValue = options.get((options.indexOf(setting.value()) + 1) % options.size());
		return Button.builder(getValueName(setting.value()), (b) -> onChange.accept(setting, nextValue)).bounds(0, 0, width, 20).build();
	}

	static Component getValueName(String value)
	{
		return switch (value)
		{
			case "true" -> Component.translatable("options.on");
			case "false" -> Component.translatable("options.off");
			default -> Component.literal(value.replace('_', ' '));
		};
	}
}
