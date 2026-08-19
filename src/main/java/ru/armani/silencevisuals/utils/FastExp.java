package ru.armani.silencevisuals.utils;

import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import ru.armani.silencevisuals.module.Category;
import ru.armani.silencevisuals.module.Module;
import ru.armani.silencevisuals.module.setting.NumberSetting;

/** Throws experience bottles as fast as the server allows while the use key is held. */
public class FastExp extends Module {
	private final NumberSetting perTick = add(new NumberSetting("Per Tick", 3.0, 1.0, 10.0, 1.0));

	public FastExp() {
		super("Fast Exp", "Быстрое выбрасывание пузырьков опыта", Category.UTILITIES);
	}

	@Override
	public void onTick() {
		if (!inGame() || mc.interactionManager == null || !mc.options.useKey.isPressed()) {
			return;
		}
		Hand hand = player().getMainHandStack().isOf(Items.EXPERIENCE_BOTTLE) ? Hand.MAIN_HAND
				: player().getOffHandStack().isOf(Items.EXPERIENCE_BOTTLE) ? Hand.OFF_HAND : null;
		if (hand == null) {
			return;
		}
		for (int i = 0; i < perTick.getInt(); i++) {
			mc.interactionManager.interactItem(player(), hand);
		}
	}
}
