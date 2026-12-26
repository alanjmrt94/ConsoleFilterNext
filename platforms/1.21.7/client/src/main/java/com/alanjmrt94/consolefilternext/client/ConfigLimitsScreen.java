package com.alanjmrt94.consolefilternext.client;

import java.nio.charset.Charset;

import com.alanjmrt94.consolefilternext.CommandAccess;
import com.alanjmrt94.consolefilternext.client.config.ConfigEditorModel;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class ConfigLimitsScreen extends Screen {

	private final ConsoleFilterConfigScreen parent;
	private final ConfigEditorModel model;

	private EditBox maxRegexLengthBox;
	private EditBox maxFiltersPerListBox;
	private EditBox maxImportBytesBox;
	private EditBox regexTimeoutBox;
	private EditBox permissionBox;
	private EditBox charsetBox;
	private String statusMessage = "";

	public ConfigLimitsScreen(ConsoleFilterConfigScreen parent, ConfigEditorModel model) {
		super(Component.literal("Limits"));
		this.parent = parent;
		this.model = model;
	}

	@Override
	protected void init() {
		int left = 40;
		int fieldWidth = width - 80;
		int y = 36;

		maxRegexLengthBox = addField(left, y, fieldWidth, String.valueOf(model.getMaxRegexLength()));
		y += 28;
		maxFiltersPerListBox = addField(left, y, fieldWidth, String.valueOf(model.getMaxFiltersPerList()));
		y += 28;
		maxImportBytesBox = addField(left, y, fieldWidth, String.valueOf(model.getMaxImportBytesValue()));
		y += 28;
		regexTimeoutBox = addField(left, y, fieldWidth, String.valueOf(model.getRegexMatchTimeoutMillis()));
		y += 28;
		permissionBox = addField(left, y, fieldWidth, String.valueOf(model.getCommandPermissionLevel()));
		y += 28;
		charsetBox = addField(left, y, fieldWidth, model.getConsoleCharset());
		charsetBox.setMaxLength(64);

		addRenderableWidget(Button.builder(Component.literal("Apply"), button -> applyAndClose())
			.bounds(width / 2 - 110, height - 28, 100, 20).build());
		addRenderableWidget(Button.builder(Component.literal("Back"), button -> onClose())
			.bounds(width / 2 + 10, height - 28, 100, 20).build());
	}

	private EditBox addField(int x, int y, int width, String value) {
		EditBox box = new EditBox(font, x, y, width, 20, Component.empty());
		box.setMaxLength(32);
		box.setValue(value);
		addRenderableWidget(box);
		return box;
	}

	private void applyAndClose() {
		try {
			int maxRegexLength = parsePositiveInt(maxRegexLengthBox.getValue(), 1, 4096);
			int maxFiltersPerList = parsePositiveInt(maxFiltersPerListBox.getValue(), 1, 4096);
			long maxImportBytes = parsePositiveLong(maxImportBytesBox.getValue(), 1L, 16_777_216L);
			long timeout = parsePositiveLong(regexTimeoutBox.getValue(), 1L, 5_000L);
			int permission = Integer.parseInt(permissionBox.getValue().trim());
			if (permission < CommandAccess.MIN_PERMISSION_LEVEL || permission > CommandAccess.MAX_PERMISSION_LEVEL) {
				statusMessage = "commandPermissionLevel must be 0-4.";
				return;
			}
			String charset = charsetBox.getValue().trim();
			if (!charset.isEmpty() && !Charset.isSupported(charset)) {
				statusMessage = "Unsupported charset: " + charset;
				return;
			}
			model.setMaxRegexLength(maxRegexLength);
			model.setMaxFiltersPerList(maxFiltersPerList);
			model.setMaxImportBytes(maxImportBytes);
			model.setRegexMatchTimeoutMillis(timeout);
			model.setCommandPermissionLevel(permission);
			model.setConsoleCharset(charset);
			onClose();
		} catch (NumberFormatException exception) {
			statusMessage = "Numeric values must be integers.";
		} catch (IllegalArgumentException exception) {
			statusMessage = exception.getMessage();
		}
	}

	private static int parsePositiveInt(String raw, int min, int max) {
		int value = Integer.parseInt(raw.trim());
		if (value < min || value > max) {
			throw new IllegalArgumentException("Value must be between " + min + " and " + max + ".");
		}
		return value;
	}

	private static long parsePositiveLong(String raw, long min, long max) {
		long value = Long.parseLong(raw.trim());
		if (value < min || value > max) {
			throw new IllegalArgumentException("Value must be between " + min + " and " + max + ".");
		}
		return value;
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		renderBackground(graphics, mouseX, mouseY, partialTick);
		graphics.drawCenteredString(font, title, width / 2, 12, 0xFFFFFF);
		graphics.drawString(font, "maxRegexLength", 40, 26, 0xAAAAAA);
		graphics.drawString(font, "maxFiltersPerList", 40, 54, 0xAAAAAA);
		graphics.drawString(font, "maxImportBytes", 40, 82, 0xAAAAAA);
		graphics.drawString(font, "regexMatchTimeoutMillis", 40, 110, 0xAAAAAA);
		graphics.drawString(font, "commandPermissionLevel (0-4)", 40, 138, 0xAAAAAA);
		graphics.drawString(font, "consoleCharset (empty = auto)", 40, 166, 0xAAAAAA);
		if (!statusMessage.isEmpty()) {
			graphics.drawCenteredString(font, statusMessage, width / 2, height - 48, 0xFF5555);
		}
		super.render(graphics, mouseX, mouseY, partialTick);
	}

	@Override
	public void onClose() {
		minecraft.setScreen(parent);
		parent.init();
	}
}
