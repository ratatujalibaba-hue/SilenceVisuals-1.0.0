package ru.armani.silencevisuals.module.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

import java.util.Arrays;
import java.util.List;

public class ModeSetting extends Setting {
	private final List<String> modes;
	private int index;

	public ModeSetting(String name, String defaultMode, String... modes) {
		super(name);
		this.modes = Arrays.asList(modes);
		this.index = Math.max(0, this.modes.indexOf(defaultMode));
	}

	public String get() {
		return modes.get(index);
	}

	public boolean is(String mode) {
		return get().equalsIgnoreCase(mode);
	}

	public int getIndex() {
		return index;
	}

	public List<String> getModes() {
		return modes;
	}

	public void cycle(int direction) {
		index = Math.floorMod(index + direction, modes.size());
	}

	public void set(String mode) {
		int found = modes.indexOf(mode);
		if (found >= 0) {
			index = found;
		}
	}

	@Override
	public JsonElement save() {
		return new JsonPrimitive(get());
	}

	@Override
	public void load(JsonElement element) {
		if (element != null && element.isJsonPrimitive()) {
			set(element.getAsString());
		}
	}
}
