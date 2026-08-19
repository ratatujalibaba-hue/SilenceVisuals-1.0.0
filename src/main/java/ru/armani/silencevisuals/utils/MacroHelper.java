package ru.armani.silencevisuals.utils;

import ru.armani.silencevisuals.module.Category;
import ru.armani.silencevisuals.module.Module;
import ru.armani.silencevisuals.module.setting.BooleanSetting;
import ru.armani.silencevisuals.module.setting.NumberSetting;

/** PvP macros: w-tap and s-tap assistance driven by the attack key. */
public class MacroHelper extends Module {
	private final BooleanSetting wTap = add(new BooleanSetting("W-Tap", true));
	private final BooleanSetting sTap = add(new BooleanSetting("S-Tap", false));
	private final NumberSetting tapTicks = add(new NumberSetting("Tap Ticks", 2.0, 1.0, 6.0, 1.0));

	private int tapTimer;
	private boolean attacking;

	public MacroHelper() {
		super("Macro Helper", "PvP макросы на клавиатуру", Category.UTILITIES);
	}

	@Override
	public void onDisable() {
		release();
	}

	@Override
	public void onTick() {
		if (!inGame()) {
			return;
		}
		boolean nowAttacking = mc.options.attackKey.isPressed();
		if (nowAttacking && !attacking && player().isSprinting()) {
			tapTimer = tapTicks.getInt();
		}
		attacking = nowAttacking;

		if (tapTimer > 0) {
			tapTimer--;
			if (wTap.get()) {
				mc.options.forwardKey.setPressed(false);
				player().setSprinting(false);
			}
			if (sTap.get()) {
				mc.options.backKey.setPressed(true);
			}
		} else {
			release();
		}
	}

	private void release() {
		if (mc.options == null) {
			return;
		}
		mc.options.backKey.setPressed(false);
	}
}
