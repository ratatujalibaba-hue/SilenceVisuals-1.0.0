package ru.armani.silencevisuals.visual;

import ru.armani.silencevisuals.module.Category;
import ru.armani.silencevisuals.module.Module;
import ru.armani.silencevisuals.module.setting.BooleanSetting;

/** Removes the water/lava/powder snow overlay drawn on the screen while submerged. */
public class NoFluid extends Module {
	private final BooleanSetting water = add(new BooleanSetting("Water", true));
	private final BooleanSetting lava = add(new BooleanSetting("Lava", true));
	private final BooleanSetting powderSnow = add(new BooleanSetting("Powder Snow", true));
	private final BooleanSetting fireOverlay = add(new BooleanSetting("Fire", false));

	public NoFluid() {
		super("No Fluid", "Убирает текстуру воды и лавы на экране", Category.VISUALS);
	}

	public boolean hidesWater() {
		return water.get();
	}

	public boolean hidesLava() {
		return lava.get();
	}

	public boolean hidesPowderSnow() {
		return powderSnow.get();
	}

	public boolean hidesFire() {
		return fireOverlay.get();
	}
}
