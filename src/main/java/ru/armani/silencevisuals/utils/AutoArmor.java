package ru.armani.silencevisuals.utils;

import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.SlotActionType;
import ru.armani.silencevisuals.module.Category;
import ru.armani.silencevisuals.module.Module;
import ru.armani.silencevisuals.module.setting.BooleanSetting;
import ru.armani.silencevisuals.module.setting.NumberSetting;

/** Equips the strongest armor found in the inventory. */
public class AutoArmor extends Module {
	private final NumberSetting delay = add(new NumberSetting("Delay", 4.0, 0.0, 20.0, 1.0));
	private final BooleanSetting inventoryOnly = add(new BooleanSetting("Inventory Open Only", false));
	private final BooleanSetting noMove = add(new BooleanSetting("Not While Moving", false));

	private int cooldown;

	public AutoArmor() {
		super("Auto Armor", "Автоматически надевает лучшую броню", Category.UTILITIES);
	}

	@Override
	public void onTick() {
		if (!inGame() || mc.interactionManager == null) {
			return;
		}
		if (inventoryOnly.get() && !InventoryHelper.isInventoryOpen()) {
			return;
		}
		if (noMove.get() && player().getVelocity().horizontalLengthSquared() > 0.0025) {
			return;
		}
		if (cooldown-- > 0) {
			return;
		}

		for (EquipmentSlot slot : new EquipmentSlot[] { EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS,
				EquipmentSlot.FEET }) {
			ItemStack equipped = player().getEquippedStack(slot);
			double equippedScore = InventoryHelper.getArmorScore(equipped);

			int bestSlot = -1;
			double bestScore = equippedScore;
			for (int index = 0; index < 36; index++) {
				ItemStack candidate = player().getInventory().getStack(index);
				if (candidate.isEmpty() || InventoryHelper.getEquipmentSlot(candidate) != slot) {
					continue;
				}
				double score = InventoryHelper.getArmorScore(candidate);
				if (score > bestScore) {
					bestScore = score;
					bestSlot = index;
				}
			}
			if (bestSlot < 0) {
				continue;
			}
			int armorScreenSlot = InventoryHelper.armorSlotIndex(slot);
			InventoryHelper.click(InventoryHelper.toScreenSlot(bestSlot), 0, SlotActionType.PICKUP);
			InventoryHelper.click(armorScreenSlot, 0, SlotActionType.PICKUP);
			if (!player().currentScreenHandler.getCursorStack().isEmpty()) {
				InventoryHelper.click(InventoryHelper.toScreenSlot(bestSlot), 0, SlotActionType.PICKUP);
			}
			cooldown = delay.getInt();
			return;
		}
	}
}
