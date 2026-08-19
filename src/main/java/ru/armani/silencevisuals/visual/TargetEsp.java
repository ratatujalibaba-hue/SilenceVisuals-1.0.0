package ru.armani.silencevisuals.visual;

import ru.armani.silencevisuals.module.Category;
import ru.armani.silencevisuals.module.Module;
import ru.armani.silencevisuals.module.setting.ColorSetting;
import ru.armani.silencevisuals.module.setting.ModeSetting;
import ru.armani.silencevisuals.module.setting.NumberSetting;
import ru.armani.silencevisuals.utils.ColorUtils;

/** Marker under the entity that is currently being attacked. */
public class TargetEsp extends Module {
	private final ModeSetting mode = add(new ModeSetting("Mode", "Circle", "Circle", "Box", "Both"));
	private final NumberSetting radius = add(new NumberSetting("Radius", 0.7, 0.2, 2.0, 0.05));
	private final NumberSetting spinSpeed = add(new NumberSetting("Spin Speed", 1.0, 0.0, 5.0, 0.1));
	private final ColorSetting color = add(new ColorSetting("Color", ColorUtils.ACCENT));

	public TargetEsp() {
		super("Target ESP", "Маркер под текущей целью", Category.VISUALS);
	}

	public boolean drawCircle() {
		return !mode.is("Box");
	}

	public boolean drawBox() {
		return !mode.is("Circle");
	}

	public double getRadius() {
		return radius.get();
	}

	public double getSpinSpeed() {
		return spinSpeed.get();
	}

	public int getColor() {
		return color.get();
	}
}
