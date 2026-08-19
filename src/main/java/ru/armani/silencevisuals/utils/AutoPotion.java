package ru.armani.silencevisuals.utils;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import ru.armani.silencevisuals.module.Category;
import ru.armani.silencevisuals.module.Module;
import ru.armani.silencevisuals.module.setting.BooleanSetting;
import ru.armani.silencevisuals.module.setting.NumberSetting;

/** Throws a splash healing potion at the player's feet when health drops. */
public class AutoPotion extends Module {
	private final NumberSetting health = add(new NumberSetting("Health", 9.0, 1.0, 19.0, 0.5));
	private final NumberSetting delay = add(new NumberSetting("Delay", 20.0, 2.0, 60.0, 1.0));
	private final BooleanSetting lookDown = add(new BooleanSetting("Look Down", true));
	private final BooleanSetting restoreSlot = add(new BooleanSetting("Restore Slot", true));

	private int cooldown;

	public AutoPotion() {
		super("Auto Potion", "Авто-бросок лечебных зелий при просадке ХП", Category.UTILITIES);
	}

	@Override
	public void onTick() {
		if (!inGame() || mc.interactionManager == null) {
			return;
		}
		if (cooldown-- > 0 || player().getHealth() > health.get()) {
			return;
		}
		int slot = findHealingPotion();
		if (slot < 0) {
			return;
		}
		int previousSlot = player().getInventory().selectedSlot;
		float previousPitch = player().getPitch();

		player().getInventory().selectedSlot = slot;
		if (lookDown.get()) {
			player().setPitch(90.0f);
		}
		mc.interactionManager.interactItem(player(), Hand.MAIN_HAND);
		if (lookDown.get()) {
			player().setPitch(previousPitch);
		}
		if (restoreSlot.get()) {
			player().getInventory().selectedSlot = previousSlot;
		}
		cooldown = delay.getInt();
	}

	private int findHealingPotion() {
		for (int slot = 0; slot < 9; slot++) {
			ItemStack stack = player().getInventory().getStack(slot);
			if (!stack.isOf(Items.SPLASH_POTION) && !stack.isOf(Items.LINGERING_POTION)) {
				continue;
			}
			var contents = stack.get(DataComponentTypes.POTION_CONTENTS);
			if (contents == null) {
				continue;
			}
			for (var effect : contents.getEffects()) {
				if (effect.getEffectType() == StatusEffects.INSTANT_HEALTH
						|| effect.getEffectType() == StatusEffects.REGENERATION) {
					return slot;
				}
			}
		}
		return -1;
	}
}
