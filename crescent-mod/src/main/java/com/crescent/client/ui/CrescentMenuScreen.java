package com.crescent.client.ui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class CrescentMenuScreen extends Screen {
	public CrescentMenuScreen() {
		super(Component.literal("Crescent Client"));
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		super.render(graphics, mouseX, mouseY, partialTick);
		graphics.drawCenteredString(this.font, this.title, this.width / 2, this.height / 2 - 10, 0xFFFFFFFF);
		graphics.drawCenteredString(this.font, Component.literal("Press Right Shift to close"),
				this.width / 2, this.height / 2 + 6, 0xFFAAAAAA);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
