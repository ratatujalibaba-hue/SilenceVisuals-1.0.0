package ru.armani.silencevisuals.utils;

import net.minecraft.util.math.MathHelper;

/** Easing helpers used by the Sci-Fi open/close animations. */
public final class MathUtils {
	private MathUtils() {
	}

	public static double clamp01(double value) {
		return MathHelper.clamp(value, 0.0, 1.0);
	}

	public static float easeOutCubic(float t) {
		float x = 1.0f - (float) clamp01(t);
		return 1.0f - x * x * x;
	}

	public static float easeInOutCubic(float t) {
		float x = (float) clamp01(t);
		return x < 0.5f ? 4.0f * x * x * x : 1.0f - (float) Math.pow(-2.0f * x + 2.0f, 3) / 2.0f;
	}

	public static float easeOutBack(float t) {
		float c1 = 1.70158f;
		float c3 = c1 + 1.0f;
		float x = (float) clamp01(t) - 1.0f;
		return 1.0f + c3 * x * x * x + c1 * x * x;
	}

	public static float easeOutElastic(float t) {
		float x = (float) clamp01(t);
		if (x == 0.0f || x == 1.0f) {
			return x;
		}
		float c4 = (float) (2.0 * Math.PI / 3.0);
		return (float) (Math.pow(2, -10 * x) * Math.sin((x * 10 - 0.75f) * c4) + 1);
	}

	/** Frame-rate independent approach of {@code current} towards {@code target}. */
	public static float approach(float current, float target, float speed, float deltaSeconds) {
		float factor = 1.0f - (float) Math.exp(-speed * deltaSeconds);
		return current + (target - current) * MathHelper.clamp(factor, 0.0f, 1.0f);
	}

	public static float lerp(float from, float to, float delta) {
		return from + (to - from) * (float) clamp01(delta);
	}

	public static double round(double value, int decimals) {
		double factor = Math.pow(10, decimals);
		return Math.round(value * factor) / factor;
	}
}
