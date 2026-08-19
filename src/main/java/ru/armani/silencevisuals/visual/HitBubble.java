package ru.armani.silencevisuals.visual;

import net.minecraft.entity.Entity;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import ru.armani.silencevisuals.module.Category;
import ru.armani.silencevisuals.module.Module;
import ru.armani.silencevisuals.module.setting.ModeSetting;
import ru.armani.silencevisuals.module.setting.NumberSetting;

/** Particle burst spawned on the target when a hit lands. */
public class HitBubble extends Module {
	private final ModeSetting particle = add(new ModeSetting("Particle", "Bubble", "Bubble", "Crit", "Enchant",
			"Electric", "Splash"));
	private final NumberSetting count = add(new NumberSetting("Count", 12.0, 1.0, 60.0, 1.0));
	private final NumberSetting spread = add(new NumberSetting("Spread", 0.4, 0.05, 1.5, 0.05));
	private final NumberSetting speed = add(new NumberSetting("Speed", 0.1, 0.0, 1.0, 0.01));

	public HitBubble() {
		super("Hit Bubble", "Пузыри и брызги частиц при ударе", Category.VISUALS);
	}

	public void onAttack(Entity target) {
		if (!isEnabled() || mc.world == null) {
			return;
		}
		ParticleEffect effect = switch (particle.get()) {
			case "Crit" -> ParticleTypes.CRIT;
			case "Enchant" -> ParticleTypes.ENCHANT;
			case "Electric" -> ParticleTypes.ELECTRIC_SPARK;
			case "Splash" -> ParticleTypes.SPLASH;
			default -> ParticleTypes.BUBBLE_POP;
		};
		double spreadValue = spread.get();
		for (int i = 0; i < count.getInt(); i++) {
			double x = target.getX() + (mc.world.random.nextDouble() - 0.5) * spreadValue * 2.0;
			double y = target.getY() + target.getHeight() * 0.6 + (mc.world.random.nextDouble() - 0.5) * spreadValue;
			double z = target.getZ() + (mc.world.random.nextDouble() - 0.5) * spreadValue * 2.0;
			double velocity = speed.get();
			mc.world.addParticle(effect, x, y, z,
					(mc.world.random.nextDouble() - 0.5) * velocity,
					mc.world.random.nextDouble() * velocity,
					(mc.world.random.nextDouble() - 0.5) * velocity);
		}
	}
}
