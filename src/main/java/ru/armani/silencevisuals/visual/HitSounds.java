package ru.armani.silencevisuals.visual;

import net.minecraft.entity.Entity;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import ru.armani.silencevisuals.module.Category;
import ru.armani.silencevisuals.module.Module;
import ru.armani.silencevisuals.module.setting.BooleanSetting;
import ru.armani.silencevisuals.module.setting.ModeSetting;
import ru.armani.silencevisuals.module.setting.NumberSetting;

/** Custom feedback sound on a successful hit, with optional pitch ramp on combos. */
public class HitSounds extends Module {
	private static final long COMBO_WINDOW_MS = 1200L;

	private final ModeSetting sound = add(new ModeSetting("Sound", "Bell", "Bell", "Click", "Note", "Anvil", "Player"));
	private final NumberSetting volume = add(new NumberSetting("Volume", 0.6, 0.05, 2.0, 0.05));
	private final NumberSetting pitch = add(new NumberSetting("Pitch", 1.4, 0.5, 2.0, 0.05));
	private final BooleanSetting comboPitch = add(new BooleanSetting("Combo Pitch", true));

	private int combo;
	private long lastHit;

	public HitSounds() {
		super("Hit Sounds", "Кастомные звуки при успешном ударе", Category.VISUALS);
	}

	public void onAttack(Entity target) {
		if (!isEnabled() || mc.player == null) {
			return;
		}
		long now = System.currentTimeMillis();
		combo = now - lastHit < COMBO_WINDOW_MS ? combo + 1 : 0;
		lastHit = now;

		SoundEvent event = switch (sound.get()) {
			case "Click" -> SoundEvents.UI_BUTTON_CLICK.value();
			case "Note" -> SoundEvents.BLOCK_NOTE_BLOCK_PLING.value();
			case "Anvil" -> SoundEvents.BLOCK_ANVIL_LAND;
			case "Player" -> SoundEvents.ENTITY_PLAYER_ATTACK_STRONG;
			default -> SoundEvents.BLOCK_NOTE_BLOCK_BELL.value();
		};
		float finalPitch = pitch.getFloat() + (comboPitch.get() ? Math.min(combo, 8) * 0.06f : 0.0f);
		mc.player.playSound(event, volume.getFloat(), Math.min(2.0f, finalPitch));
	}
}
