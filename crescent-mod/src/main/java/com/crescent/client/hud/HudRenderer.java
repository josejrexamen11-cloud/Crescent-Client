package com.crescent.client.hud;

import com.crescent.client.module.Module;
import com.crescent.client.module.Modules;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.Minecraft;

/** Draws every enabled module as a stacked text block in the top-left corner. */
public final class HudRenderer {
	private static final int LINE_HEIGHT = 10;
	private static final int PADDING = 4;
	private static final int BACKGROUND = 0x88000000;
	private static final int TEXT = 0xFFFFFFFF;
	private static final int ACCENT = 0xFFB48CFF;

	private HudRenderer() {}

	public static void register() {
		HudRenderCallback.EVENT.register((graphics, tickCounter) -> {
			Minecraft mc = Minecraft.getInstance();
			if (mc.options.hideGui || mc.player == null) return;

			int y = PADDING;
			for (Module module : Modules.all()) {
				if (!module.isEnabled()) continue;
				for (String line : module.lines()) {
					int width = mc.font.width(line);
					graphics.fill(PADDING - 2, y - 2, PADDING + width + 2, y + LINE_HEIGHT - 2, BACKGROUND);
					graphics.drawString(mc.font, line, PADDING, y, TEXT, false);
					y += LINE_HEIGHT;
				}
			}
		});
	}
}
