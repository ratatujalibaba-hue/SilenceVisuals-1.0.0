package ru.armani.silencevisuals.hud;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.effect.StatusEffectInstance;
import ru.armani.silencevisuals.module.HudModule;
import ru.armani.silencevisuals.module.setting.BooleanSetting;
import ru.armani.silencevisuals.module.setting.ColorSetting;
import ru.armani.silencevisuals.utils.ColorUtils;
import ru.armani.silencevisuals.utils.RenderUtils;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class PotionsHud extends HudModule {
	private final BooleanSetting showAmplifier = add(new BooleanSetting("Amplifier", true));
	private final BooleanSetting showBar = add(new BooleanSetting("Progress Bar", true));
	private final BooleanSetting rightAligned = add(new BooleanSetting("Right Aligned", true));
	private final ColorSetting color = add(new ColorSetting("Color", ColorUtils.ACCENT));

	public PotionsHud() {
		super("Potions", "Активные эффекты зелий с таймерами", 0.83, 0.05);
	}

	@Override
	public void render(DrawContext context, int x, int y, float tickDelta) {
		if (mc.player == null) {
			return;
		}
		List<StatusEffectInstance> effects = new ArrayList<>(mc.player.getStatusEffects());
		effects.sort(Comparator.comparingInt(StatusEffectInstance::getDuration).reversed());

		int accent = color.get();
		int row = 0;
		for (StatusEffectInstance effect : effects) {
			String name = effect.getEffectType().value().getName().getString();
			if (showAmplifier.get() && effect.getAmplifier() > 0) {
				name += " " + romanNumeral(effect.getAmplifier() + 1);
			}
			String time = effect.isInfinite() ? "∞" : formatDuration(effect.getDuration());
			int lineY = y + row * (showBar.get() ? 16 : 11);

			int nameWidth = RenderUtils.textWidth(name);
			int timeWidth = RenderUtils.textWidth(time);
			int textX = rightAligned.get() ? x - nameWidth - timeWidth - 6 : x;

			context.drawText(RenderUtils.font(), name, textX, lineY, ColorUtils.TEXT, true);
			context.drawText(RenderUtils.font(), time, textX + nameWidth + 6, lineY, accent, true);

			if (showBar.get()) {
				float fraction = effect.isInfinite() ? 1.0f : Math.min(1.0f, effect.getDuration() / (20.0f * 60.0f));
				RenderUtils.bar(context, textX, lineY + 10, nameWidth + timeWidth + 6, 2, fraction, 0x80151814, accent);
			}
			row++;
		}
	}

	private static String formatDuration(int ticks) {
		int seconds = ticks / 20;
		return String.format("%d:%02d", seconds / 60, seconds % 60);
	}

	private static String romanNumeral(int value) {
		return switch (value) {
			case 1 -> "I";
			case 2 -> "II";
			case 3 -> "III";
			case 4 -> "IV";
			case 5 -> "V";
			default -> String.valueOf(value);
		};
	}
}
