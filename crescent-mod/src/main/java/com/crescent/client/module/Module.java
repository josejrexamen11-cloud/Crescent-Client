package com.crescent.client.module;

import java.util.List;
import java.util.function.Supplier;

/** A toggleable HUD module that produces lines of text each frame. */
public final class Module {
	private final String id;
	private final String name;
	private final String category;
	private final Supplier<List<String>> lines;
	private boolean enabled;

	public Module(String id, String name, String category, boolean enabledByDefault, Supplier<List<String>> lines) {
		this.id = id;
		this.name = name;
		this.category = category;
		this.enabled = enabledByDefault;
		this.lines = lines;
	}

	public String getId() { return id; }
	public String getName() { return name; }
	public String getCategory() { return category; }
	public boolean isEnabled() { return enabled; }
	public void setEnabled(boolean enabled) { this.enabled = enabled; }
	public void toggle() { this.enabled = !this.enabled; }
	public List<String> lines() { return lines.get(); }
}
