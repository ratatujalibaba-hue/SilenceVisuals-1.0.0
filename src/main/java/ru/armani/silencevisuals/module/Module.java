package ru.armani.silencevisuals.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import org.lwjgl.glfw.GLFW;
import ru.armani.silencevisuals.module.setting.Setting;

import java.util.ArrayList;
import java.util.List;

public abstract class Module {
	protected static final MinecraftClient mc = MinecraftClient.getInstance();

	private final String name;
	private final String description;
	private final Category category;
	private final List<Setting> settings = new ArrayList<>();

	private boolean enabled;
	private int key = GLFW.GLFW_KEY_UNKNOWN;
	private boolean keyDown;

	/** GUI animation state, driven by the click gui and kept here so it survives screen re-opens. */
	private boolean expanded;
	private float expandProgress;

	protected Module(String name, String description, Category category) {
		this.name = name;
		this.description = description;
		this.category = category;
	}

	public String getName() {
		return name;
	}

	public String getDescription() {
		return description;
	}

	public Category getCategory() {
		return category;
	}

	public List<Setting> getSettings() {
		return settings;
	}

	protected <T extends Setting> T add(T setting) {
		settings.add(setting);
		return setting;
	}

	public boolean isEnabled() {
		return enabled;
	}

	public void setEnabled(boolean enabled) {
		if (this.enabled == enabled) {
			return;
		}
		this.enabled = enabled;
		if (enabled) {
			onEnable();
		} else {
			onDisable();
		}
	}

	public void toggle() {
		setEnabled(!enabled);
	}

	public int getKey() {
		return key;
	}

	public void setKey(int key) {
		this.key = key;
	}

	/** Edge detection state for the raw GLFW bind polling. */
	public boolean isKeyDown() {
		return keyDown;
	}

	public void setKeyDown(boolean keyDown) {
		this.keyDown = keyDown;
	}

	public String getKeyName() {
		if (key == GLFW.GLFW_KEY_UNKNOWN) {
			return "NONE";
		}
		String name = GLFW.glfwGetKeyName(key, 0);
		return name == null ? "KEY " + key : name.toUpperCase();
	}

	public boolean isExpanded() {
		return expanded;
	}

	public void setExpanded(boolean expanded) {
		this.expanded = expanded;
	}

	public float getExpandProgress() {
		return expandProgress;
	}

	public void setExpandProgress(float expandProgress) {
		this.expandProgress = expandProgress;
	}

	public boolean hasVisibleSettings() {
		return settings.stream().anyMatch(Setting::isVisible);
	}

	protected ClientPlayerEntity player() {
		return mc.player;
	}

	protected ClientWorld world() {
		return mc.world;
	}

	/** True when the client is in a world and can safely be manipulated. */
	protected boolean inGame() {
		return mc.player != null && mc.world != null;
	}

	public void onEnable() {
	}

	public void onDisable() {
	}

	/** Called once per client tick while the module is enabled. */
	public void onTick() {
	}
}
