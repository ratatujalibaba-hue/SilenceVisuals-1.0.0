package ru.armani.silencevisuals.visual;

import ru.armani.silencevisuals.module.Category;
import ru.armani.silencevisuals.module.Module;
import ru.armani.silencevisuals.module.setting.BooleanSetting;
import ru.armani.silencevisuals.module.setting.ColorSetting;
import ru.armani.silencevisuals.module.setting.NumberSetting;
import ru.armani.silencevisuals.utils.ColorUtils;

/** Replaces the vanilla block selection outline with a lime frame. */
public class BlockOverlay extends Module {
	private final BooleanSetting outline = add(new BooleanSetting("Outline", true));
	private final BooleanSetting fill = add(new BooleanSetting("Fill", true));
	private final NumberSetting fillOpacity = add(new NumberSetting("Fill Opacity", 40.0, 5.0, 160.0, 1.0));
	private final NumberSetting expand = add(new NumberSetting("Expand", 0.002, 0.0, 0.05, 0.001));
	private final ColorSetting color = add(new ColorSetting("Color", ColorUtils.ACCENT));

	public BlockOverlay() {
		super("Block Overlay", "Кастомная лаймовая рамка блоков", Category.VISUALS);
	}

	public boolean showOutline() {
		return outline.get();
	}

	public boolean showFill() {
		return fill.get();
	}

	public double getExpand() {
		return expand.get();
	}

	public int getOutlineColor() {
		return color.get();
	}

	public int getFillColor() {
		return ColorUtils.withAlpha(color.get(), fillOpacity.getInt());
	}
}
