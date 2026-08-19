package ru.armani.silencevisuals.utils;

import net.minecraft.client.MinecraftClient;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.SlotActionType;

/** Small helpers around inventory slots shared by the utility modules. */
public final class InventoryHelper {
	private InventoryHelper() {
	}

	/** Converts an inventory index (0..40) into a player screen slot id. */
	public static int toScreenSlot(int inventorySlot) {
		if (inventorySlot < 9) {
			return 36 + inventorySlot;
		}
		if (inventorySlot < 36) {
			return inventorySlot;
		}
		return switch (inventorySlot) {
			case 36 -> 8;
			case 37 -> 7;
			case 38 -> 6;
			case 39 -> 5;
			default -> 45;
		};
	}

	public static void click(int screenSlot, int button, SlotActionType action) {
		MinecraftClient mc = MinecraftClient.getInstance();
		if (mc.player == null || mc.interactionManager == null) {
			return;
		}
		mc.interactionManager.clickSlot(mc.player.currentScreenHandler.syncId, screenSlot, button, action, mc.player);
	}

	/** Protection value of an armor piece, used to pick the best available gear. */
	public static double getArmorScore(ItemStack stack) {
		if (stack.isEmpty()) {
			return -1.0;
		}
		AttributeModifiersComponent modifiers = stack.getOrDefault(DataComponentTypes.ATTRIBUTE_MODIFIERS,
				AttributeModifiersComponent.DEFAULT);
		double score = 0.0;
		for (AttributeModifiersComponent.Entry entry : modifiers.modifiers()) {
			if (entry.attribute().equals(EntityAttributes.ARMOR)) {
				score += entry.modifier().value() * 2.0;
			} else if (entry.attribute().equals(EntityAttributes.ARMOR_TOUGHNESS)) {
				score += entry.modifier().value();
			}
		}
		if (stack.isDamageable()) {
			// Prefer pieces that are not about to break.
			double durability = 1.0 - (double) stack.getDamage() / stack.getMaxDamage();
			score += durability * 0.5;
		}
		return score;
	}

	public static EquipmentSlot getEquipmentSlot(ItemStack stack) {
		var equippable = stack.get(DataComponentTypes.EQUIPPABLE);
		return equippable == null ? null : equippable.slot();
	}

	public static int armorSlotIndex(EquipmentSlot slot) {
		return switch (slot) {
			case HEAD -> 39;
			case CHEST -> 38;
			case LEGS -> 37;
			case FEET -> 36;
			default -> -1;
		};
	}

	public static boolean isInventoryOpen() {
		MinecraftClient mc = MinecraftClient.getInstance();
		return mc.currentScreen instanceof net.minecraft.client.gui.screen.ingame.InventoryScreen;
	}
}
