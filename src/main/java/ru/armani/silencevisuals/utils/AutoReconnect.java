package ru.armani.silencevisuals.utils;

import net.minecraft.client.gui.screen.DisconnectedScreen;
import net.minecraft.client.gui.screen.multiplayer.ConnectScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.network.ServerInfo;
import ru.armani.silencevisuals.module.Category;
import ru.armani.silencevisuals.module.Module;
import ru.armani.silencevisuals.module.setting.NumberSetting;

/** Reconnects to the last server after a kick or a connection loss. */
public class AutoReconnect extends Module {
	private final NumberSetting delay = add(new NumberSetting("Delay", 3.0, 0.5, 30.0, 0.5));
	private final NumberSetting attempts = add(new NumberSetting("Attempts", 5.0, 1.0, 50.0, 1.0));

	private ServerInfo lastServer;
	private long disconnectTime;
	private int attemptCount;

	public AutoReconnect() {
		super("Auto Reconnect", "Автоматическое переподключение к серверу", Category.UTILITIES);
	}

	@Override
	public void onTick() {
		if (mc.getCurrentServerEntry() != null) {
			lastServer = mc.getCurrentServerEntry();
			attemptCount = 0;
		}
		boolean disconnected = mc.currentScreen instanceof DisconnectedScreen;
		if (!disconnected) {
			disconnectTime = 0L;
			return;
		}
		if (lastServer == null || attemptCount >= attempts.getInt()) {
			return;
		}
		if (disconnectTime == 0L) {
			disconnectTime = System.currentTimeMillis();
			return;
		}
		if (System.currentTimeMillis() - disconnectTime < delay.get() * 1000.0) {
			return;
		}
		attemptCount++;
		disconnectTime = 0L;
		ConnectScreen.connect(new MultiplayerScreen(new TitleScreen()), mc,
				ServerAddress.parse(lastServer.address), lastServer, false, null);
	}
}
