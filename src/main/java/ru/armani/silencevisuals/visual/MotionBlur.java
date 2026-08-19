package ru.armani.silencevisuals.visual;

import net.minecraft.client.gui.DrawContext;
import ru.armani.silencevisuals.module.Category;
import ru.armani.silencevisuals.module.Module;
import ru.armani.silencevisuals.module.setting.BooleanSetting;
import ru.armani.silencevisuals.module.setting.NumberSetting;
import ru.armani.silencevisuals.utils.ColorUtils;
import ru.armani.silencevisuals.utils.MathUtils;

/**
 * Speed based screen effect. A real accumulation blur needs a framebuffer copy every frame,
 * so this uses a cheap vignette that tightens with movement speed and keeps the frame time flat.
 */
public class MotionBlur extends Module {
	private final NumberSetting strength = add(new NumberSetting("Strength", 0.6, 0.1, 1.0, 0.05));
	private final NumberSetting threshold = add(new NumberSetting("Speed Threshold", 0.12, 0.0, 0.6, 0.01));
	private final BooleanSetting sprintOnly = add(new BooleanSetting("Sprint Only", false));

	private float intensity;
	private long lastFrame = System.currentTimeMillis();

	public MotionBlur() {
		super("Motion Blur", "Эффект размытия экрана в движении", Category.VISUALS);
	}

	public void renderOverlay(DrawContext context, int width, int height) {
		long now = System.currentTimeMillis();
		float delta = Math.min((now - lastFrame) / 1000.0f, 0.1f);
		lastFrame = now;

		if (mc.player == null) {
			return;
		}
		double speed = mc.player.getVelocity().horizontalLength();
		boolean active = speed > threshold.get() && (!sprintOnly.get() || mc.player.isSprinting());
		float target = active ? (float) Math.min(1.0, (speed - threshold.get()) * 4.0) : 0.0f;
		intensity = MathUtils.approach(intensity, target, 6.0f, delta);
		if (intensity < 0.02f) {
			return;
		}

		int alpha = Math.round(140 * intensity * strength.getFloat());
		int color = ColorUtils.rgba(0, 0, 0, alpha);
		int transparent = ColorUtils.rgba(0, 0, 0, 0);
		int border = Math.max(width, height) / 5;
		context.fillGradient(0, 0, border, height, color, transparent);
		context.fillGradient(width - border, 0, width, height, transparent, color);
		context.fillGradient(0, 0, width, border, color, transparent);
		context.fillGradient(0, height - border, width, height, transparent, color);
	}
}
