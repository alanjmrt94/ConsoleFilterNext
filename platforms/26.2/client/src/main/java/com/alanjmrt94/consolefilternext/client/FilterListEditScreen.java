package com.alanjmrt94.consolefilternext.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import com.alanjmrt94.consolefilternext.RegexValidator;
import com.alanjmrt94.consolefilternext.client.config.ConfigEditorModel;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class FilterListEditScreen extends Screen {

	private static final int ENTRIES_PER_PAGE = 8;
	private static final int ROW_HEIGHT = 24;

	private final Screen parent;
	private final ConfigEditorModel model;
	private final String listKey;
	private final List<String> entries = new ArrayList<>();
	private final List<EditBox> entryBoxes = new ArrayList<>();
	private final List<Integer> visibleIndices = new ArrayList<>();

	private EditBox addBox;
	private EditBox searchBox;
	private String searchQuery = "";
	private int pageIndex;
	private int contentTop = 68;
	private String validationMessage = "";

	public FilterListEditScreen(Screen parent, ConfigEditorModel model, String listKey) {
		super(Component.literal(ConfigEditorModel.displayNameForList(listKey)));
		this.parent = parent;
		this.model = model;
		this.listKey = listKey;
		this.entries.addAll(model.getFilterList(listKey));
	}

	@Override
	protected void init() {
		entryBoxes.clear();
		visibleIndices.clear();
		clearWidgets();
		validationMessage = "";

		int rowWidth = width - 80;
		searchBox = new EditBox(font, 40, 44, rowWidth, 20, Component.literal("Search"));
		searchBox.setMaxLength(512);
		searchBox.setValue(searchQuery);
		searchBox.setResponder(text -> {
			if (text.equals(searchQuery)) {
				return;
			}
			rebuildEntriesFromBoxes();
			searchQuery = text;
			pageIndex = 0;
			init();
		});
		addRenderableWidget(searchBox);
		setInitialFocus(searchBox);

		visibleIndices.addAll(matchingIndices());
		int maxPage = Math.max(0, (visibleIndices.size() - 1) / ENTRIES_PER_PAGE);
		pageIndex = Math.min(pageIndex, maxPage);

		int start = pageIndex * ENTRIES_PER_PAGE;
		int end = Math.min(start + ENTRIES_PER_PAGE, visibleIndices.size());
		int y = contentTop;

		for (int i = start; i < end; i++) {
			final int entryIndex = visibleIndices.get(i);
			EditBox box = new EditBox(font, 40, y, rowWidth - 70, 20, Component.empty());
			box.setValue(entries.get(entryIndex));
			box.setMaxLength(512);
			entryBoxes.add(box);
			addRenderableWidget(box);
			addRenderableWidget(Button.builder(Component.literal("X"), button -> removeEntry(entryIndex))
				.bounds(40 + rowWidth - 60, y, 20, 20)
				.build());
			y += ROW_HEIGHT;
		}

		if (visibleIndices.size() > ENTRIES_PER_PAGE) {
			addRenderableWidget(Button.builder(Component.literal("<"), button -> changePage(-1))
				.bounds(40, height - 108, 20, 20)
				.build());
			addRenderableWidget(Button.builder(Component.literal(">"), button -> changePage(1))
				.bounds(66, height - 108, 20, 20)
				.build());
		}

		addBox = new EditBox(font, 40, height - 84, rowWidth - 110, 20, Component.literal("New entry"));
		addBox.setMaxLength(512);
		addRenderableWidget(addBox);

		addRenderableWidget(Button.builder(Component.literal("Add"), button -> addEntry())
			.bounds(40 + rowWidth - 100, height - 84, 60, 20)
			.build());
		addRenderableWidget(Button.builder(Component.literal("Apply"), button -> applyAndClose())
			.bounds(width / 2 - 110, height - 28, 100, 20)
			.build());
		addRenderableWidget(Button.builder(Component.literal("Back"), button -> onClose())
			.bounds(width / 2 + 10, height - 28, 100, 20)
			.build());
	}

	private List<Integer> matchingIndices() {
		List<Integer> matches = new ArrayList<>();
		String needle = searchQuery.trim().toLowerCase(Locale.ROOT);
		for (int i = 0; i < entries.size(); i++) {
			String value = entries.get(i);
			if (needle.isEmpty() || value.toLowerCase(Locale.ROOT).contains(needle)) {
				matches.add(i);
			}
		}
		return matches;
	}

	private void changePage(int delta) {
		rebuildEntriesFromBoxes();
		int maxPage = Math.max(0, (visibleIndices.size() - 1) / ENTRIES_PER_PAGE);
		pageIndex = Math.max(0, Math.min(pageIndex + delta, maxPage));
		init();
	}

	private void addEntry() {
		String value = addBox.getValue().trim();
		if (!value.isEmpty()) {
			if (ConfigEditorModel.isRegexList(listKey)) {
				Optional<String> error = RegexValidator.validate(value, model.isIgnoreCase());
				if (error.isPresent()) {
					validationMessage = error.orElseThrow();
					return;
				}
			}
			rebuildEntriesFromBoxes();
			entries.add(value);
			addBox.setValue("");
			validationMessage = "";
			visibleIndices.clear();
			visibleIndices.addAll(matchingIndices());
			pageIndex = Math.max(0, (visibleIndices.size() - 1) / ENTRIES_PER_PAGE);
			init();
		}
	}

	private void removeEntry(int index) {
		rebuildEntriesFromBoxes();
		if (index >= 0 && index < entries.size()) {
			entries.remove(index);
			visibleIndices.clear();
			visibleIndices.addAll(matchingIndices());
			int maxPage = Math.max(0, (visibleIndices.size() - 1) / ENTRIES_PER_PAGE);
			pageIndex = Math.min(pageIndex, maxPage);
			init();
		}
	}

	private void rebuildEntriesFromBoxes() {
		int start = pageIndex * ENTRIES_PER_PAGE;
		for (int i = 0; i < entryBoxes.size(); i++) {
			int visibleIndex = start + i;
			if (visibleIndex < visibleIndices.size()) {
				int entryIndex = visibleIndices.get(visibleIndex);
				if (entryIndex < entries.size()) {
					entries.set(entryIndex, entryBoxes.get(i).getValue().trim());
				}
			}
		}
	}

	private void applyAndClose() {
		rebuildEntriesFromBoxes();
		if (ConfigEditorModel.isRegexList(listKey)) {
			for (String entry : entries) {
				if (entry.isBlank()) {
					continue;
				}
				Optional<String> error = RegexValidator.validate(entry, model.isIgnoreCase());
				if (error.isPresent()) {
					validationMessage = "Invalid regex: " + error.orElseThrow();
					return;
				}
			}
		}

		List<String> cleaned = entries.stream().map(String::trim).filter(s -> !s.isEmpty()).toList();
		model.setFilterList(listKey, cleaned);
		onClose();
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		extractBackground(graphics, mouseX, mouseY, partialTick);
		graphics.centeredText(font, title, width / 2, 16, 0xFFFFFF);
		graphics.centeredText(
			font,
			"Profile: " + model.getEditingProfile(),
			width / 2,
			30,
			0xAAAAAA
		);

		if (visibleIndices.size() > ENTRIES_PER_PAGE) {
			int maxPage = Math.max(0, (visibleIndices.size() - 1) / ENTRIES_PER_PAGE);
			graphics.text(
				font,
				"Page " + (pageIndex + 1) + "/" + (maxPage + 1) + " (" + visibleIndices.size() + "/" + entries.size() + " entries)",
				92,
				height - 102,
				0xAAAAAA
			);
		}

		if (ConfigEditorModel.isRegexList(listKey)) {
			int start = pageIndex * ENTRIES_PER_PAGE;
			for (int i = 0; i < entryBoxes.size(); i++) {
				String value = entryBoxes.get(i).getValue();
				if (!value.isBlank()) {
					Optional<String> error = RegexValidator.validate(value, model.isIgnoreCase());
					int color = error.isPresent() ? 0xFF5555 : 0x55FF55;
					graphics.text(font, error.isPresent() ? "!" : "OK", 24, contentTop + i * ROW_HEIGHT + 6, color);
				}
				int visibleIndex = start + i;
				if (visibleIndex < visibleIndices.size()) {
					int entryIndex = visibleIndices.get(visibleIndex);
					if (entryIndex < entries.size()) {
						entries.set(entryIndex, value.trim());
					}
				}
			}
		}

		if (!validationMessage.isEmpty()) {
			graphics.centeredText(font, validationMessage, width / 2, height - 56, 0xFF5555);
		}

		super.extractRenderState(graphics, mouseX, mouseY, partialTick);
	}

	@Override
	public void onClose() {
		minecraft.gui.setScreen(parent);
	}
}
