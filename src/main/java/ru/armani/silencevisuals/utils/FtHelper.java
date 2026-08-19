package ru.armani.silencevisuals.utils;

import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import ru.armani.silencevisuals.module.Category;
import ru.armani.silencevisuals.module.Module;
import ru.armani.silencevisuals.module.setting.BooleanSetting;
import ru.armani.silencevisuals.module.setting.NumberSetting;

/** Instant cast of throwables (pearls, snowballs, potions) while the use key is held. */
public class FtHelper extends Module {
	private final NumberSetting throwsPerTick = add(new NumberSetting("Throws Per Tick", 1.0, 1.0, 5.0, 1.0));
	private final BooleanSetting pearls = add(new BooleanSetting("Ender Pearls", true));
	private final BooleanSetting potions = add(new BooleanSetting("Potions", true));
	private final BooleanSetting snowballs = add(new BooleanSetting("Snowballs", true));

	public FtHelper() {
		super("FT Helper", "Мгновенный прокаст предметов", Category.UTILITIES);
	}

	@Override
	public void onTick() {
		if (!inGame() || mc.interactionManager == null || !mc.options.useKey.isPressed()) {
			return;
		}
		Hand hand = isThrowable(Hand.MAIN_HAND) ? Hand.MAIN_HAND : isThrowable(Hand.OFF_HAND) ? Hand.OFF_HAND : null;
		if (hand == null) {
			return;
		}
		for (int i = 0; i < throwsPerTick.getInt(); i++) {
			mc.interactionManager.interactItem(player(), hand);
		}
	}

	private boolean isThrowable(Hand hand) {
		var stack = player().getStackInHand(hand);
		if (pearls.get() && stack.isOf(Items.ENDER_PEARL)) {
			return true;
		}
		if (potions.get() && (stack.isOf(Items.SPLASH_POTION) || stack.isOf(Items.LINGERING_POTION))) {
			return true;
		}
		return snowballs.get() && (stack.isOf(Items.SNOWBALL) || stack.isOf(Items.EGG));
	}
}
