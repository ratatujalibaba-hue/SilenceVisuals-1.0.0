package ru.armani.silencevisuals.hud;

import net.minecraft.client.gui.DrawContext;
import ru.armani.silencevisuals.module.HudModule;
import ru.armani.silencevisuals.module.setting.BooleanSetting;
import ru.armani.silencevisuals.module.setting.ColorSetting;
import ru.armani.silencevisuals.module.setting.ModeSetting;
import ru.armani.silencevisuals.utils.ColorUtils;
import ru.armani.silencevisuals.utils.RenderUtils;

public class Watermark extends HudModule {
	private final ModeSetting style = add(new ModeSetting("Style", "Bracket", "Bracket", "Plain", "Panel"));
	private final BooleanSetting showFps = add(new BooleanSetting("Show FPS", true));
	private final BooleanSetting showPing = add(new BooleanSetting("Show Ping", true));
	private final ColorSetting color = add(new ColorSetting("Color", ColorUtils.ACCENT));

	public Watermark() {
		super("Watermark", "Название мода в углу экрана", 0.008, 0.012);
		setEnabled(true);
	}

	@Override
	public void render(DrawContext context, int x, int y, float tickDelta) {
		int accent = color.get();
		String label = "Silence";
		String suffix = "Visuals";
		StringBuilder info = new StringBuilder();
		if (showFps.get()) {
			info.append(mc.getCurrentFps()).append(" FPS");
		}
		if (showPing.get() && mc.player != null && mc.getNetworkHandler() != null) {
			var entry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
			if (entry != null) {
				if (!info.isEmpty()) {
					info.append("  |  ");
				}
				info.append(entry.getLatency()).append(" MS");
			}
		}

		int textWidth = RenderUtils.textWidth(label + suffix);
		int infoWidth = info.isEmpty() ? 0 : RenderUtils.textWidth(info.toString());
		int width = Math.max(textWidth, infoWidth) + 12;
		int height = info.isEmpty() ? 15 : 24;

		if (style.is("Panel")) {
			RenderUtils.panel(context, x, y, width, height, ColorUtils.PANEL, ColorUtils.withAlpha(accent, 160));
		} else if (style.is("Bracket")) {
			RenderUtils.brackets(context, x, y, width, height, 5, accent);
		}

		int textX = x + 6;
		int textY = y + 4;
		textX = context.drawText(RenderUtils.font(), label, textX, textY, ColorUtils.TEXT, true);
		context.drawText(RenderUtils.font(), suffix, textX, textY, accent, true);
		if (!info.isEmpty()) {
			context.drawText(RenderUtils.font(), info.toString(), x + 6, y + 14, ColorUtils.TEXT_DIM, true);
		}
	}
}
