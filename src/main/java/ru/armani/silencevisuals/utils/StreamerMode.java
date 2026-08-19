package ru.armani.silencevisuals.utils;

import ru.armani.silencevisuals.module.Category;
import ru.armani.silencevisuals.module.Module;
import ru.armani.silencevisuals.module.setting.BooleanSetting;

import java.util.HashMap;
import java.util.Map;

/** Hides server addresses and replaces player names with generated aliases. */
public class StreamerMode extends Module {
	private final BooleanSetting hideServer = add(new BooleanSetting("Hide Server", true));
	private final BooleanSetting fakeNames = add(new BooleanSetting("Fake Names", true));
	private final BooleanSetting hideOwnName = add(new BooleanSetting("Hide Own Name", false));
	private final BooleanSetting hideChat = add(new BooleanSetting("Hide Chat", false));

	private final Map<String, String> aliases = new HashMap<>();

	public StreamerMode() {
		super("Streamer Mode", "Скрытие серверов и фейковые ники", Category.UTILITIES);
	}

	@Override
	public void onDisable() {
		aliases.clear();
	}

	public String serverName(String original) {
		return isEnabled() && hideServer.get() ? "Server" : original;
	}

	public String playerName(String original) {
		if (!isEnabled() || !fakeNames.get()) {
			return original;
		}
		if (!hideOwnName.get() && mc.player != null && mc.player.getName().getString().equals(original)) {
			return original;
		}
		return aliases.computeIfAbsent(original, key -> "Player" + (aliases.size() + 1));
	}

	public boolean isHideChat() {
		return isEnabled() && hideChat.get();
	}
}
