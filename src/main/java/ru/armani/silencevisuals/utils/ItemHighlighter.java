package ru.armani.silencevisuals.utils;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import ru.armani.silencevisuals.module.Category;
import ru.armani.silencevisuals.module.Module;
import ru.armani.silencevisuals.module.setting.BooleanSetting;
import ru.armani.silencevisuals.module.setting.ColorSetting;
import ru.armani.silencevisuals.module.setting.NumberSetting;

import java.util.ArrayList;
import java.util.List;

/** Highlights valuable dropped items on the ground. */
public class ItemHighlighter extends Module {
	private final NumberSetting range = add(new NumberSetting("Range", 24.0, 4.0, 64.0, 1.0));
	private final BooleanSetting onlyValuable = add(new BooleanSetting("Only Valuable", true));
	private final BooleanSetting enchanted = add(new BooleanSetting("Enchanted", true));
	private final ColorSetting color = add(new ColorSetting("Color", ColorUtils.ACCENT));

	public ItemHighlighter() {
		super("Item Highlighter", "Подсветка важных предметов на земле", Category.UTILITIES);
	}

	public List<ItemEntity> collect() {
		List<ItemEntity> result = new ArrayList<>();
		if (!inGame()) {
			return result;
		}
		for (var entity : world().getEntities()) {
			if (!(entity instanceof ItemEntity item) || item.distanceTo(player()) > range.get()) {
				continue;
			}
			if (!onlyValuable.get() || isValuable(item.getStack())) {
				result.add(item);
			}
		}
		return result;
	}

	private boolean isValuable(ItemStack stack) {
		if (enchanted.get() && stack.hasEnchantments()) {
			return true;
		}
		if (stack.get(DataComponentTypes.EQUIPPABLE) != null) {
			return true;
		}
		return stack.isDamageable() || stack.getRarity() != net.minecraft.util.Rarity.COMMON;
	}

	public int getColor() {
		return color.get();
	}
}
