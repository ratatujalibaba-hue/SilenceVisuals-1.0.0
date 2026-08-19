package ru.armani.silencevisuals.utils;

import ru.armani.silencevisuals.module.Category;
import ru.armani.silencevisuals.module.Module;
import ru.armani.silencevisuals.module.setting.BooleanSetting;

/** Keeps the player sprinting whenever movement allows it. */
public class Sprint extends Module {
	private final BooleanSetting omni = add(new BooleanSetting("Omnidirectional", false));
	private final BooleanSetting keepWhileEating = add(new BooleanSetting("Keep While Eating", true));

	public Sprint() {
		super("Sprint", "Постоянный автоматический бег", Category.UTILITIES);
	}

	@Override
	public void onDisable() {
		if (mc.options != null) {
			mc.options.sprintKey.setPressed(false);
		}
	}

	@Override
	public void onTick() {
		if (!inGame()) {
			return;
		}
		var player = player();
		if (player.isSneaking() || player.horizontalCollision || player.getHungerManager().getFoodLevel() <= 6) {
			return;
		}
		if (player.isUsingItem() && !keepWhileEating.get()) {
			return;
		}
		boolean moving = omni.get()
				? player.input.getMovementInput().lengthSquared() > 0.0
				: player.input.getMovementInput().y > 0.0;
		if (moving) {
			player.setSprinting(true);
			mc.options.sprintKey.setPressed(true);
		}
	}
}
