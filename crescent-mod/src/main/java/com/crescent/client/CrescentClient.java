package com.crescent.client;

import com.crescent.client.hud.HudRenderer;
import com.crescent.client.module.Modules;
import com.crescent.client.ui.CrescentMenuScreen;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class CrescentClient implements ClientModInitializer {
	public static final String MOD_ID = "crescent";

	private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
			Identifier.fromNamespaceAndPath(MOD_ID, "main"));

	// Right Shift opens the Crescent menu; pressing it again while open closes it.
	private static final KeyMapping OPEN_MENU = KeyBindingHelper.registerKeyBinding(new KeyMapping(
			"key.crescent.open_menu",
			InputConstants.Type.KEYSYM,
			GLFW.GLFW_KEY_RIGHT_SHIFT,
			CATEGORY));

	@Override
	public void onInitializeClient() {
		Modules.load();
		HudRenderer.register();
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			Modules.tick();
			while (OPEN_MENU.consumeClick()) {
				Minecraft mc = client;
				if (mc.screen instanceof CrescentMenuScreen) {
					mc.setScreen(null);
				} else {
					mc.setScreen(new CrescentMenuScreen());
				}
			}
		});
	}
}
