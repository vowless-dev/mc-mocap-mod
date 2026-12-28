package net.mt1006.mocap.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
//? if >=26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?} elif <26.1 {
/*import net.minecraft.client.gui.GuiGraphics;
*///?}
import net.minecraft.client.gui.components.ObjectSelectionList;
//? if >=1.21.10 {
import net.minecraft.client.input.MouseButtonEvent;
//?} elif <1.21.10 {
/*import net.minecraft.Util;
*///?}
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** List of named rows with optional details aligned to the right. */
class SelectionList extends ObjectSelectionList<SelectionList.Row>
{
	//? if <1.21.10 {
	/*private static final long DOUBLE_CLICK_MS = 250;
	*///?}
	private static final int ROW_HEIGHT = 14;
	private static final int DETAILS_COLOR = 0xFFA0A0A0;

	private final Consumer<@Nullable String> onSelect;
	private final Runnable onDoubleClick;
	private final Component emptyText;
	private boolean updating = false;

	SelectionList(Minecraft minecraft, int x, int y, int width, int height, Component emptyText,
				  Consumer<@Nullable String> onSelect, Runnable onDoubleClick)
	{
		//? if >=1.20.4 {
		super(minecraft, width, height, y, ROW_HEIGHT);
		setX(x);
		//?} elif <1.20.4 {
		/*super(minecraft, width, height, y, y + height, ROW_HEIGHT);
		setLeftPos(x);
		*///?}
		this.emptyText = emptyText;
		this.onSelect = onSelect;
		this.onDoubleClick = onDoubleClick;
		this.centerListVertically = false;
	}
//? if <1.20.4 {
/*
	public int getX() { return x0; }
	public int getY() { return y0; }
	public int getWidth() { return width; }
*///?}

	record RowData(String id, String name, String details) {}

	/** Updates rows without losing selection and scroll position. */
	void setRows(List<RowData> rows, @Nullable String selectedId)
	{
		updating = true;
		//? if >=1.21.4 {
		double scroll = scrollAmount();
		//?} elif <1.21.4 {
		/*double scroll = getScrollAmount();
		*///?}

		List<Row> newRows = new ArrayList<>(rows.size());
		Row newSelected = null;
		for (RowData data : rows)
		{
			Row row = new Row(data);
			newRows.add(row);
			if (data.id.equals(selectedId)) { newSelected = row; }
		}

		replaceEntries(newRows);
		setSelected(newSelected);
		setScrollAmount(scroll);
		updating = false;
	}

	@Override public void setSelected(@Nullable Row row)
	{
		super.setSelected(row);
		if (!updating) { onSelect.accept(row != null ? row.data.id : null); }
	}

	@Override public int getRowWidth()
	{
		return width - 14;
	}

	//? if >=1.21.4 {
	@Override protected int scrollBarX()
	//?} elif <1.21.4 {
	/*@Override protected int getScrollbarPosition()
	*///?}
	{
		return getX() + width - 6;
	}

	//? if >=26.4 {
	@Override public void extractWidgetRenderState(GuiGraphicsExtractor graphics)
	//?} elif <1.20.4 {
	/*@Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick)
	*///?} elif >=1.20.4 && <26.1 {
	/*@Override public void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick)
	*///?} elif >=26.1 && <26.4 {
	/*@Override public void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick)
	*///?}
	{
		//? if >=26.4 {
		super.extractWidgetRenderState(graphics);
		//?} elif <1.20.4 {
		/*super.render(graphics, mouseX, mouseY, partialTick);
		*///?} elif >=1.20.4 && <26.1 {
		/*super.renderWidget(graphics, mouseX, mouseY, partialTick);
		*///?} elif >=26.1 && <26.4 {
		/*super.extractWidgetRenderState(graphics, mouseX, mouseY, partialTick);
		*///?}
		if (getItemCount() == 0)
		{
			//? if >=26.1 {
			graphics.textWithWordWrap(Minecraft.getInstance().font, emptyText, getX() + 8, getY() + 8, width - 16, DETAILS_COLOR);
			//?} elif <26.1 {
			/*graphics.drawWordWrap(Minecraft.getInstance().font, emptyText, getX() + 8, getY() + 8, width - 16, DETAILS_COLOR);
			*///?}
		}
	}

	class Row extends ObjectSelectionList.Entry<Row>
	{
		private final RowData data;
		//? if <1.21.10 {
		/*private long lastClickTime = 0;
		private int contentX, contentY, contentWidth;

		private int getContentX() { return contentX; }
		private int getContentY() { return contentY; }
		private int getContentWidth() { return contentWidth; }
		private int getContentRight() { return contentX + contentWidth; }

		@Override public void render(GuiGraphics graphics, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean hovered, float partialTick)
		{
			contentX = left;
			contentY = top;
			contentWidth = width;
			renderContent(graphics, mouseX, mouseY, hovered, partialTick);
		}
		*///?}

		Row(RowData data)
		{
			this.data = data;
		}

		String getId()
		{
			return data.id;
		}

		@Override public Component getNarration()
		{
			return Component.literal(data.name + " " + data.details);
		}

		//? if >=26.4 {
		@Override public void extractContent(GuiGraphicsExtractor graphics, boolean hovered)
		//?} elif <1.21.10 {
		/*private void renderContent(GuiGraphics graphics, int mouseX, int mouseY, boolean hovered, float partialTick)
		*///?} elif >=1.21.10 && <26.1 {
		/*@Override public void renderContent(GuiGraphics graphics, int mouseX, int mouseY, boolean hovered, float partialTick)
		*///?} elif >=26.1 && <26.4 {
		/*@Override public void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float partialTick)
		*///?}
		{
			Font font = Minecraft.getInstance().font;
			int detailsWidth = font.width(data.details);
			String name = font.plainSubstrByWidth(data.name, getContentWidth() - detailsWidth - 6);

			//? if >=26.1 {
			graphics.text(font, name, getContentX() + 1, getContentY() + 1, 0xFFFFFFFF);
			graphics.text(font, data.details, getContentRight() - detailsWidth - 1, getContentY() + 1, DETAILS_COLOR);
			//?} elif <26.1 {
			/*graphics.drawString(font, name, getContentX() + 1, getContentY() + 1, 0xFFFFFFFF);
			graphics.drawString(font, data.details, getContentRight() - detailsWidth - 1, getContentY() + 1, DETAILS_COLOR);
			*///?}
		}

		//? if >=1.21.10 {
		@Override public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick)
		//?} elif <1.21.10 {
		/*@Override public boolean mouseClicked(double mouseX, double mouseY, int button)
		*///?}
		{
			//? if >=1.21.10 {
			if (!super.mouseClicked(event, doubleClick)) { return false; }
			//?} elif <1.20.6 {
			/*if (button != 0) { return false; }

			long time = Util.getMillis();
			boolean doubleClick = (time - lastClickTime < DOUBLE_CLICK_MS);
			lastClickTime = time;
			*///?} elif >=1.20.6 && <1.21.10 {
			/*if (!super.mouseClicked(mouseX, mouseY, button)) { return false; }

			long time = Util.getMillis();
			boolean doubleClick = (time - lastClickTime < DOUBLE_CLICK_MS);
			lastClickTime = time;
			*///?}

			SelectionList.this.setSelected(this);
			if (doubleClick) { onDoubleClick.run(); }
			return true;
		}
	}
}
