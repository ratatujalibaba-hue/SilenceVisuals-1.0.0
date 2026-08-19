package ru.armani.silencevisuals.visual;

import ru.armani.silencevisuals.module.Category;
import ru.armani.silencevisuals.module.Module;
import ru.armani.silencevisuals.module.setting.BooleanSetting;
import ru.armani.silencevisuals.module.setting.ColorSetting;
import ru.armani.silencevisuals.module.setting.NumberSetting;
import ru.armani.silencevisuals.utils.ColorUtils;

/** Soft lime glow volume around players and entities. */
public class BodyGlow extends Module {
	private final BooleanSetting players = add(new BooleanSetting("Players", true));
	private final BooleanSetting mobs = add(new BooleanSetting("Mobs", false));
	private final BooleanSetting self = add(new BooleanSetting("Self", false));
	private final NumberSetting opacity = add(new NumberSetting("Opacity", 40.0, 5.0, 160.0, 1.0));
	private final NumberSetting range = add(new NumberSetting("Range", 48.0, 8.0, 128.0, 1.0));
	private final ColorSetting color = add(new ColorSetting("Color", ColorUtils.ACCENT));

	public BodyGlow() {
		super("Body Glow", "Лаймовая подсветка игроков и энтити", Category.VISUALS);
	}

	public boolean showPlayers() {
		return players.get();
	}

	public boolean showMobs() {
		return mobs.get();
	}

	public boolean showSelf() {
		return self.get();
	}

	public double getRange() {
		return range.get();
	}

	public int getColor() {
		return ColorUtils.withAlpha(color.get(), opacity.getInt());
	}
}
