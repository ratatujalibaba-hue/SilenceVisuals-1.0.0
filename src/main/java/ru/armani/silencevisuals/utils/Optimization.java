package ru.armani.silencevisuals.utils;

import net.minecraft.particle.ParticlesMode;
import ru.armani.silencevisuals.module.Category;
import ru.armani.silencevisuals.module.Module;
import ru.armani.silencevisuals.module.setting.BooleanSetting;
import ru.armani.silencevisuals.module.setting.NumberSetting;

/** Cuts away invisible work: particles, entity shadows and distant entity rendering. */
public class Optimization extends Module {
	private final BooleanSetting cullParticles = add(new BooleanSetting("Cull Particles", true));
	private final BooleanSetting noShadows = add(new BooleanSetting("No Shadows", true));
	private final BooleanSetting entityCulling = add(new BooleanSetting("Entity Culling", true));
	private final NumberSetting entityDistance = add(new NumberSetting("Entity Distance", 64.0, 16.0, 128.0, 4.0));

	private ParticlesMode previousParticles;

	public Optimization() {
		super("Optimization", "Отключение невидимой работы для FPS", Category.UTILITIES);
	}

	@Override
	public void onEnable() {
		if (mc.options == null) {
			return;
		}
		previousParticles = mc.options.getParticles().getValue();
		if (cullParticles.get()) {
			mc.options.getParticles().setValue(ParticlesMode.DECREASED);
		}
	}

	@Override
	public void onDisable() {
		if (mc.options != null && previousParticles != null) {
			mc.options.getParticles().setValue(previousParticles);
		}
	}

	public boolean isNoShadows() {
		return isEnabled() && noShadows.get();
	}

	public boolean isEntityCulling() {
		return isEnabled() && entityCulling.get();
	}

	public double getEntityDistanceSq() {
		double distance = entityDistance.get();
		return distance * distance;
	}
}
