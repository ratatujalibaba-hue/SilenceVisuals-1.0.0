package ru.armani.silencevisuals.utils;

import net.minecraft.client.sound.SoundInstance;
import net.minecraft.sound.SoundEvents;
import ru.armani.silencevisuals.module.Category;
import ru.armani.silencevisuals.module.Module;
import ru.armani.silencevisuals.module.setting.BooleanSetting;
import ru.armani.silencevisuals.module.setting.NumberSetting;

/** Mutes annoying sounds and rescales the rest. */
public class SoundController extends Module {
	private final BooleanSetting noPortal = add(new BooleanSetting("No Portal", true));
	private final BooleanSetting noExplosions = add(new BooleanSetting("No Explosions", false));
	private final BooleanSetting noWither = add(new BooleanSetting("No Wither", true));
	private final BooleanSetting noElytra = add(new BooleanSetting("No Elytra", false));
	private final NumberSetting volumeScale = add(new NumberSetting("Volume Scale", 1.0, 0.0, 2.0, 0.05));

	public SoundController() {
		super("Sound Controller", "Регулировка раздражающих звуков", Category.UTILITIES);
	}

	/** True when the sound must not be played at all. */
	public boolean shouldMute(SoundInstance instance) {
		if (!isEnabled() || instance == null) {
			return false;
		}
		var id = instance.getId();
		if (noPortal.get() && id.equals(SoundEvents.BLOCK_PORTAL_AMBIENT.id())) {
			return true;
		}
		if (noExplosions.get() && id.equals(SoundEvents.ENTITY_GENERIC_EXPLODE.value().id())) {
			return true;
		}
		if (noWither.get() && (id.equals(SoundEvents.ENTITY_WITHER_SPAWN.id())
				|| id.equals(SoundEvents.ENTITY_WITHER_DEATH.id()))) {
			return true;
		}
		return noElytra.get() && id.equals(SoundEvents.ITEM_ELYTRA_FLYING.id());
	}

	public float scaleVolume(float volume) {
		return isEnabled() ? volume * volumeScale.getFloat() : volume;
	}
}
