package ru.armani.silencevisuals.utils;

import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import ru.armani.silencevisuals.module.Category;
import ru.armani.silencevisuals.module.Module;
import ru.armani.silencevisuals.module.setting.BooleanSetting;
import ru.armani.silencevisuals.module.setting.NumberSetting;

import java.util.HashMap;
import java.util.Map;

/** Logs picked up items into the chat. */
public class ItemPickupLogger extends Module {
	private final NumberSetting range = add(new NumberSetting("Range", 2.0, 0.5, 6.0, 0.5));
	private final BooleanSetting ignoreCommon = add(new BooleanSetting("Ignore Common", false));

	private final Map<Integer, ItemStack> tracked = new HashMap<>();

	public ItemPickupLogger() {
		super("Item Pickup Logger", "Логирование поднятых вещей в чат", Category.UTILITIES);
	}

	@Override
	public void onDisable() {
		tracked.clear();
	}

	@Override
	public void onTick() {
		if (!inGame()) {
			return;
		}
		Map<Integer, ItemStack> current = new HashMap<>();
		for (var entity : world().getEntities()) {
			if (entity instanceof ItemEntity item && item.distanceTo(player()) <= range.get() + 4.0) {
				current.put(item.getId(), item.getStack().copy());
			}
		}
		for (var entry : tracked.entrySet()) {
			if (current.containsKey(entry.getKey())) {
				continue;
			}
			var entity = world().getEntityById(entry.getKey());
			if (entity != null && entity.isAlive()) {
				continue;
			}
			ItemStack stack = entry.getValue();
			if (ignoreCommon.get() && stack.getCount() == 1 && !stack.isDamageable()) {
				continue;
			}
			ChatUtils.send("+ " + stack.getCount() + "x " + stack.getName().getString());
		}
		tracked.clear();
		tracked.putAll(current);
	}
}
