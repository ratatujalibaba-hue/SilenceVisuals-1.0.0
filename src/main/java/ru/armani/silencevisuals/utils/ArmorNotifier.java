package ru.armani.silencevisuals.utils;

import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundEvents;
import ru.armani.silencevisuals.module.Category;
import ru.armani.silencevisuals.module.Module;
import ru.armani.silencevisuals.module.setting.BooleanSetting;
import ru.armani.silencevisuals.module.setting.NumberSetting;

import java.util.EnumMap;
import java.util.Map;

/** Warns when a worn armor piece is about to break. */
public class ArmorNotifier extends Module {
	private final NumberSetting threshold = add(new NumberSetting("Threshold", 15.0, 1.0, 90.0, 1.0));
	private final BooleanSetting sound = add(new BooleanSetting("Sound", true));

	private final Map<EquipmentSlot, Boolean> warned = new EnumMap<>(EquipmentSlot.class);

	public ArmorNotifier() {
		super("Armor Notifier", "Предупреждение о поломке брони", Category.UTILITIES);
	}

	@Override
	public void onDisable() {
		warned.clear();
	}

	@Override
	public void onTick() {
		if (!inGame()) {
			return;
		}
		for (EquipmentSlot slot : new EquipmentSlot[] { EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS,
				EquipmentSlot.FEET }) {
			ItemStack stack = player().getEquippedStack(slot);
			if (stack.isEmpty() || !stack.isDamageable()) {
				warned.put(slot, false);
				continue;
			}
			float percent = 100.0f * (stack.getMaxDamage() - stack.getDamage()) / stack.getMaxDamage();
			boolean critical = percent <= threshold.get();
			if (critical && !warned.getOrDefault(slot, false)) {
				ChatUtils.send(stack.getName().getString() + " — " + Math.round(percent) + "% прочности");
				if (sound.get()) {
					player().playSound(SoundEvents.BLOCK_ANVIL_LAND, 0.5f, 1.8f);
				}
			}
			warned.put(slot, critical);
		}
	}
}
