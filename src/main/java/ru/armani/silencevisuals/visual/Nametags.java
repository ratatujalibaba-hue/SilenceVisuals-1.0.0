package ru.armani.silencevisuals.visual;

import ru.armani.silencevisuals.module.Category;
import ru.armani.silencevisuals.module.Module;
import ru.armani.silencevisuals.module.setting.BooleanSetting;
import ru.armani.silencevisuals.module.setting.ColorSetting;
import ru.armani.silencevisuals.module.setting.NumberSetting;
import ru.armani.silencevisuals.utils.ColorUtils;

/** Sci-Fi styled player nametags with health, distance and a lime background. */
public class Nametags extends Module {
	private final NumberSetting scale = add(new NumberSetting("Scale", 1.2, 0.5, 3.0, 0.05));
	private final BooleanSetting health = add(new BooleanSetting("Health", true));
	private final BooleanSetting distance = add(new BooleanSetting("Distance", true));
	private final BooleanSetting ping = add(new BooleanSetting("Ping", true));
	private final BooleanSetting background = add(new BooleanSetting("Background", true));
	private final BooleanSetting throughWalls = add(new BooleanSetting("Through Walls", false));
	private final ColorSetting color = add(new ColorSetting("Color", ColorUtils.ACCENT));

	public Nametags() {
		super("Names", "Sci-Fi никнеймы игроков", Category.VISUALS);
	}

	public float getScale() {
		return scale.getFloat();
	}

	public boolean showHealth() {
		return health.get();
	}

	public boolean showDistance() {
		return distance.get();
	}

	public boolean showPing() {
		return ping.get();
	}

	public boolean hasBackground() {
		return background.get();
	}

	public boolean isThroughWalls() {
		return throughWalls.get();
	}

	public int getColor() {
		return color.get();
	}
}
