package net.mt1006.mocap.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
//? if >=26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?} elif <26.1 {
/*import net.minecraft.client.gui.GuiGraphics;
*///?}
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
//? if >=1.21.10 {
import net.minecraft.client.input.MouseButtonEvent;
//?}
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

/** Elements of a scene shown as bars on a common time axis. Dragging a bar changes the start delay of an element. */
class SceneTimeline extends AbstractWidget
{
	private static final int ROW_HEIGHT = 14, AXIS_HEIGHT = 11, PADDING = 3;
	private static final double SNAP = 0.1, MIN_LENGTH = 5.0;
	private static final int[] AXIS_STEPS = {1, 2, 5, 10, 15, 30, 60, 120, 300, 600, 1800, 3600};

	/** Times are in seconds, length is negative if it isn't known. */
	record Element(String id, String name, String details, double start, double length) {}

	private final Component emptyText;
	private final Consumer<@Nullable String> onSelect;
	private final MoveConsumer onMove;
	private List<Element> elements = List.of();
	private @Nullable String selectedId = null;
	private int scroll = 0;
	private boolean dragging = false;
	private double dragStartX, dragOffset, dragScale;

	SceneTimeline(int x, int y, int width, int height, Component emptyText, Consumer<@Nullable String> onSelect, MoveConsumer onMove)
	{
		super(x, y, width, height, Component.empty());
		this.emptyText = emptyText;
		this.onSelect = onSelect;
		this.onMove = onMove;
	}

	void setElements(List<Element> elements, @Nullable String selectedId)
	{
		this.elements = elements;
		this.selectedId = elements.stream().anyMatch((e) -> e.id.equals(selectedId)) ? selectedId : null;
		if (this.selectedId == null) { dragging = false; }
		setScroll(scroll);
	}

	@Nullable String getSelectedId()
	{
		return selectedId;
	}

	private void setScroll(int newScroll)
	{
		int visibleRows = (height - AXIS_HEIGHT) / ROW_HEIGHT;
		scroll = Math.max(Math.min(newScroll, elements.size() - visibleRows), 0);
	}

	private double getTotalTime()
	{
		double total = MIN_LENGTH;
		for (Element element : elements) { total = Math.max(total, element.start + Math.max(element.length, 1.0)); }
		return total * 1.1; // so there is always some space to move the last element
	}

	private double getScale()
	{
		// it can't change while dragging, otherwise bars would run away from the cursor
		return dragging ? dragScale : (width - 2 * PADDING) / getTotalTime();
	}

	private double getStart(Element element)
	{
		if (!dragging || !element.id.equals(selectedId)) { return element.start; }
		return Math.max(Math.round((element.start + dragOffset) / SNAP) * SNAP, 0.0);
	}

	private void beginDrag(double mouseX, double mouseY)
	{
		dragging = false;
		int index = (int)Math.floor((mouseY - getY() - AXIS_HEIGHT) / ROW_HEIGHT) + scroll;
		if (mouseY < getY() + AXIS_HEIGHT || index >= elements.size()) { return; }

		dragScale = getScale();
		dragStartX = mouseX;
		dragOffset = 0.0;
		selectedId = elements.get(index).id;
		onSelect.accept(selectedId);
		dragging = true;
	}

	private void drag(double mouseX)
	{
		if (dragging) { dragOffset = (mouseX - dragStartX) / dragScale; }
	}

	private void endDrag()
	{
		if (!dragging) { return; }
		for (Element element : elements)
		{
			double newStart = getStart(element);
			if (element.id.equals(selectedId) && Math.abs(newStart - element.start) >= SNAP / 2.0) { onMove.accept(element.id, newStart); }
		}
		dragging = false;
	}

	//? if >=1.21.10 {
	@Override public void onClick(MouseButtonEvent event, boolean doubleClick)
	//?} elif <1.21.10 {
	/*@Override public void onClick(double mouseX, double mouseY)
	*///?}
	{
		//? if >=1.21.10 {
		beginDrag(event.x(), event.y());
		//?} elif <1.21.10 {
		/*beginDrag(mouseX, mouseY);
		*///?}
	}

	//? if >=1.21.10 {
	@Override protected void onDrag(MouseButtonEvent event, double deltaX, double deltaY)
	//?} elif <1.21.10 {
	/*@Override protected void onDrag(double mouseX, double mouseY, double deltaX, double deltaY)
	*///?}
	{
		//? if >=1.21.10 {
		drag(event.x());
		//?} elif <1.21.10 {
		/*drag(mouseX);
		*///?}
	}

	//? if >=1.21.10 {
	@Override public void onRelease(MouseButtonEvent event)
	//?} elif <1.21.10 {
	/*@Override public void onRelease(double mouseX, double mouseY)
	*///?}
	{
		endDrag();
	}

	//? if >=1.20.2 {
	@Override public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY)
	//?} elif <1.20.2 {
	/*@Override public boolean mouseScrolled(double mouseX, double mouseY, double scrollY)
	*///?}
	{
		setScroll(scroll - (int)Math.signum(scrollY));
		return true;
	}

	//? if >=26.4 {
	@Override protected void extractWidgetRenderState(GuiGraphicsExtractor graphics)
	//?} elif <26.1 {
	/*@Override protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick)
	*///?} elif >=26.1 && <26.4 {
	/*@Override protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick)
	*///?}
	{
		Font font = Minecraft.getInstance().font;
		graphics.fill(getX(), getY(), getX() + width, getY() + height, 0x60000000);
		if (elements.isEmpty())
		{
			//? if >=26.1 {
			graphics.textWithWordWrap(font, emptyText, getX() + 8, getY() + 8, width - 16, 0xFFA0A0A0);
			//?} elif <26.1 {
			/*graphics.drawWordWrap(font, emptyText, getX() + 8, getY() + 8, width - 16, 0xFFA0A0A0);
			*///?}
			return;
		}

		double scale = getScale();
		int left = getX() + PADDING, right = getX() + width - PADDING;
		int step = AXIS_STEPS[AXIS_STEPS.length - 1];
		for (int i = AXIS_STEPS.length - 1; i >= 0 && AXIS_STEPS[i] * scale >= 30.0; i--) { step = AXIS_STEPS[i]; }
		for (int time = 0; left + time * scale < right - 12; time += step)
		{
			int x = left + (int)(time * scale);
			graphics.fill(x, getY() + AXIS_HEIGHT, x + 1, getY() + height, 0x30FFFFFF);
			//? if >=26.1 {
			graphics.text(font, time < 60 ? time + "s" : String.format(Locale.ROOT, "%d:%02d", time / 60, time % 60), x + 2, getY() + 2, 0xFF808080);
			//?} elif <26.1 {
			/*graphics.drawString(font, time < 60 ? time + "s" : String.format(Locale.ROOT, "%d:%02d", time / 60, time % 60), x + 2, getY() + 2, 0xFF808080);
			*///?}
		}

		graphics.enableScissor(getX(), getY() + AXIS_HEIGHT, getX() + width, getY() + height);
		for (int i = scroll; i < elements.size(); i++)
		{
			Element element = elements.get(i);
			int y = getY() + AXIS_HEIGHT + (i - scroll) * ROW_HEIGHT;
			if (y >= getY() + height) { break; }

			boolean isSelected = element.id.equals(selectedId);
			double start = getStart(element);
			int x1 = left + (int)(start * scale);
			int x2 = element.length >= 0.0 ? Math.max(x1 + 2, left + (int)((start + element.length) * scale)) : right;
			graphics.fill(x1, y + 1, x2, y + ROW_HEIGHT - 1, isSelected ? 0xFF4A7DB8 : 0xFF3A4A5C);

			String text = isSelected && dragging ? String.format(Locale.ROOT, "%.1fs", start) : (element.name + " " + element.details).trim();
			int textX = Math.max(Math.min(x1 + 3, right - font.width(text)), left);
			//? if >=26.1 {
			graphics.text(font, font.plainSubstrByWidth(text, right - textX), textX, y + 3, 0xFFFFFFFF);
			//?} elif <26.1 {
			/*graphics.drawString(font, font.plainSubstrByWidth(text, right - textX), textX, y + 3, 0xFFFFFFFF);
			*///?}
		}
		graphics.disableScissor();
	}

	@Override protected void updateWidgetNarration(NarrationElementOutput output)
	{
		if (selectedId != null) { output.add(NarratedElementType.TITLE, Component.literal(selectedId)); }
	}

	interface MoveConsumer
	{
		void accept(String id, double newStart);
	}
}
