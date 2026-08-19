package ru.armani.silencevisuals.utils;

import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;
import ru.armani.silencevisuals.module.Category;
import ru.armani.silencevisuals.module.Module;
import ru.armani.silencevisuals.module.setting.BooleanSetting;

/**
 * Swaps the chestplate for elytra and back. The module works as an action: enabling it performs
 * the swap and immediately turns itself off, so it can be bound to a single key.
 */
public class ElytraSwap extends Module {
	private final BooleanSetting notify = add(new BooleanSetting("Notify", true));

	public ElytraSwap() {
		super("Elytra Swap", "Быстрая смена нагрудника на элитры", Category.UTILITIES);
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
		ItemStack chest = player().getEquippedStack(EquipmentSlot.CHEST);
		boolean wearingElytra = chest.isOf(Items.ELYTRA);

		int target = -1;
		for (int index = 0; index < 36; index++) {
			ItemStack stack = player().getInventory().getStack(index);
			if (stack.isEmpty()) {
				continue;
			}
			boolean matches = wearingElytra
					? InventoryHelper.getEquipmentSlot(stack) == EquipmentSlot.CHEST && !stack.isOf(Items.ELYTRA)
					: stack.isOf(Items.ELYTRA);
			if (matches) {
				target = index;
				break;
			}
		}
		if (target < 0) {
			if (notify.get()) {
				ChatUtils.send("Elytra Swap: нечего надеть");
			}
			return;
		}

		InventoryHelper.click(InventoryHelper.toScreenSlot(target), 0, SlotActionType.PICKUP);
		InventoryHelper.click(InventoryHelper.armorSlotIndex(EquipmentSlot.CHEST), 0, SlotActionType.PICKUP);
		InventoryHelper.click(InventoryHelper.toScreenSlot(target), 0, SlotActionType.PICKUP);
	}
}
