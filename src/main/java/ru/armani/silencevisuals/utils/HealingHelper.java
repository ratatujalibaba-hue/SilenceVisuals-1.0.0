package ru.armani.silencevisuals.utils;

import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import ru.armani.silencevisuals.module.Category;
import ru.armani.silencevisuals.module.Module;
import ru.armani.silencevisuals.module.setting.BooleanSetting;
import ru.armani.silencevisuals.module.setting.NumberSetting;

/** Auto heal with golden apples or soups, prioritising the strongest item available. */
public class HealingHelper extends Module {
	private final NumberSetting health = add(new NumberSetting("Health", 12.0, 1.0, 19.0, 0.5));
	private final BooleanSetting gapples = add(new BooleanSetting("Golden Apples", true));
	private final BooleanSetting soups = add(new BooleanSetting("Soups", true));
	private final BooleanSetting restoreSlot = add(new BooleanSetting("Restore Slot", true));

	private int previousSlot = -1;
	private boolean healing;

	public HealingHelper() {
		super("Healing Helper", "Авто-хил супами или золотыми яблоками", Category.UTILITIES);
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
		if (player().getHealth() > health.get()) {
			stop();
			return;
		}
		int slot = findHealItem();
		if (slot < 0) {
			stop();
			return;
		}
		if (!healing) {
			previousSlot = player().getInventory().selectedSlot;
			healing = true;
		}
		player().getInventory().selectedSlot = slot;
		mc.interactionManager.interactItem(player(), Hand.MAIN_HAND);
		mc.options.useKey.setPressed(true);
	}

	private void stop() {
		if (!healing) {
			return;
		}
		healing = false;
		mc.options.useKey.setPressed(false);
		if (restoreSlot.get() && previousSlot >= 0 && mc.player != null) {
			mc.player.getInventory().selectedSlot = previousSlot;
		}
		previousSlot = -1;
	}

	private int findHealItem() {
		int fallback = -1;
		for (int slot = 0; slot < 9; slot++) {
			ItemStack stack = player().getInventory().getStack(slot);
			if (gapples.get() && (stack.isOf(Items.ENCHANTED_GOLDEN_APPLE) || stack.isOf(Items.GOLDEN_APPLE))) {
				return slot;
			}
			if (soups.get() && (stack.isOf(Items.MUSHROOM_STEW) || stack.isOf(Items.RABBIT_STEW)
					|| stack.isOf(Items.BEETROOT_SOUP) || stack.isOf(Items.SUSPICIOUS_STEW))) {
				fallback = slot;
			}
		}
		return fallback;
	}
}
