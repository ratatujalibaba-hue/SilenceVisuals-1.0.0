package ru.armani.silencevisuals.visual;

import ru.armani.silencevisuals.module.Category;
import ru.armani.silencevisuals.module.Module;
import ru.armani.silencevisuals.module.setting.BooleanSetting;
import ru.armani.silencevisuals.module.setting.NumberSetting;

/** Scales and multiplies vanilla particles. Read by ParticleManagerMixin. */
public class Particles extends Module {
	private final NumberSetting multiplier = add(new NumberSetting("Multiplier", 2.0, 1.0, 8.0, 1.0));
	private final NumberSetting scale = add(new NumberSetting("Scale", 1.5, 0.2, 4.0, 0.1));
	private final BooleanSetting critsOnly = add(new BooleanSetting("Combat Only", true));

	public Particles() {
		super("Particles", "Кастомизация стандартных частиц", Category.VISUALS);
	}

	public int getMultiplier() {
		return multiplier.getInt();
	}

	public float getScale() {
		return scale.getFloat();
	}

	public boolean isCombatOnly() {
		return critsOnly.get();
	}
}
