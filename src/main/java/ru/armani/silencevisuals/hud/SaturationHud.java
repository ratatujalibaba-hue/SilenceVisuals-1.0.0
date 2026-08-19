package ru.armani.silencevisuals.hud;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.player.HungerManager;
import ru.armani.silencevisuals.module.HudModule;
import ru.armani.silencevisuals.module.setting.BooleanSetting;
import ru.armani.silencevisuals.module.setting.ColorSetting;
import ru.armani.silencevisuals.utils.ColorUtils;
import ru.armani.silencevisuals.utils.RenderUtils;

public class SaturationHud extends HudModule {
	private static final int WIDTH = 92;

	private final BooleanSetting showNumbers = add(new BooleanSetting("Numbers", true));
	private final BooleanSetting showHealth = add(new BooleanSetting("Health Row", true));
	private final ColorSetting color = add(new ColorSetting("Color", ColorUtils.ACCENT));

	public SaturationHud() {
		super("Saturation HUD", "Точная шкала сытости и насыщения", 0.42, 0.9);
	}

	@Override
	public void render(DrawContext context, int x, int y, float tickDelta) {
		if (mc.player == null) {
			return;
		}
		HungerManager hunger = mc.player.getHungerManager();
		int accent = color.get();

		row(context, x, y, "FOOD", hunger.getFoodLevel() / 20.0f,
				String.format("%d/20", hunger.getFoodLevel()), accent);
		row(context, x, y + 12, "SAT", Math.min(1.0f, hunger.getSaturationLevel() / 20.0f),
				String.format("%.1f", hunger.getSaturationLevel()), ColorUtils.limeGradient(0.35f));
		if (showHealth.get()) {
			float fraction = mc.player.getHealth() / Math.max(1.0f, mc.player.getMaxHealth());
			row(context, x, y + 24, "HP", fraction, String.format("%.1f", mc.player.getHealth()),
					ColorUtils.health(fraction));
		}
	}

	private void row(DrawContext context, int x, int y, String label, float fraction, String value, int accent) {
		context.drawText(RenderUtils.font(), label, x, y, ColorUtils.TEXT_DIM, true);
		RenderUtils.bar(context, x + 24, y + 2, WIDTH - 24, 4, fraction, 0x80151814, accent);
		if (showNumbers.get()) {
			context.drawText(RenderUtils.font(), value, x + WIDTH + 4, y, accent, true);
		}
	}
}
