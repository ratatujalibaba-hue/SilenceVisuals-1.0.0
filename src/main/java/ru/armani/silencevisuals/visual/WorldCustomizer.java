package ru.armani.silencevisuals.visual;

import ru.armani.silencevisuals.module.Category;
import ru.armani.silencevisuals.module.Module;
import ru.armani.silencevisuals.module.setting.BooleanSetting;
import ru.armani.silencevisuals.module.setting.ColorSetting;
import ru.armani.silencevisuals.module.setting.NumberSetting;
import ru.armani.silencevisuals.utils.ColorUtils;

/** Sky, fog and grass/foliage recoloring. Read by the world render mixins. */
public class WorldCustomizer extends Module {
	private final BooleanSetting customSky = add(new BooleanSetting("Custom Sky", true));
	private final ColorSetting skyColor = add(new ColorSetting("Sky Color", 0xFF101410));
	private final BooleanSetting customFog = add(new BooleanSetting("Custom Fog", true));
	private final ColorSetting fogColor = add(new ColorSetting("Fog Color", 0xFF16200F));
	private final NumberSetting fogDistance = add(new NumberSetting("Fog Distance", 1.0, 0.1, 4.0, 0.05));
	private final BooleanSetting customFoliage = add(new BooleanSetting("Custom Foliage", false));
	private final ColorSetting foliageColor = add(new ColorSetting("Foliage Color", ColorUtils.ACCENT_DARK));

	public WorldCustomizer() {
		super("World Customizer", "Цвет неба, тумана и биомов", Category.VISUALS);
	}

	public boolean isCustomSky() {
		return customSky.get();
	}

	public int getSkyColor() {
		return skyColor.get();
	}

	public boolean isCustomFog() {
		return customFog.get();
	}

	public int getFogColor() {
		return fogColor.get();
	}

	public float getFogDistance() {
		return fogDistance.getFloat();
	}

	public boolean isCustomFoliage() {
		return customFoliage.get();
	}

	public int getFoliageColor() {
		return foliageColor.get();
	}
}
