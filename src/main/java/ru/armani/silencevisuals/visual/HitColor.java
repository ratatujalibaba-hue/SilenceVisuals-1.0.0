package ru.armani.silencevisuals.visual;

import net.minecraft.client.gui.DrawContext;
import ru.armani.silencevisuals.module.Category;
import ru.armani.silencevisuals.module.Module;
import ru.armani.silencevisuals.module.setting.BooleanSetting;
import ru.armani.silencevisuals.module.setting.ColorSetting;
import ru.armani.silencevisuals.module.setting.NumberSetting;
import ru.armani.silencevisuals.utils.ColorUtils;
import ru.armani.silencevisuals.utils.CombatTracker;

/** Custom damage flash: entity tint color plus an optional screen edge flash. */
public class HitColor extends Module {
	private final ColorSetting entityColor = add(new ColorSetting("Entity Color", ColorUtils.ACCENT));
	private final BooleanSetting screenFlash = add(new BooleanSetting("Screen Flash", true));
	private final NumberSetting flashDuration = add(new NumberSetting("Flash Duration", 0.4, 0.1, 2.0, 0.05));
	private final NumberSetting flashOpacity = add(new NumberSetting("Flash Opacity", 70.0, 5.0, 200.0, 1.0));

	public HitColor() {
		super("Hit Color", "Кастомный цвет вспышки урона", Category.VISUALS);
	}

	public int getEntityColor() {
		return entityColor.get();
	}

	public void renderOverlay(DrawContext context, int width, int height) {
		if (!screenFlash.get()) {
			return;
		}
		long elapsed = System.currentTimeMillis() - CombatTracker.getLastHurtTime();
		double duration = flashDuration.get() * 1000.0;
		if (elapsed > duration) {
			return;
		}
		float fade = (float) (1.0 - elapsed / duration);
		int color = ColorUtils.withAlpha(entityColor.get(), Math.round(flashOpacity.getFloat() * fade));
		int border = Math.max(width, height) / 8;
		context.fillGradient(0, 0, width, border, color, ColorUtils.withAlpha(color, 0));
		context.fillGradient(0, height - border, width, height, ColorUtils.withAlpha(color, 0), color);
		context.fillGradient(0, 0, border, height, color, ColorUtils.withAlpha(color, 0));
		context.fillGradient(width - border, 0, width, height, ColorUtils.withAlpha(color, 0), color);
	}
}
