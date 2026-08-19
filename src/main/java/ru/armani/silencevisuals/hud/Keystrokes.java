package ru.armani.silencevisuals.hud;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import ru.armani.silencevisuals.module.HudModule;
import ru.armani.silencevisuals.module.setting.BooleanSetting;
import ru.armani.silencevisuals.module.setting.ColorSetting;
import ru.armani.silencevisuals.module.setting.NumberSetting;
import ru.armani.silencevisuals.utils.ColorUtils;
import ru.armani.silencevisuals.utils.MathUtils;
import ru.armani.silencevisuals.utils.RenderUtils;

import java.util.HashMap;
import java.util.Map;

/** WASD + mouse keys with a smooth lime fade-out, plus a CPS counter. */
public class Keystrokes extends HudModule {
	private static final int SIZE = 20;
	private static final int GAP = 2;

	private final BooleanSetting mouseKeys = add(new BooleanSetting("Mouse Keys", true));
	private final BooleanSetting spaceBar = add(new BooleanSetting("Space Bar", true));
	private final BooleanSetting showCps = add(new BooleanSetting("Show CPS", true));
	private final NumberSetting fadeSpeed = add(new NumberSetting("Fade Speed", 12.0, 2.0, 30.0, 0.5));
	private final ColorSetting color = add(new ColorSetting("Color", ColorUtils.ACCENT));

	private final Map<String, Float> animations = new HashMap<>();
	private long lastFrame = System.currentTimeMillis();

	public Keystrokes() {
		super("Hotkeys", "WASD, пробел и кнопки мыши с затуханием", 0.02, 0.55);
	}

	@Override
	public void render(DrawContext context, int x, int y, float tickDelta) {
		long now = System.currentTimeMillis();
		float delta = Math.min((now - lastFrame) / 1000.0f, 0.1f);
		lastFrame = now;

		key(context, "W", x + SIZE + GAP, y, pressed(mc.options.forwardKey), delta, SIZE);
		key(context, "A", x, y + SIZE + GAP, pressed(mc.options.leftKey), delta, SIZE);
		key(context, "S", x + SIZE + GAP, y + SIZE + GAP, pressed(mc.options.backKey), delta, SIZE);
		key(context, "D", x + (SIZE + GAP) * 2, y + SIZE + GAP, pressed(mc.options.rightKey), delta, SIZE);

		int row = y + (SIZE + GAP) * 2;
		if (mouseKeys.get()) {
			int half = SIZE + GAP + SIZE / 2 - GAP / 2;
			keyWide(context, showCps.get() ? "LMB " + ClickCounter.getLeftCps() : "LMB", x, row,
					pressed(mc.options.attackKey), delta, half);
			keyWide(context, showCps.get() ? "RMB " + ClickCounter.getRightCps() : "RMB", x + half + GAP, row,
					pressed(mc.options.useKey), delta, half);
			row += SIZE + GAP;
		}
		if (spaceBar.get()) {
			keyWide(context, "____", x, row, pressed(mc.options.jumpKey), delta, (SIZE + GAP) * 3 - GAP);
		}
	}

	private boolean pressed(KeyBinding binding) {
		return binding.isPressed();
	}

	private void key(DrawContext context, String label, int x, int y, boolean pressed, float delta, int size) {
		keyWide(context, label, x, y, pressed, delta, size);
	}

	private void keyWide(DrawContext context, String label, int x, int y, boolean pressed, float delta, int width) {
		float progress = animations.getOrDefault(label, 0.0f);
		progress = MathUtils.approach(progress, pressed ? 1.0f : 0.0f, fadeSpeed.getFloat(), delta);
		animations.put(label, progress);

		int accent = color.get();
		int background = ColorUtils.mix(ColorUtils.withAlpha(ColorUtils.PANEL, 150), ColorUtils.withAlpha(accent, 210),
				progress);
		int textColor = ColorUtils.mix(ColorUtils.TEXT, 0xFF10140F, progress);

		context.fill(x, y, x + width, y + SIZE, background);
		context.drawBorder(x, y, width, SIZE, ColorUtils.withAlpha(accent, (int) (60 + 160 * progress)));
		RenderUtils.textCentered(context, label, x + width / 2, y + (SIZE - 8) / 2, textColor);
	}
}
