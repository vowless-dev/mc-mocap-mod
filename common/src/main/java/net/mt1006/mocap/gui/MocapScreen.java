package net.mt1006.mocap.gui;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import org.jetbrains.annotations.Nullable;

import java.util.*;

/** Main GUI. It only displays data received from the server and executes "/mocap" commands. */
public class MocapScreen extends Screen
{
	public enum Tab { RECORD, RECORDINGS, SCENES, PLAYING, SETTINGS }

	private static final int MARGIN = 8, GAP = 4, BUTTON_HEIGHT = 20, ROW = BUTTON_HEIGHT + 2;
	private static final int CONTENT_TOP = 34;
	private static final int STATE_REFRESH_TICKS = 4, FILES_REFRESH_TICKS = 20, COMMAND_REFRESH_TICKS = 3, RESPONSE_TIMEOUT_TICKS = 60;
	private static final String[] QUICK_SETTINGS = {"start_instantly", "show_timer", "assign_profile", "chat_recording"};

	// it's static to remember the last tab and selected files after GUI is closed
	private static Tab tab = Tab.RECORD;
	private static @Nullable String selectedRecording = null, selectedScene = null, selectedElement = null, selectedPlayback = null;

	private final Map<String, String> fieldValues = new HashMap<>();
	private @Nullable SelectionList mainList = null;
	private @Nullable SceneTimeline elementList = null;
	private @Nullable SettingsList settingsList = null;
	private final List<Button> selectionButtons = new ArrayList<>(), elementButtons = new ArrayList<>();
	private @Nullable Button deleteButton = null;
	private boolean confirmDelete = false;
	private @Nullable Component message = null;
	private @Nullable Object builtFor = null;
	private int ticks = 0, refreshIn = 0, watchedActor = 0;

	public MocapScreen()
	{
		super(Component.translatable("mocap.gui.title"));
	}

	public MocapScreen(Tab openedTab)
	{
		this();
		tab = openedTab;
	}

	/** Displays command output, as chat isn't readable behind the GUI. */
	public void onMessage(Component component)
	{
		message = component;
	}

	@Override public boolean isPauseScreen()
	{
		return false;
	}

	@Override public void added()
	{
		super.added();
		GuiClientData.request(true);
	}

	@Override public void tick()
	{
		super.tick();
		ticks++;

		if (refreshIn > 0)
		{
			if (--refreshIn == 0) { GuiClientData.request(true); }
		}
		else if (ticks % FILES_REFRESH_TICKS == 0 && GuiClientData.recordings.stream().anyMatch((r) -> r.ticks() < 0))
		{
			GuiClientData.request(true); // lengths of recordings are loaded gradually
		}
		else if (ticks % STATE_REFRESH_TICKS == 0)
		{
			GuiClientData.request(false);
		}
	}

	void onDataReceived()
	{
		if (!Objects.equals(builtFor, getLayoutKey())) { rebuildWidgets(); }
		else { updateLists(); }
	}

	/** Widgets are only recreated when it changes, because it interrupts typing. */
	private Object getLayoutKey()
	{
		List<Object> key = new ArrayList<>(List.of(GuiClientData.received, GuiClientData.allowed, tab));
		if (tab == Tab.RECORD)
		{
			key.add(GuiClientData.recordingState);
			key.add(GuiClientData.settings);
		}
		else if (tab == Tab.SETTINGS) { key.add(GuiClientData.settings); }
		return key;
	}

	private void command(String format, Object... args)
	{
		if (minecraft.getConnection() == null) { return; }
		message = null;
		minecraft.getConnection().sendCommand("mocap " + String.format(Locale.ROOT, format, args));
		refreshIn = COMMAND_REFRESH_TICKS;
	}

	private static String quote(String str)
	{
		return StringArgumentType.escapeIfRequired(str);
	}

	@Override protected void init()
	{
		builtFor = getLayoutKey();
		mainList = null;
		elementList = null;
		settingsList = null;
		deleteButton = null;
		confirmDelete = false;
		selectionButtons.clear();
		elementButtons.clear();

		int tabWidth = (width - 2 * MARGIN - (Tab.values().length - 1) * 2) / Tab.values().length;
		int x = MARGIN;
		for (Tab t : Tab.values())
		{
			Button button = Button.builder(Component.translatable("mocap.gui.tab." + t.name().toLowerCase(Locale.ROOT)), (b) -> openTab(t))
					.bounds(x, 8, tabWidth, BUTTON_HEIGHT).build();
			button.active = (t != tab);
			addRenderableWidget(button);
			x += tabWidth + 2;
		}

		addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, (b) -> onClose())
				.bounds(width - MARGIN - 60, height - 24, 60, BUTTON_HEIGHT).build());

		if (!GuiClientData.allowed) { return; }
		switch (tab)
		{
			case RECORD -> initRecordTab();
			case RECORDINGS -> initRecordingsTab();
			case SCENES -> initScenesTab();
			case PLAYING -> initPlayingTab();
			case SETTINGS -> initSettingsTab();
		}
		updateLists();
	}

	private void openTab(Tab newTab)
	{
		tab = newTab;
		message = null;
		rebuildWidgets();
		GuiClientData.request(true);
	}

	// ---- tabs ----

	private void initRecordTab()
	{
		int panelWidth = Math.min(width - 2 * MARGIN, 300);
		int half = (panelWidth - GAP) / 2;
		int left = (width - panelWidth) / 2, right = left + half + GAP;
		int y = CONTENT_TOP + 30;

		switch (GuiClientData.recordingState)
		{
			case NONE -> addButton("record.start", left, y, panelWidth, () -> command("recording toggle"));
			case WAITING_FOR_ACTION ->
			{
				addButton("record.start_now", left, y, half, () -> command("recording start"));
				addButton("record.cancel", right, y, half, () -> command("recording stop"));
			}
			case RECORDING -> addButton("record.stop", left, y, panelWidth, () -> command("recording stop"));
			case WAITING_FOR_DECISION ->
			{
				EditBox nameBox = addField("record.name", left, y, half);
				addButton("record.save", right, y, (half - GAP) / 2, () -> saveRecording(nameBox.getValue()));
				addButton("record.discard", right + (half + GAP) / 2, y, (half - GAP) / 2, () -> command("recording discard"));
				setInitialFocus(nameBox);
			}
		}

		y += ROW + 18;
		for (int i = 0; i < QUICK_SETTINGS.length; i++)
		{
			GuiClientData.Setting setting = findSetting(QUICK_SETTINGS[i]);
			if (setting == null) { continue; }

			Component label = Component.translatable("mocap.gui.quick." + setting.name(), SettingsList.getValueName(setting.value()));
			Button button = SettingsList.createOptionButton(setting, half, this::changeSetting);
			button.setMessage(label);
			button.setTooltip(net.minecraft.client.gui.components.Tooltip.create(SettingsList.getDescription(setting.name())));
			button.setPosition(i % 2 == 0 ? left : right, y + (i / 2) * ROW);
			addRenderableWidget(button);
		}
	}

	private void saveRecording(String name)
	{
		if (name.isBlank()) { onMessage(Component.translatable("mocap.gui.enter_name")); }
		else
		{
			command("recording save %s", quote(name));
			selectedRecording = name;
		}
	}

	private void initRecordingsTab()
	{
		mainList = addList(CONTENT_TOP, contentBottom(), "recordings.empty", (id) ->
		{
			selectedRecording = id;
			onSelectionChange();
		}, () -> onSelected(selectedRecording, (name) -> command("playback start %s", name)));

		int x = rightColumn(), w = rightWidth(), half = (w - GAP) / 2, x2 = x + half + GAP, y = CONTENT_TOP;
		addPlayableButtons(x, x2, y, half, () -> selectedRecording);
		y += 2 * ROW + GAP;

		EditBox nameBox = addField("new_name", x, y, w);
		y += ROW;
		int third = (w - 2 * GAP) / 3;
		selectionButtons.add(addButton("rename", x, y, third, () -> withNewName(nameBox, selectedRecording, (name, newName) ->
		{
			command("recordings rename %s %s", name, quote(newName));
			selectedRecording = newName;
		})));
		selectionButtons.add(addButton("copy", x + third + GAP, y, third, () -> withNewName(nameBox, selectedRecording,
				(name, newName) -> command("recordings copy %s %s", name, quote(newName)))));
		addDeleteButton(x + 2 * (third + GAP), y, third, () -> onSelected(selectedRecording, (name) -> command("recordings remove %s", name)));
		y += ROW + GAP;

		EditBox startBox = addField("trim.start", x, y, third);
		EditBox endBox = addField("trim.end", x + third + GAP, y, third);
		selectionButtons.add(addButton("trim", x + 2 * (third + GAP), y, third, () -> trim(nameBox, startBox, endBox)));
		y += ROW + GAP;

		EditBox sceneBox = addField("scene_name", x, y, half);
		if (sceneBox.getValue().isEmpty() && selectedScene != null) { sceneBox.setValue(selectedScene.substring(1)); }
		selectionButtons.add(addButton("add_to_scene", x2, y, half, () -> addToScene(sceneBox.getValue(), selectedRecording)));
	}

	private void trim(EditBox nameBox, EditBox startBox, EditBox endBox)
	{
		String start = startBox.getValue().isBlank() ? "0" : startBox.getValue().trim();
		String end = endBox.getValue().isBlank() ? "end" : endBox.getValue().trim();
		if (selectedRecording == null) { return; }

		String newName = nameBox.getValue().isBlank() || nameBox.getValue().equals(selectedRecording)
				? selectedRecording + "_trimmed"
				: nameBox.getValue();
		command("recordings trim %s %s %s %s", quote(selectedRecording), start, end, quote(newName));
	}

	private void addToScene(String sceneName, @Nullable String toAdd)
	{
		if (toAdd == null) { return; }
		if (sceneName.isBlank())
		{
			onMessage(Component.translatable("mocap.gui.enter_scene_name"));
			return;
		}

		String fullName = "." + sceneName;
		if (GuiClientData.scenes.stream().noneMatch((s) -> s.name().equals(fullName))) { command("scenes add %s", quote(sceneName)); }
		command("scenes add_to %s %s", quote(sceneName), quote(toAdd));
		selectedScene = fullName;
	}

	private void initScenesTab()
	{
		int middle = CONTENT_TOP + (contentBottom() - CONTENT_TOP) / 2;
		mainList = addList(CONTENT_TOP, middle - 2, "scenes.empty", (id) ->
		{
			if (!Objects.equals(selectedScene, id)) { selectedElement = null; }
			selectedScene = id;
			onSelectionChange();
			updateLists();
		}, () -> onSelected(selectedScene, (name) -> command("playback start %s", name)));

		elementList = addRenderableWidget(new SceneTimeline(mainList.getX(), middle + 2, mainList.getWidth(), contentBottom() - middle - 2,
				Component.translatable("mocap.gui.scenes.no_elements"), (id) ->
		{
			selectedElement = id;
			onSelectionChange();
			loadElementFields();
		}, this::moveElement));

		int x = rightColumn(), w = rightWidth(), half = (w - GAP) / 2, x2 = x + half + GAP, y = CONTENT_TOP;
		addPlayableButtons(x, x2, y, half, () -> selectedScene);
		y += 2 * ROW + GAP;

		int third = (w - 2 * GAP) / 3;
		EditBox nameBox = addField("scene_name", x, y, w);
		y += ROW;
		addButton("scenes.new", x, y, third, () ->
		{
			if (nameBox.getValue().isBlank()) { onMessage(Component.translatable("mocap.gui.enter_scene_name")); }
			else
			{
				command("scenes add %s", quote(nameBox.getValue()));
				selectedScene = "." + nameBox.getValue();
			}
		});
		selectionButtons.add(addButton("rename", x + third + GAP, y, third, () -> withNewName(nameBox, selectedScene, (name, newName) ->
		{
			command("scenes rename %s %s", name, quote(newName));
			selectedScene = "." + newName;
		})));
		addDeleteButton(x + 2 * (third + GAP), y, third, () -> onSelected(selectedScene, (name) -> command("scenes remove %s", name)));
		y = Math.max(y + ROW + GAP, middle + 2);

		EditBox playerBox = addField("element.player", x, y, w);
		y += ROW;
		EditBox delayBox = addField("element.delay", x, y, half);
		EditBox speedBox = addField("element.speed", x2, y, half);
		y += ROW;
		elementButtons.add(addButton("element.apply", x, y, half, () -> applyToElement(playerBox, delayBox, speedBox)));
		elementButtons.add(addButton("element.remove", x2, y, half, () ->
		{
			if (selectedScene != null && selectedElement != null)
			{
				command("scenes remove_from %s %s", quote(selectedScene), quote(selectedElement));
				selectedElement = null;
			}
		}));
		loadElementFields();
	}

	private void moveElement(String id, double start)
	{
		String delay = String.format(Locale.ROOT, "%.2f", start);
		command("%s", "scenes modify " + quote(selectedScene) + " " + quote(id) + " time wait_on_start " + delay);
		if (fields.containsKey("element.delay")) { fields.get("element.delay").setValue(delay); }
	}

	private void applyToElement(EditBox playerBox, EditBox delayBox, EditBox speedBox)
	{
		GuiClientData.SceneElement element = findSelectedElement();
		if (element == null || selectedScene == null || selectedElement == null) { return; }

		String prefix = "scenes modify " + quote(selectedScene) + " " + quote(selectedElement) + " ";
		String player = playerBox.getValue().trim();
		Double delay = parseNumber(delayBox), speed = parseNumber(speedBox);
		if (delay == null || speed == null || delay < 0.0 || speed < 0.01 || speed > 20.0)
		{
			onMessage(Component.translatable("mocap.gui.wrong_number"));
			return;
		}

		if (!player.equals(element.player()))
		{
			command("%s", prefix + (player.isEmpty() ? "player_name inherited" : "player_name set " + quote(player)));
		}
		if (delay != element.delay()) { command("%s", prefix + "time wait_on_start " + delay); }
		if (speed != element.speed()) { command("%s", prefix + "time speed " + speed); }
	}

	private static @Nullable Double parseNumber(EditBox editBox)
	{
		try { return Double.valueOf(editBox.getValue().trim().replace(',', '.')); }
		catch (NumberFormatException e) { return null; }
	}

	private void initPlayingTab()
	{
		mainList = addList(CONTENT_TOP, contentBottom(), "playing.empty", (id) ->
		{
			if (!Objects.equals(selectedPlayback, id)) { watchedActor = 0; }
			selectedPlayback = id;
			onSelectionChange();
		}, () -> {});

		int x = rightColumn(), w = rightWidth(), half = (w - GAP) / 2, x2 = x + half + GAP, y = CONTENT_TOP;
		selectionButtons.add(addButton("playing.pause", x, y, half, () -> onSelected(selectedPlayback, (id) -> command("playback pause %s", id))));
		selectionButtons.add(addButton("playing.stop", x2, y, half, () -> onSelected(selectedPlayback, (id) -> command("playback stop %s", id))));
		y += ROW;
		addButton("playing.stop_all", x, y, w, () -> command("playback stop_all"));
		y += ROW + GAP;
		selectionButtons.add(addButton("playing.watch", x, y, half, this::watchNextActor));
		addButton("playing.stop_watching", x2, y, half, () -> command("playback pov stop"));
		y += ROW;
		selectionButtons.add(addButton("playing.teleport_to", x, y, w, () -> onSelected(selectedPlayback, (id) -> command("playback teleport_to %s", id))));
	}

	private void watchNextActor()
	{
		for (GuiClientData.Playback playback : GuiClientData.playbacks)
		{
			if (!playback.id().equals(selectedPlayback) || playback.actors() == 0) { continue; }
			watchedActor = watchedActor % playback.actors() + 1;
			command("playback pov start %s %d", playback.id(), watchedActor);
		}
	}

	private void initSettingsTab()
	{
		settingsList = addRenderableWidget(new SettingsList(minecraft, MARGIN, CONTENT_TOP, width - 2 * MARGIN,
				contentBottom() - CONTENT_TOP, this::changeSetting));
		settingsList.setSettings(GuiClientData.settings);
	}

	private void changeSetting(GuiClientData.Setting setting, String value)
	{
		String argument = setting.quoted() ? quote(value) : value;
		command("%s", "settings " + setting.group() + " " + setting.name() + " " + argument);
	}

	// ---- helpers ----

	private int contentBottom() { return height - 30; }
	private int listWidth() { return (width - 2 * MARGIN) / 2 - GAP; }
	private int rightColumn() { return MARGIN + listWidth() + 2 * GAP; }
	private int rightWidth() { return width - MARGIN - rightColumn(); }

	private interface NameSupplier { @Nullable String get(); }
	private interface NameConsumer { void accept(String quotedName); }
	private interface RenameConsumer { void accept(String quotedName, String newName); }

	private void onSelected(@Nullable String name, NameConsumer consumer)
	{
		if (name != null) { consumer.accept(quote(name)); }
	}

	private void withNewName(EditBox nameBox, @Nullable String selected, RenameConsumer consumer)
	{
		if (selected == null) { return; }
		if (nameBox.getValue().isBlank()) { onMessage(Component.translatable("mocap.gui.enter_name")); }
		else { consumer.accept(quote(selected), nameBox.getValue()); }
	}

	private void addPlayableButtons(int x1, int x2, int y, int w, NameSupplier selected)
	{
		selectionButtons.add(addButton("play", x1, y, w, () -> onSelected(selected.get(), (name) -> command("playback start %s", name))));
		selectionButtons.add(addButton("play_here", x2, y, w, () -> onSelected(selected.get(), (name) -> command("playback start_at %s ~ ~ ~", name))));
		selectionButtons.add(addButton("preview", x1, y + ROW, w, () -> onSelected(selected.get(), (name) -> command("playback preview %s", name))));
		selectionButtons.add(addButton("record_with", x2, y + ROW, w, () -> onSelected(selected.get(), (name) ->
		{
			command("recording start_with %s", name);
			onClose();
		})));
	}

	private Button addButton(String key, int x, int y, int width, Runnable action)
	{
		Button.Builder builder = Button.builder(Component.translatable("mocap.gui." + key), (b) -> action.run()).bounds(x, y, width, BUTTON_HEIGHT);
		String tooltipKey = "mocap.gui." + key + ".tooltip";
		if (net.minecraft.locale.Language.getInstance().has(tooltipKey)) { builder.tooltip(net.minecraft.client.gui.components.Tooltip.create(Component.translatable(tooltipKey))); }
		return addRenderableWidget(builder.build());
	}

	private void addDeleteButton(int x, int y, int width, Runnable action)
	{
		deleteButton = addButton("delete", x, y, width, () ->
		{
			if (!confirmDelete)
			{
				confirmDelete = true;
				deleteButton.setMessage(Component.translatable("mocap.gui.delete.confirm"));
				return;
			}
			action.run();
			resetDeleteButton();
		});
		selectionButtons.add(deleteButton);
	}

	private void resetDeleteButton()
	{
		confirmDelete = false;
		if (deleteButton != null) { deleteButton.setMessage(Component.translatable("mocap.gui.delete")); }
	}

	private EditBox addField(String key, int x, int y, int width)
	{
		Component name = Component.translatable("mocap.gui.field." + key);
		EditBox editBox = new EditBox(font, x + 1, y + 1, width - 2, BUTTON_HEIGHT - 2, name);
		editBox.setMaxLength(128);
		editBox.setHint(name);
		editBox.setTooltip(net.minecraft.client.gui.components.Tooltip.create(name));
		editBox.setValue(fieldValues.getOrDefault(key, ""));
		editBox.setResponder((value) -> fieldValues.put(key, value));
		fields.put(key, editBox);
		return addRenderableWidget(editBox);
	}

	private final Map<String, EditBox> fields = new HashMap<>();

	private SelectionList addList(int top, int bottom, String emptyKey, java.util.function.Consumer<@Nullable String> onSelect, Runnable onDoubleClick)
	{
		return addRenderableWidget(new SelectionList(minecraft, MARGIN, top, listWidth(), bottom - top,
				Component.translatable("mocap.gui." + emptyKey), onSelect, onDoubleClick));
	}

	private static @Nullable GuiClientData.Setting findSetting(String name)
	{
		return GuiClientData.settings.stream().filter((s) -> s.name().equals(name)).findFirst().orElse(null);
	}

	private static List<GuiClientData.SceneElement> getSelectedSceneElements()
	{
		return GuiClientData.scenes.stream().filter((s) -> s.name().equals(selectedScene)).findFirst()
				.map(GuiClientData.Scene::elements).orElse(List.of());
	}

	private static String getElementId(int pos, GuiClientData.SceneElement element)
	{
		return String.format(Locale.ROOT, "%03d-%s", pos + 1, element.name());
	}

	private static @Nullable GuiClientData.SceneElement findSelectedElement()
	{
		List<GuiClientData.SceneElement> elements = getSelectedSceneElements();
		for (int i = 0; i < elements.size(); i++)
		{
			if (getElementId(i, elements.get(i)).equals(selectedElement)) { return elements.get(i); }
		}
		return null;
	}

	private void loadElementFields()
	{
		GuiClientData.SceneElement element = findSelectedElement();
		if (tab != Tab.SCENES || !fields.containsKey("element.player")) { return; }
		fields.get("element.player").setValue(element != null ? element.player() : "");
		fields.get("element.delay").setValue(element != null ? String.valueOf(element.delay()) : "");
		fields.get("element.speed").setValue(element != null ? String.valueOf(element.speed()) : "");
	}

	private static String formatTime(long ticks)
	{
		return String.format(Locale.ROOT, "%d:%05.2f", ticks / 1200, (ticks % 1200) / 20.0);
	}

	private void onSelectionChange()
	{
		resetDeleteButton();
		updateButtons();
	}

	private void updateButtons()
	{
		boolean hasSelection = mainList != null && mainList.getSelected() != null;
		boolean hasElement = elementList != null && elementList.getSelectedId() != null;
		selectionButtons.forEach((b) -> b.active = hasSelection);
		elementButtons.forEach((b) -> b.active = hasElement);
	}

	private void updateLists()
	{
		if (mainList == null) { return; }
		List<SelectionList.RowData> rows = new ArrayList<>();
		String selected = null;

		switch (tab)
		{
			case RECORDINGS ->
			{
				selected = selectedRecording;
				GuiClientData.recordings.forEach((r) -> rows.add(new SelectionList.RowData(r.name(), r.name(), r.ticks() >= 0 ? formatTime(r.ticks()) : "...")));
			}
			case SCENES ->
			{
				selected = selectedScene;
				GuiClientData.scenes.forEach((s) -> rows.add(new SelectionList.RowData(s.name(), s.name().substring(1), String.valueOf(s.elements().size()))));
			}
			case PLAYING ->
			{
				if (GuiClientData.playbacks.stream().noneMatch((p) -> p.id().equals(selectedPlayback)))
				{
					selectedPlayback = GuiClientData.playbacks.isEmpty() ? null : GuiClientData.playbacks.get(0).id();
					watchedActor = 0;
				}
				selected = selectedPlayback;
				GuiClientData.playbacks.forEach((p) -> rows.add(new SelectionList.RowData(p.id(), p.name(),
						(p.paused() ? "⏸ " : "") + formatTime(p.tick()))));
			}
		}
		mainList.setRows(rows, selected);

		if (elementList != null)
		{
			List<SceneTimeline.Element> timeline = new ArrayList<>();
			List<GuiClientData.SceneElement> elements = getSelectedSceneElements();
			for (int i = 0; i < elements.size(); i++)
			{
				GuiClientData.SceneElement element = elements.get(i);
				String details = element.player() + (element.speed() != 1.0 ? " x" + element.speed() : "");
				double length = GuiClientData.getLength(element.name(), 0);
				timeline.add(new SceneTimeline.Element(getElementId(i, element), (i + 1) + ". " + element.name(), details.trim(),
						element.delay(), length >= 0.0 ? length / element.speed() : -1.0));
			}
			elementList.setElements(timeline, selectedElement);
		}
		updateButtons();
	}

	@Override public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick)
	{
		super.extractRenderState(graphics, mouseX, mouseY, partialTick);

		if (!GuiClientData.received || !GuiClientData.allowed)
		{
			String key = GuiClientData.received ? "no_permission" : (ticks > RESPONSE_TIMEOUT_TICKS ? "no_response" : "loading");
			graphics.textWithWordWrap(font, Component.translatable("mocap.gui." + key), MARGIN + 10, CONTENT_TOP + 20, width - 2 * MARGIN - 20, 0xFFFFFFFF);
			return;
		}

		if (tab == Tab.RECORD)
		{
			boolean recording = GuiClientData.recordingState == GuiClientData.RecordingState.RECORDING;
			Component state = Component.translatable("mocap.gui.state." + GuiClientData.recordingState.name().toLowerCase(Locale.ROOT),
					formatTime(GuiClientData.recordingTicks), GuiClientData.recordingTicks);
			graphics.centeredText(font, state, width / 2, CONTENT_TOP + 10, recording ? 0xFFFF5555 : 0xFFFFFFFF);
		}

		if (message != null)
		{
			List<FormattedCharSequence> lines = font.split(message, width - 2 * MARGIN - 68);
			int y = height - (lines.size() > 1 ? 24 : 18);
			for (FormattedCharSequence line : lines.subList(0, Math.min(lines.size(), 2)))
			{
				graphics.text(font, line, MARGIN, y, 0xFFE0E0E0);
				y += 10;
			}
		}
	}
}
