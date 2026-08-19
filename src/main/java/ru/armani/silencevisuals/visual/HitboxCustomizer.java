package ru.armani.silencevisuals.visual;

import ru.armani.silencevisuals.module.Category;
import ru.armani.silencevisuals.module.Module;
import ru.armani.silencevisuals.module.setting.BooleanSetting;
import ru.armani.silencevisuals.module.setting.ColorSetting;
import ru.armani.silencevisuals.module.setting.NumberSetting;
import ru.armani.silencevisuals.utils.ColorUtils;

/** Draws lime hitboxes around entities in the world. */
public class HitboxCustomizer extends Module {
	private final BooleanSetting players = add(new BooleanSetting("Players", true));
	private final BooleanSetting mobs = add(new BooleanSetting("Mobs", false));
	private final BooleanSetting items = add(new BooleanSetting("Items", false));
	private final BooleanSetting filled = add(new BooleanSetting("Filled", false));
	private final NumberSetting expand = add(new NumberSetting("Expand", 0.05, 0.0, 0.5, 0.01));
	private final NumberSetting range = add(new NumberSetting("Range", 48.0, 8.0, 128.0, 1.0));
	private final ColorSetting color = add(new ColorSetting("Color", ColorUtils.ACCENT));

	public HitboxCustomizer() {
		super("Hitbox Customizer", "Лаймовые хитбоксы сущностей", Category.VISUALS);
	}

	public boolean showPlayers() {
		return players.get();
	}

	public boolean showMobs() {
		return mobs.get();
	}

	public boolean showItems() {
		return items.get();
	}

	public boolean isFilled() {
		return filled.get();
	}

	public double getExpand() {
		return expand.get();
	}

	public double getRange() {
		return range.get();
	}

	public int getColor() {
		return color.get();
	}
}
