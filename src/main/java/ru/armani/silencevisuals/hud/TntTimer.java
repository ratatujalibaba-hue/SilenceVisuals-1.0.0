package ru.armani.silencevisuals.hud;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.TntEntity;
import ru.armani.silencevisuals.module.HudModule;
import ru.armani.silencevisuals.module.setting.BooleanSetting;
import ru.armani.silencevisuals.module.setting.ColorSetting;
import ru.armani.silencevisuals.module.setting.NumberSetting;
import ru.armani.silencevisuals.utils.ColorUtils;
import ru.armani.silencevisuals.utils.RenderUtils;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Lists nearby primed TNT with the remaining fuse time. */
public class TntTimer extends HudModule {
	private final NumberSetting range = add(new NumberSetting("Range", 24.0, 4.0, 64.0, 1.0));
	private final BooleanSetting showDistance = add(new BooleanSetting("Distance", true));
	private final ColorSetting color = add(new ColorSetting("Color", ColorUtils.ACCENT));

	public TntTimer() {
		super("TNT Timer", "Таймер до взрыва динамита", 0.02, 0.32);
	}

	@Override
	public void render(DrawContext context, int x, int y, float tickDelta) {
		if (mc.world == null || mc.player == null) {
			return;
		}
		List<TntEntity> tnt = new ArrayList<>();
		for (Entity entity : mc.world.getEntities()) {
			if (entity instanceof TntEntity primed && primed.distanceTo(mc.player) <= range.get()) {
				tnt.add(primed);
			}
		}
		if (tnt.isEmpty()) {
			return;
		}
		tnt.sort(Comparator.comparingInt(TntEntity::getFuse));

		int row = 0;
		for (TntEntity primed : tnt) {
			float seconds = primed.getFuse() / 20.0f;
			float fraction = Math.min(1.0f, primed.getFuse() / 80.0f);
			String label = String.format("TNT %.2fs", seconds);
			if (showDistance.get()) {
				label += String.format("  %.0fm", primed.distanceTo(mc.player));
			}
			int lineY = y + row * 13;
			int tint = ColorUtils.mix(ColorUtils.RED, color.get(), fraction);
			context.drawText(RenderUtils.font(), label, x, lineY, tint, true);
			RenderUtils.bar(context, x, lineY + 9, 70, 2, fraction, 0x80151814, tint);
			row++;
			if (row >= 8) {
				break;
			}
		}
	}
}
