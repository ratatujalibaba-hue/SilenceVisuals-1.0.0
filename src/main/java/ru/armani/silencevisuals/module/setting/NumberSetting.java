package ru.armani.silencevisuals.module.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import net.minecraft.util.math.MathHelper;

public class NumberSetting extends Setting {
	private final double min;
	private final double max;
	private final double step;
	private double value;

	public NumberSetting(String name, double value, double min, double max, double step) {
		super(name);
		this.min = min;
		this.max = max;
		this.step = step;
		this.value = value;
	}

	public double get() {
		return value;
	}

	public float getFloat() {
		return (float) value;
	}

	public int getInt() {
		return (int) Math.round(value);
	}

	public void set(double raw) {
		double clamped = MathHelper.clamp(raw, min, max);
		this.value = Math.round(clamped / step) * step;
	}

	/** Sets the value from a normalized 0..1 slider position. */
	public void setFraction(double fraction) {
		set(min + (max - min) * MathHelper.clamp(fraction, 0.0, 1.0));
	}

	public double getFraction() {
		return max - min == 0 ? 0 : (value - min) / (max - min);
	}

	public double getMin() {
		return min;
	}

	public double getMax() {
		return max;
	}

	public boolean isInteger() {
		return step >= 1.0;
	}

	@Override
	public JsonElement save() {
		return new JsonPrimitive(value);
	}

	@Override
	public void load(JsonElement element) {
		if (element != null && element.isJsonPrimitive()) {
			set(element.getAsDouble());
		}
	}
}
