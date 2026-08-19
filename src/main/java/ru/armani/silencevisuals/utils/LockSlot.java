package ru.armani.silencevisuals.utils;

import ru.armani.silencevisuals.module.Category;
import ru.armani.silencevisuals.module.Module;
import ru.armani.silencevisuals.module.setting.BooleanSetting;

/** Blocks item drops from protected hotbar slots. Checked by ClientPlayerEntityMixin. */
public class LockSlot extends Module {
	private final BooleanSetting[] slots = new BooleanSetting[9];
	private final BooleanSetting notify = add(new BooleanSetting("Notify", true));

	public LockSlot() {
		super("Lock Slot", "Защита слотов от случайного выброса", Category.UTILITIES);
		for (int i = 0; i < slots.length; i++) {
			slots[i] = add(new BooleanSetting("Slot " + (i + 1), i == 0));
		}
	}

	public boolean isLocked(int hotbarSlot) {
		return isEnabled() && hotbarSlot >= 0 && hotbarSlot < slots.length && slots[hotbarSlot].get();
	}

	public boolean shouldNotify() {
		return notify.get();
	}
}
