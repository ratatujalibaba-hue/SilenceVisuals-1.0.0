package ru.armani.silencevisuals.visual;

import ru.armani.silencevisuals.module.Category;
import ru.armani.silencevisuals.module.Module;
import ru.armani.silencevisuals.module.setting.BooleanSetting;
import ru.armani.silencevisuals.module.setting.ColorSetting;
import ru.armani.silencevisuals.module.setting.NumberSetting;
import ru.armani.silencevisuals.utils.ColorUtils;

/** Circle on the ground showing the player's reach. */
public class HitRange extends Module {
	private final NumberSetting range = add(new NumberSetting("Range", 3.0, 1.0, 6.0, 0.05));
	private final BooleanSetting followTerrain = add(new BooleanSetting("Follow Feet", true));
	private final NumberSetting lineWidth = add(new NumberSetting("Line Width", 2.0, 1.0, 6.0, 0.5));
	private final ColorSetting color = add(new ColorSetting("Color", ColorUtils.withAlpha(ColorUtils.ACCENT, 170)));

	public HitRange() {
		super("Hit Range", "Круг дистанции атаки", Category.VISUALS);
	}

	public double getRange() {
		return range.get();
	}

	public boolean followFeet() {
		return followTerrain.get();
	}

	public float getLineWidth() {
		return lineWidth.getFloat();
	}

	public int getColor() {
		return color.get();
	}
}
