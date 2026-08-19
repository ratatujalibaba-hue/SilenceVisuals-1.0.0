package ru.armani.silencevisuals.visual;

import net.minecraft.client.gui.DrawContext;
import ru.armani.silencevisuals.module.Category;
import ru.armani.silencevisuals.module.Module;
import ru.armani.silencevisuals.module.setting.BooleanSetting;
import ru.armani.silencevisuals.module.setting.ColorSetting;
import ru.armani.silencevisuals.module.setting.ModeSetting;
import ru.armani.silencevisuals.module.setting.NumberSetting;
import ru.armani.silencevisuals.utils.ColorUtils;
import ru.armani.silencevisuals.utils.CombatTracker;

/** Custom crosshair drawn on top of the hud; hides the vanilla one. */
public class Crosshair extends Module {
	private final ModeSetting style = add(new ModeSetting("Style", "Cross", "Cross", "Dot", "Circle", "Brackets"));
	private final NumberSetting gap = add(new NumberSetting("Gap", 3.0, 0.0, 10.0, 1.0));
	private final NumberSetting length = add(new NumberSetting("Length", 5.0, 1.0, 14.0, 1.0));
	private final NumberSetting thickness = add(new NumberSetting("Thickness", 1.0, 1.0, 4.0, 1.0));
	private final BooleanSetting dynamic = add(new BooleanSetting("Attack Dynamic", true));
	private final BooleanSetting outline = add(new BooleanSetting("Outline", true));
	private final ColorSetting color = add(new ColorSetting("Color", ColorUtils.ACCENT));
	private final ColorSetting targetColor = add(new ColorSetting("Target Color", ColorUtils.RED));
	private final BooleanSetting hideVanilla = add(new BooleanSetting("Hide Vanilla", true));

	public Crosshair() {
		super("Crosshair", "Кастомный прицел", Category.VISUALS);
	}

	public boolean hidesVanilla() {
		return hideVanilla.get();
	}

	public void render(DrawContext context, int screenWidth, int screenHeight, float tickDelta) {
		if (mc.player == null || !mc.options.getPerspective().isFirstPerson()) {
			return;
		}
		int centerX = screenWidth / 2;
		int centerY = screenHeight / 2;
		boolean hasTarget = CombatTracker.getTarget() != null;
		int tint = hasTarget ? targetColor.get() : color.get();

		float charge = dynamic.get() ? mc.player.getAttackCooldownProgress(tickDelta) : 1.0f;
		int spread = (int) (gap.get() + (1.0f - charge) * 4.0f);
		int size = length.getInt();
		int width = thickness.getInt();

		switch (style.get()) {
			case "Dot" -> fill(context, centerX - width, centerY - width, width * 2, width * 2, tint);
			case "Circle" -> {
				int radius = Math.max(2, spread + size / 2);
				for (int i = 0; i < 360; i += 6) {
					int px = centerX + (int) Math.round(Math.cos(Math.toRadians(i)) * radius);
					int py = centerY + (int) Math.round(Math.sin(Math.toRadians(i)) * radius);
					fill(context, px, py, width, width, tint);
				}
			}
			case "Brackets" -> {
				int radius = spread + size;
				fill(context, centerX - radius, centerY - radius, size, width, tint);
				fill(context, centerX - radius, centerY - radius, width, size, tint);
				fill(context, centerX + radius - size, centerY - radius, size, width, tint);
				fill(context, centerX + radius - width, centerY - radius, width, size, tint);
				fill(context, centerX - radius, centerY + radius - width, size, width, tint);
				fill(context, centerX - radius, centerY + radius - size, width, size, tint);
				fill(context, centerX + radius - size, centerY + radius - width, size, width, tint);
				fill(context, centerX + radius - width, centerY + radius - size, width, size, tint);
			}
			default -> {
				fill(context, centerX - spread - size, centerY - width / 2, size, Math.max(1, width), tint);
				fill(context, centerX + spread, centerY - width / 2, size, Math.max(1, width), tint);
				fill(context, centerX - width / 2, centerY - spread - size, Math.max(1, width), size, tint);
				fill(context, centerX - width / 2, centerY + spread, Math.max(1, width), size, tint);
			}
		}
	}

	private void fill(DrawContext context, int x, int y, int width, int height, int color) {
		if (outline.get()) {
			context.fill(x - 1, y - 1, x + width + 1, y + height + 1, 0x90000000);
		}
		context.fill(x, y, x + width, y + height, color);
	}
}
