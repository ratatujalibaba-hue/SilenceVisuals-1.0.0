package ru.armani.silencevisuals.utils;

import ru.armani.silencevisuals.module.Category;
import ru.armani.silencevisuals.module.Module;
import ru.armani.silencevisuals.module.setting.BooleanSetting;
import ru.armani.silencevisuals.module.setting.ModeSetting;
import ru.armani.silencevisuals.module.setting.NumberSetting;

import java.util.ArrayDeque;
import java.util.Deque;

/** Chat quality of life: anti spam, infinite chat length and timestamps. */
public class ChatHelper extends Module {
	private final BooleanSetting antiSpam = add(new BooleanSetting("Anti Spam", true));
	private final NumberSetting spamWindow = add(new NumberSetting("Spam Window", 8.0, 2.0, 40.0, 1.0));
	private final BooleanSetting timestamps = add(new BooleanSetting("Timestamps", false));
	private final ModeSetting suffix = add(new ModeSetting("Suffix", "None", "None", "Short", "Full"));

	private final Deque<String> recent = new ArrayDeque<>();

	public ChatHelper() {
		super("Chat Helper", "Улучшения чата: префиксы и скрытие спама", Category.UTILITIES);
	}

	/** True when the incoming chat line has to be hidden. */
	public boolean shouldHide(String message) {
		if (!isEnabled() || !antiSpam.get()) {
			return false;
		}
		if (recent.contains(message)) {
			return true;
		}
		recent.addLast(message);
		while (recent.size() > spamWindow.getInt()) {
			recent.pollFirst();
		}
		return false;
	}

	public boolean hasTimestamps() {
		return isEnabled() && timestamps.get();
	}

	/** Suffix appended to outgoing chat messages. */
	public String getSuffix() {
		if (!isEnabled()) {
			return "";
		}
		return switch (suffix.get()) {
			case "Short" -> " | SV";
			case "Full" -> " | SilenceVisuals";
			default -> "";
		};
	}
}
