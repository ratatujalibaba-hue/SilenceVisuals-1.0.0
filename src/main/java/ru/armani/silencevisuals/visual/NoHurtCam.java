package ru.armani.silencevisuals.visual;

import ru.armani.silencevisuals.module.Category;
import ru.armani.silencevisuals.module.Module;
import ru.armani.silencevisuals.module.setting.NumberSetting;

/** Removes (or scales down) the camera tilt applied when taking damage. */
public class NoHurtCam extends Module {
	private final NumberSetting strength = add(new NumberSetting("Strength", 0.0, 0.0, 1.0, 0.05));

	public NoHurtCam() {
		super("No HurtCam", "Отключение тряски камеры при уроне", Category.VISUALS);
	}

	public float getStrength() {
		return strength.getFloat();
	}

	/** True when the tilt is fully removed instead of only scaled down. */
	public boolean cancelTilt() {
		return strength.get() <= 0.001;
	}
}
