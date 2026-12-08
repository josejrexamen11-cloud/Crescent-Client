package com.crescent.client.ui;

import com.crescent.client.module.Module;
import com.crescent.client.module.Modules;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Dark, Lunar-style module panel. Click a module to toggle it on or off. */
public class CrescentMenuScreen extends Screen {
	private static final int PANEL_WIDTH = 240;
	private static final int ROW_HEIGHT = 24;
	private static final int PANEL_BG = 0xE0101014;
	private static final int PANEL_BORDER = 0xFFB48CFF;
	private static final int HEADER_TEXT = 0xFFFFFFFF;
	private static final int SUB_TEXT = 0xFFAAAAAA;

	public CrescentMenuScreen() {
		super(Component.literal("Crescent Client"));
	}

	@Override
	protected void init() {
		int left = (this.width - PANEL_WIDTH) / 2 + 12;
		int top = this.height / 2 - (Modules.all().size() * ROW_HEIGHT) / 2 + 8;
		int index = 0;
		for (Module module : Modules.all()) {
			int y = top + index * ROW_HEIGHT;
			Button button = Button.builder(label(module), btn -> {
				module.toggle();
				Modules.save();
				btn.setMessage(label(module));
			}).bounds(left, y, PANEL_WIDTH - 24, 20).build();
			this.addRenderableWidget(button);
			index++;
		}
	}

	private static Component label(Module module) {
		return Component.literal(module.getName() + ": " + (module.isEnabled() ? "ON" : "OFF"));
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		super.render(graphics, mouseX, mouseY, partialTick);
		int rows = Modules.all().size();
		int panelHeight = rows * ROW_HEIGHT + 48;
		int x1 = (this.width - PANEL_WIDTH) / 2;
		int y1 = this.height / 2 - panelHeight / 2;
		int x2 = x1 + PANEL_WIDTH;
		int y2 = y1 + panelHeight;

		graphics.fill(x1, y1, x2, y2, PANEL_BG);
		graphics.fill(x1, y1, x2, y1 + 1, PANEL_BORDER);
		graphics.fill(x1, y2 - 1, x2, y2, PANEL_BORDER);
		graphics.drawCenteredString(this.font, "Crescent Client", this.width / 2, y1 + 8, HEADER_TEXT);
		graphics.drawCenteredString(this.font, "Right Shift to close", this.width / 2, y2 - 14, SUB_TEXT);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
