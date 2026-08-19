package ru.armani.silencevisuals.utils;

import ru.armani.silencevisuals.module.Category;
import ru.armani.silencevisuals.module.Module;
import ru.armani.silencevisuals.module.setting.BooleanSetting;
import ru.armani.silencevisuals.module.setting.NumberSetting;

/**
 * OptiFine style zoom. While the module keybind is held the fov is divided by the zoom factor,
 * the value is smoothed to avoid the vanilla snap.
 */
public class Zoom extends Module {
	private final NumberSetting factor = add(new NumberSetting("Factor", 4.0, 1.5, 12.0, 0.5));
	private final NumberSetting smoothness = add(new NumberSetting("Smoothness", 12.0, 1.0, 40.0, 0.5));
	private final BooleanSetting reduceSensitivity = add(new BooleanSetting("Reduce Sensitivity", true));
	private final BooleanSetting smoothCamera = add(new BooleanSetting("Cinematic Camera", false));

	private float progress;
	private long lastFrame = System.currentTimeMillis();
	private boolean previousSmoothCamera;

	public Zoom() {
		super("Zoom", "PvP приближение камеры", Category.UTILITIES);
	}

	@Override
	public void onEnable() {
		if (mc.options != null) {
			previousSmoothCamera = mc.options.smoothCameraEnabled;
			if (smoothCamera.get()) {
				mc.options.smoothCameraEnabled = true;
			}
		}
	}

	@Override
	public void onDisable() {
		if (mc.options != null) {
			mc.options.smoothCameraEnabled = previousSmoothCamera;
		}
	}

	/** Multiplier applied to the vanilla fov by GameRendererMixin. */
	public double getFovMultiplier() {
		long now = System.currentTimeMillis();
		float delta = Math.min((now - lastFrame) / 1000.0f, 0.1f);
		lastFrame = now;
		progress = ru.armani.silencevisuals.utils.MathUtils.approach(progress, isEnabled() ? 1.0f : 0.0f,
				smoothness.getFloat(), delta);
		if (progress < 0.001f) {
			return 1.0;
		}
		return 1.0 / (1.0 + (factor.get() - 1.0) * progress);
	}

	public boolean isReducedSensitivity() {
		return reduceSensitivity.get();
	}
}
