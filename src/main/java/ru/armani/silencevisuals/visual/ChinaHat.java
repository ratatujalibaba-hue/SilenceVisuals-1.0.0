package ru.armani.silencevisuals.visual;

import ru.armani.silencevisuals.module.Category;
import ru.armani.silencevisuals.module.Module;
import ru.armani.silencevisuals.module.setting.BooleanSetting;
import ru.armani.silencevisuals.module.setting.ColorSetting;
import ru.armani.silencevisuals.module.setting.NumberSetting;
import ru.armani.silencevisuals.utils.ColorUtils;

/** Spinning cone above the player's head. */
public class ChinaHat extends Module {
	private final BooleanSetting self = add(new BooleanSetting("Self", true));
	private final BooleanSetting others = add(new BooleanSetting("Other Players", false));
	private final NumberSetting radius = add(new NumberSetting("Radius", 0.6, 0.2, 1.5, 0.05));
	private final NumberSetting height = add(new NumberSetting("Height", 0.3, 0.0, 1.5, 0.05));
	private final NumberSetting offset = add(new NumberSetting("Head Offset", 0.35, 0.0, 1.5, 0.05));
	private final NumberSetting spinSpeed = add(new NumberSetting("Spin Speed", 1.0, 0.0, 6.0, 0.1));
	private final ColorSetting color = add(new ColorSetting("Color", ColorUtils.withAlpha(ColorUtils.ACCENT, 200)));

	public ChinaHat() {
		super("China Hat", "Китайская шляпа на игроке", Category.VISUALS);
	}

	public boolean showSelf() {
		return self.get();
	}

	public boolean showOthers() {
		return others.get();
	}

	public double getRadius() {
		return radius.get();
	}

	public double getHeight() {
		return height.get();
	}

	public double getOffset() {
		return offset.get();
	}

	public double getSpinSpeed() {
		return spinSpeed.get();
	}

	public int getColor() {
		return color.get();
	}
}
