package ru.armani.silencevisuals.utils;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import ru.armani.silencevisuals.module.Category;
import ru.armani.silencevisuals.module.Module;
import ru.armani.silencevisuals.module.setting.BooleanSetting;
import ru.armani.silencevisuals.module.setting.NumberSetting;

/** Eats the best food from the hotbar when hunger or health drops. */
public class AutoEat extends Module {
	private final NumberSetting hungerThreshold = add(new NumberSetting("Hunger", 16.0, 1.0, 20.0, 1.0));
	private final NumberSetting healthThreshold = add(new NumberSetting("Health", 12.0, 1.0, 20.0, 0.5));
	private final BooleanSetting restoreSlot = add(new BooleanSetting("Restore Slot", true));

	private int previousSlot = -1;
	private boolean eating;

	public AutoEat() {
		super("Auto Eat", "Автоматическое поедание пищи из хотбара", Category.UTILITIES);
	}

	@Override
	public void onDisable() {
		stop();
	}

	@Override
	public void onTick() {
		if (!inGame() || mc.interactionManager == null) {
			return;
		}
		var player = player();
		boolean needsFood = player.getHungerManager().getFoodLevel() <= hungerThreshold.getInt()
				|| player.getHealth() <= healthThreshold.get();
		if (!needsFood) {
			stop();
			return;
		}
		int slot = findFoodSlot();
		if (slot < 0) {
			stop();
			return;
		}
		if (!eating) {
			previousSlot = player.getInventory().selectedSlot;
			eating = true;
		}
		player.getInventory().selectedSlot = slot;
		mc.interactionManager.interactItem(player, Hand.MAIN_HAND);
		mc.options.useKey.setPressed(true);
	}

	private void stop() {
		if (!eating) {
			return;
		}
		eating = false;
		mc.options.useKey.setPressed(false);
		if (restoreSlot.get() && previousSlot >= 0 && mc.player != null) {
			mc.player.getInventory().selectedSlot = previousSlot;
		}
		previousSlot = -1;
	}

	private int findFoodSlot() {
		int best = -1;
		float bestValue = 0.0f;
		for (int slot = 0; slot < 9; slot++) {
			ItemStack stack = player().getInventory().getStack(slot);
			var food = stack.get(DataComponentTypes.FOOD);
			if (food == null) {
				continue;
			}
			float value = food.nutrition() + food.saturation();
			if (value > bestValue) {
				bestValue = value;
				best = slot;
			}
		}
		return best;
	}
}
