package ru.armani.silencevisuals.utils;

import net.minecraft.util.math.MathHelper;

/** SilenceFreaks palette plus gradient / chroma helpers. */
public final class ColorUtils {
	/** Signature lime accent (#A3E635). */
	public static final int ACCENT = 0xFFA3E635;
	public static final int ACCENT_DARK = 0xFF6E9E1F;
	public static final int BACKGROUND = 0xF01A1C1A;
	public static final int PANEL = 0xF0202320;
	public static final int PANEL_LIGHT = 0xF02A2E29;
	public static final int GRID = 0x22A3E635;
	public static final int TEXT = 0xFFE6EBE3;
	public static final int TEXT_DIM = 0xFF7E877A;
	public static final int RED = 0xFFE64545;

	private ColorUtils() {
	}

	public static int getAlpha(int color) {
		return (color >> 24) & 0xFF;
	}

	public static int getRed(int color) {
		return (color >> 16) & 0xFF;
	}

	public static int getGreen(int color) {
		return (color >> 8) & 0xFF;
	}

	public static int getBlue(int color) {
		return color & 0xFF;
	}

	public static int rgba(int r, int g, int b, int a) {
		return ((a & 0xFF) << 24) | ((r & 0xFF) << 16) | ((g & 0xFF) << 8) | (b & 0xFF);
	}

	public static int withAlpha(int color, int alpha) {
		return (color & 0x00FFFFFF) | ((MathHelper.clamp(alpha, 0, 255)) << 24);
	}

	public static int withAlpha(int color, float alpha) {
		return withAlpha(color, Math.round(alpha * 255.0f));
	}

	/** Multiplies the alpha channel, used for fade-in animations. */
	public static int fade(int color, float factor) {
		return withAlpha(color, Math.round(getAlpha(color) * MathHelper.clamp(factor, 0.0f, 1.0f)));
	}

	public static int mix(int from, int to, float delta) {
		float d = MathHelper.clamp(delta, 0.0f, 1.0f);
		return rgba(
				Math.round(MathHelper.lerp(d, getRed(from), getRed(to))),
				Math.round(MathHelper.lerp(d, getGreen(from), getGreen(to))),
				Math.round(MathHelper.lerp(d, getBlue(from), getBlue(to))),
				Math.round(MathHelper.lerp(d, getAlpha(from), getAlpha(to))));
	}

	/** Lime gradient sample, {@code delta} 0 = dark lime, 1 = bright lime. */
	public static int limeGradient(float delta) {
		return mix(ACCENT_DARK, ACCENT, delta);
	}

	/** Animated hue cycle kept inside the lime family unless {@code full} saturation is wanted. */
	public static int chroma(int offset, int alpha) {
		float hue = (((System.currentTimeMillis() + offset * 12L) % 4000L) / 4000.0f);
		return withAlpha(MathHelper.hsvToArgb(hue, 0.75f, 1.0f, 255), alpha);
	}

	/** Lime "pulse" used for oscilloscope lines and active tabs. */
	public static int pulse(float speed) {
		float t = (float) ((Math.sin(System.currentTimeMillis() / 1000.0 * speed) + 1.0) / 2.0);
		return mix(ACCENT_DARK, ACCENT, t);
	}

	/** Health based color: lime when healthy, red when nearly dead. */
	public static int health(float fraction) {
		return mix(RED, ACCENT, MathHelper.clamp(fraction, 0.0f, 1.0f));
	}
}
