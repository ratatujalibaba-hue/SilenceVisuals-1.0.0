package ru.armani.silencevisuals.utils;

import net.minecraft.client.gui.screen.DeathScreen;
import ru.armani.silencevisuals.module.Category;
import ru.armani.silencevisuals.module.Module;
import ru.armani.silencevisuals.module.setting.NumberSetting;

/** Instantly respawns after death. */
public class AutoRespawn extends Module {
	private final NumberSetting delay = add(new NumberSetting("Delay", 0.1, 0.0, 3.0, 0.05));

	private long deathTime;

	public AutoRespawn() {
		super("Auto Respawn", "Мгновенное возрождение после смерти", Category.UTILITIES);
	}

	@Override
	public void onTick() {
		if (mc.player == null) {
			return;
		}
		if (!(mc.currentScreen instanceof DeathScreen)) {
			deathTime = 0L;
			return;
		}
		if (deathTime == 0L) {
			deathTime = System.currentTimeMillis();
			return;
		}
		if (System.currentTimeMillis() - deathTime >= delay.get() * 1000.0) {
			mc.player.requestRespawn();
			mc.setScreen(null);
			deathTime = 0L;
		}
	}
}
