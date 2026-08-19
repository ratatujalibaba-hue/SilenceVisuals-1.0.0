package ru.armani.silencevisuals.utils;

import ru.armani.silencevisuals.module.Category;
import ru.armani.silencevisuals.module.Module;
import ru.armani.silencevisuals.module.setting.BooleanSetting;
import ru.armani.silencevisuals.module.setting.NumberSetting;

/** Mouse movement tweaks: raw multiplier and smoothing removal. */
public class TweakMouse extends Module {
	private final NumberSetting multiplier = add(new NumberSetting("Multiplier", 1.0, 0.1, 3.0, 0.05));
	private final BooleanSetting noAcceleration = add(new BooleanSetting("No Acceleration", true));
	private final BooleanSetting scrollFix = add(new BooleanSetting("Scroll Fix", true));

	public TweakMouse() {
		super("Tweak Mouse", "Оптимизация движений мыши", Category.UTILITIES);
	}

	public double apply(double delta) {
		return isEnabled() ? delta * multiplier.get() : delta;
	}

	public boolean isNoAcceleration() {
		return isEnabled() && noAcceleration.get();
	}

	public boolean isScrollFix() {
		return isEnabled() && scrollFix.get();
	}
}
