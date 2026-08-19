package ru.armani.silencevisuals.visual;

import ru.armani.silencevisuals.module.Category;
import ru.armani.silencevisuals.module.Module;
import ru.armani.silencevisuals.module.setting.ModeSetting;
import ru.armani.silencevisuals.module.setting.NumberSetting;

/** Maximum world brightness. Gamma mode is free, night vision mode uses the vanilla effect look. */
public class FullBright extends Module {
	private final ModeSetting mode = add(new ModeSetting("Mode", "Gamma", "Gamma", "Night Vision"));
	private final NumberSetting gamma = add(new NumberSetting("Gamma", 16.0, 1.0, 32.0, 0.5));

	private double previousGamma = 1.0;

	public FullBright() {
		super("Full Bright", "Бесконечная максимальная яркость мира", Category.VISUALS);
	}

	@Override
	public void onEnable() {
		previousGamma = mc.options.getGamma().getValue();
	}

	@Override
	public void onDisable() {
		mc.options.getGamma().setValue(previousGamma);
	}

	@Override
	public void onTick() {
		if (mode.is("Gamma")) {
			mc.options.getGamma().setValue(gamma.get());
		}
	}

	public boolean isNightVision() {
		return isEnabled() && mode.is("Night Vision");
	}
}
