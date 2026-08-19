package ru.armani.silencevisuals.visual;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundEvents;
import ru.armani.silencevisuals.module.Category;
import ru.armani.silencevisuals.module.Module;
import ru.armani.silencevisuals.module.setting.BooleanSetting;
import ru.armani.silencevisuals.module.setting.ModeSetting;
import ru.armani.silencevisuals.module.setting.NumberSetting;

import java.util.HashSet;
import java.util.Set;

/** Lightning or particle burst when a target the player was fighting dies. */
public class KillEffect extends Module {
	private final ModeSetting effect = add(new ModeSetting("Effect", "Lightning", "Lightning", "Explosion", "Souls",
			"Firework"));
	private final NumberSetting count = add(new NumberSetting("Count", 24.0, 1.0, 80.0, 1.0));
	private final BooleanSetting sound = add(new BooleanSetting("Sound", true));

	private final Set<Integer> handled = new HashSet<>();

	public KillEffect() {
		super("Kill Effect", "Эффект при убийстве цели", Category.VISUALS);
	}

	@Override
	public void onDisable() {
		handled.clear();
	}

	@Override
	public void onTick() {
		if (!inGame()) {
			return;
		}
		for (Entity entity : world().getEntities()) {
			if (!(entity instanceof LivingEntity living) || living == player()) {
				continue;
			}
			if (living.isAlive() || !handled.add(living.getId())) {
				continue;
			}
			if (living.distanceTo(player()) > 32.0f) {
				continue;
			}
			play(living);
		}
		handled.removeIf(id -> world().getEntityById(id) == null);
	}

	private void play(LivingEntity target) {
		var particle = switch (effect.get()) {
			case "Explosion" -> ParticleTypes.EXPLOSION;
			case "Souls" -> ParticleTypes.SOUL;
			case "Firework" -> ParticleTypes.FIREWORK;
			default -> ParticleTypes.ELECTRIC_SPARK;
		};
		for (int i = 0; i < count.getInt(); i++) {
			world().addParticle(particle,
					target.getX() + (world().random.nextDouble() - 0.5),
					target.getY() + world().random.nextDouble() * target.getHeight(),
					target.getZ() + (world().random.nextDouble() - 0.5),
					0.0, 0.05, 0.0);
		}
		if (sound.get() && player() != null) {
			player().playSound(effect.is("Lightning") ? SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER
					: SoundEvents.ENTITY_GENERIC_EXPLODE.value(), 0.6f, 1.6f);
		}
	}
}
