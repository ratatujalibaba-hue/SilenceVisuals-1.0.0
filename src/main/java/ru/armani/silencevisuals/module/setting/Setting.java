package ru.armani.silencevisuals.module.setting;

import com.google.gson.JsonElement;

import java.util.function.BooleanSupplier;

public abstract class Setting {
	private final String name;
	private BooleanSupplier visibility = () -> true;

	protected Setting(String name) {
		this.name = name;
	}

	public String getName() {
		return name;
	}

	/** Hides the setting in the GUI while the supplier returns false. */
	public Setting visibleWhen(BooleanSupplier supplier) {
		this.visibility = supplier;
		return this;
	}

	public boolean isVisible() {
		return visibility.getAsBoolean();
	}

	public abstract JsonElement save();

	public abstract void load(JsonElement element);
}
