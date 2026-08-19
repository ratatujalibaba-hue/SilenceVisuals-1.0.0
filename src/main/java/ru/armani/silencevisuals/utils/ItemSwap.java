package ru.armani.silencevisuals.utils;

import net.minecraft.screen.slot.SlotActionType;
import ru.armani.silencevisuals.module.Category;
import ru.armani.silencevisuals.module.Module;
import ru.armani.silencevisuals.module.setting.BooleanSetting;
import ru.armani.silencevisuals.module.setting.NumberSetting;

/** Swaps two hotbar slots with a single keypress, useful for sword/pearl macros. */
public class ItemSwap extends Module {
	private final NumberSetting firstSlot = add(new NumberSetting("First Slot", 1.0, 1.0, 9.0, 1.0));
	private final NumberSetting secondSlot = add(new NumberSetting("Second Slot", 2.0, 1.0, 9.0, 1.0));
	private final BooleanSetting selectAfterSwap = add(new BooleanSetting("Select After Swap", true));

	public ItemSwap() {
		super("Item Swap", "Макросы на свап вещей в руках", Category.UTILITIES);
	}

	@Override
	public void onEnable() {
		swap();
		setEnabled(false);
	}

	private void swap() {
		if (!inGame() || mc.interactionManager == null) {
			return;
		}
		int first = firstSlot.getInt() - 1;
		int second = secondSlot.getInt() - 1;
		if (first == second) {
			return;
		}
		InventoryHelper.click(InventoryHelper.toScreenSlot(first), second, SlotActionType.SWAP);
		if (selectAfterSwap.get()) {
			player().getInventory().selectedSlot = first;
		}
	}
}
