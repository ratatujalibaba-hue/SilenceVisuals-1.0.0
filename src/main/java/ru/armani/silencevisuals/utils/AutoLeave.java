package ru.armani.silencevisuals.utils;

import net.minecraft.text.Text;
import ru.armani.silencevisuals.module.Category;
import ru.armani.silencevisuals.module.Module;
import ru.armani.silencevisuals.module.setting.BooleanSetting;
import ru.armani.silencevisuals.module.setting.NumberSetting;

/** Disconnects when health drops below a threshold. */
public class AutoLeave extends Module {
	private final NumberSetting health = add(new NumberSetting("Health", 6.0, 1.0, 19.0, 0.5));
	private final BooleanSetting onlyMultiplayer = add(new BooleanSetting("Multiplayer Only", true));

	public AutoLeave() {
		super("Auto Leave", "Авто-выход при низком здоровье", Category.UTILITIES);
	}

	@Override
	public void onTick() {
		if (!inGame() || mc.getNetworkHandler() == null) {
			return;
		}
		if (onlyMultiplayer.get() && mc.isInSingleplayer()) {
			return;
		}
		if (player().getHealth() > health.get() || player().isDead()) {
			return;
		}
		mc.getNetworkHandler().getConnection()
				.disconnect(Text.literal("[SilenceVisuals] Auto Leave: low health"));
	}
}
