package com.crescent.client.module;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Locale;
import java.util.Properties;

/** Registry of all Crescent modules and their saved state. */
public final class Modules {
	private static final List<Module> ALL = new ArrayList<>();
	private static final Deque<Long> LEFT_CLICKS = new ArrayDeque<>();
	private static final Deque<Long> RIGHT_CLICKS = new ArrayDeque<>();
	private static boolean lastLeft;
	private static boolean lastRight;
	private static final Instant SESSION_START = Instant.now();
	private static Path configFile;

	private static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("HH:mm:ss");

	static {
		ALL.add(new Module("fps", "FPS Counter", "HUD", true, () -> {
			Minecraft mc = Minecraft.getInstance();
			return List.of("FPS: " + mc.getFps());
		}));
		ALL.add(new Module("cps", "CPS Counter", "HUD", true, () ->
				List.of("CPS: " + (LEFT_CLICKS.size()) + " | " + (RIGHT_CLICKS.size()))));
		ALL.add(new Module("keystrokes", "Keystrokes", "HUD", false, () -> {
			Minecraft mc = Minecraft.getInstance();
			return List.of(
					key("W", mc.options.keyUp.isDown()) + " " + key("A", mc.options.keyLeft.isDown())
							+ " " + key("S", mc.options.keyDown.isDown()) + " " + key("D", mc.options.keyRight.isDown()),
					key("SPACE", mc.options.keyJump.isDown()) + " " + key("LMB", mc.options.keyAttack.isDown())
							+ " " + key("RMB", mc.options.keyUse.isDown()));
		}));
		ALL.add(new Module("coords", "Coordinates", "HUD", false, () -> {
			LocalPlayer p = Minecraft.getInstance().player;
			if (p == null) return List.of("XYZ: -");
			return List.of(String.format(Locale.ROOT, "XYZ: %d, %d, %d", p.getBlockX(), p.getBlockY(), p.getBlockZ()));
		}));
		ALL.add(new Module("direction", "Direction", "HUD", false, () -> {
			LocalPlayer p = Minecraft.getInstance().player;
			if (p == null) return List.of("Facing: -");
			return List.of("Facing: " + p.getDirection().getName());
		}));
		ALL.add(new Module("ping", "Ping", "HUD", false, () -> {
			Minecraft mc = Minecraft.getInstance();
			if (mc.player == null || mc.getConnection() == null) return List.of("Ping: -");
			var info = mc.getConnection().getPlayerInfo(mc.player.getUUID());
			return List.of("Ping: " + (info == null ? "-" : info.getLatency() + " ms"));
		}));
		ALL.add(new Module("clock", "Clock", "HUD", false, () -> List.of(LocalTime.now().format(CLOCK))));
		ALL.add(new Module("memory", "Memory Usage", "HUD", false, () -> {
			Runtime rt = Runtime.getRuntime();
			long used = (rt.totalMemory() - rt.freeMemory()) / (1024 * 1024);
			long max = rt.maxMemory() / (1024 * 1024);
			return List.of("Memory: " + used + " / " + max + " MB");
		}));
		ALL.add(new Module("session", "Session Timer", "HUD", false, () -> {
			long s = java.time.Duration.between(SESSION_START, Instant.now()).getSeconds();
			return List.of(String.format(Locale.ROOT, "Session: %02d:%02d:%02d", s / 3600, (s / 60) % 60, s % 60));
		}));
	}

	private Modules() {}

	private static String key(String label, boolean down) {
		return down ? "[" + label + "]" : label;
	}

	public static List<Module> all() { return ALL; }

	public static Module byId(String id) {
		for (Module m : ALL) if (m.getId().equals(id)) return m;
		return null;
	}

	/** Loads saved module states from the Fabric config folder. */
	public static void load() {
		configFile = FabricLoader.getInstance().getConfigDir().resolve("crescent.properties");
		if (!Files.exists(configFile)) return;
		Properties props = new Properties();
		try (InputStream in = Files.newInputStream(configFile)) {
			props.load(in);
		} catch (IOException ignored) {
			return;
		}
		for (Module m : ALL) {
			String v = props.getProperty("module." + m.getId());
			if (v != null) m.setEnabled(Boolean.parseBoolean(v));
		}
	}

	/** Saves module states. Called whenever a toggle changes. */
	public static void save() {
		if (configFile == null) return;
		Properties props = new Properties();
		for (Module m : ALL) props.setProperty("module." + m.getId(), Boolean.toString(m.isEnabled()));
		try {
			Files.createDirectories(configFile.getParent());
			try (OutputStream out = Files.newOutputStream(configFile)) {
				props.store(out, "Crescent Client settings");
			}
		} catch (IOException ignored) {
		}
	}

	/** Called once per client tick to track clicks for the CPS module. */
	public static void tick() {
		Minecraft mc = Minecraft.getInstance();
		long now = System.currentTimeMillis();
		boolean left = mc.options.keyAttack.isDown();
		boolean right = mc.options.keyUse.isDown();
		if (left && !lastLeft) LEFT_CLICKS.addLast(now);
		if (right && !lastRight) RIGHT_CLICKS.addLast(now);
		lastLeft = left;
		lastRight = right;
		while (!LEFT_CLICKS.isEmpty() && now - LEFT_CLICKS.peekFirst() > 1000) LEFT_CLICKS.pollFirst();
		while (!RIGHT_CLICKS.isEmpty() && now - RIGHT_CLICKS.peekFirst() > 1000) RIGHT_CLICKS.pollFirst();
	}
}
