package ru.armani.silencevisuals.module.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import ru.armani.silencevisuals.utils.ColorUtils;

public class ColorSetting extends Setting {
	private int color;
	private boolean chroma;

	public ColorSetting(String name, int color) {
		super(name);
		this.color = color;
	}

	/** Raw stored ARGB color, ignoring the chroma cycle. */
	public int getRaw() {
		return color;
	}

	/** Effective ARGB color, taking the chroma cycle into account. */
	public int get() {
		return chroma ? ColorUtils.chroma(0, ColorUtils.getAlpha(color)) : color;
	}

	public void set(int color) {
		this.color = color;
	}

	public boolean isChroma() {
		return chroma;
	}

	public void setChroma(boolean chroma) {
		this.chroma = chroma;
	}

	@Override
	public JsonElement save() {
		return new JsonPrimitive((chroma ? "chroma:" : "") + Integer.toHexString(color));
	}

	@Override
	public void load(JsonElement element) {
		if (element == null || !element.isJsonPrimitive()) {
			return;
		}
		String raw = element.getAsString();
		chroma = raw.startsWith("chroma:");
		if (chroma) {
			raw = raw.substring("chroma:".length());
		}
		try {
			color = (int) Long.parseLong(raw, 16);
		} catch (NumberFormatException ignored) {
			// keep the default color when the config value is malformed
		}
	}
}
