package ru.armani.silencevisuals.utils;

import ru.armani.silencevisuals.module.Category;
import ru.armani.silencevisuals.module.Module;
import ru.armani.silencevisuals.module.setting.BooleanSetting;
import ru.armani.silencevisuals.module.setting.NumberSetting;

/** Small client tweaks that do not deserve a module of their own. */
public class ExtraTweaks extends Module {
	private final BooleanSetting fastChat = add(new BooleanSetting("Instant Chat", true));
	private final BooleanSetting noScoreboard = add(new BooleanSetting("No Scoreboard", false));
	private final BooleanSetting noBossBar = add(new BooleanSetting("No Boss Bar", false));
	private final BooleanSetting noTitles = add(new BooleanSetting("No Titles", false));
	private final BooleanSetting keepSprint = add(new BooleanSetting("Keep Sprint", true));
	private final NumberSetting chatOpacity = add(new NumberSetting("Chat Opacity", 1.0, 0.1, 1.0, 0.05));

	public ExtraTweaks() {
		super("Extra Tweaks", "Дополнительные оптимизации клиента", Category.UTILITIES);
	}

	@Override
	public void onTick() {
		if (!isEnabled() || mc.options == null) {
			return;
		}
		if (fastChat.get()) {
			mc.options.getChatDelay().setValue(0.0);
		}
		mc.options.getChatOpacity().setValue((double) chatOpacity.get());
	}

	public boolean isNoScoreboard() {
		return isEnabled() && noScoreboard.get();
	}

	public boolean isNoBossBar() {
		return isEnabled() && noBossBar.get();
	}

	public boolean isNoTitles() {
		return isEnabled() && noTitles.get();
	}

	public boolean isKeepSprint() {
		return isEnabled() && keepSprint.get();
	}
}
