package ru.armani.silencevisuals.utils;

import ru.armani.silencevisuals.module.Category;
import ru.armani.silencevisuals.module.Module;
import ru.armani.silencevisuals.module.setting.BooleanSetting;
import ru.armani.silencevisuals.module.setting.NumberSetting;

/** Custom tab list formatting: more rows, ping numbers and hidden heads. */
public class ShiftTab extends Module {
	private final NumberSetting rows = add(new NumberSetting("Rows", 20.0, 10.0, 40.0, 1.0));
	private final BooleanSetting pingNumbers = add(new BooleanSetting("Ping Numbers", true));
	private final BooleanSetting hideHeads = add(new BooleanSetting("Hide Heads", false));
	private final BooleanSetting highlightFriends = add(new BooleanSetting("Highlight Friends", true));

	public ShiftTab() {
		super("Shift Tab", "Кастомное форматирование таб-меню", Category.UTILITIES);
	}

	public int getRows() {
		return rows.getInt();
	}

	public boolean isPingNumbers() {
		return isEnabled() && pingNumbers.get();
	}

	public boolean isHideHeads() {
		return isEnabled() && hideHeads.get();
	}

	public boolean isHighlightFriends() {
		return isEnabled() && highlightFriends.get();
	}
}
