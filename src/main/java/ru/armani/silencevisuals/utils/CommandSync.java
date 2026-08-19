package ru.armani.silencevisuals.utils;

import ru.armani.silencevisuals.module.Category;
import ru.armani.silencevisuals.module.Module;
import ru.armani.silencevisuals.module.setting.BooleanSetting;
import ru.armani.silencevisuals.module.setting.ModeSetting;

/**
 * Sends a preconfigured command with a single keypress. Enabling the module fires the command and
 * turns itself back off, so it works as a bindable action.
 */
public class CommandSync extends Module {
	private final ModeSetting command = add(new ModeSetting("Command", "/spawn", "/spawn", "/hub", "/duel", "/ping",
			"/msg"));
	private final BooleanSetting openChatInstead = add(new BooleanSetting("Open Chat Instead", false));

	public CommandSync() {
		super("Command Sync", "Быстрый ввод и синхронизация команд", Category.UTILITIES);
	}

	@Override
	public void onEnable() {
		run();
		setEnabled(false);
	}

	private void run() {
		if (!inGame() || mc.getNetworkHandler() == null) {
			return;
		}
		String text = command.get();
		if (openChatInstead.get()) {
			mc.setScreen(new net.minecraft.client.gui.screen.ChatScreen(text + " "));
			return;
		}
		mc.getNetworkHandler().sendChatCommand(text.startsWith("/") ? text.substring(1) : text);
	}
}
