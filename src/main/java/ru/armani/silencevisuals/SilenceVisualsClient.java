package ru.armani.silencevisuals;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.armani.silencevisuals.config.ConfigManager;
import ru.armani.silencevisuals.gui.ClickGuiScreen;
import ru.armani.silencevisuals.module.ModuleManager;
import ru.armani.silencevisuals.render.WorldRenderHandler;

public class SilenceVisualsClient implements ClientModInitializer {
	public static final String MOD_ID = "silencevisuals";
	public static final String MOD_NAME = "SilenceVisuals";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_NAME);

	private static ModuleManager modules;
	private static ConfigManager config;

	private boolean guiKeyDown;

	@Override
	public void onInitializeClient() {
		modules = ModuleManager.get();
		config = new ConfigManager(modules);
		config.load();

		ClientTickEvents.END_CLIENT_TICK.register(this::onClientTick);
		HudRenderCallback.EVENT.register((context, tickCounter) ->
				modules.onHudRender(context, tickCounter.getTickDelta(false)));

		WorldRenderHandler.register();

		Runtime.getRuntime().addShutdownHook(new Thread(config::write, MOD_NAME + "-config-save"));
		LOGGER.info("[{}] loaded {} modules", MOD_NAME, modules.getModules().size());
	}

	public static ModuleManager modules() {
		return modules == null ? ModuleManager.get() : modules;
	}

	public static ConfigManager config() {
		return config == null ? ConfigManager.getInstance() : config;
	}

	private void onClientTick(MinecraftClient client) {
		modules.onTick();
		handleKeys(client);
	}

	/**
	 * Raw GLFW polling is used instead of a {@code KeyBinding} so that binds keep working while
	 * another screen is open and so RIGHT SHIFT does not collide with the vanilla sneak key.
	 */
	private void handleKeys(MinecraftClient client) {
		if (client.getWindow() == null) {
			return;
		}
		long handle = client.getWindow().getHandle();
		boolean guiKey = GLFW.glfwGetKey(handle, GLFW.GLFW_KEY_RIGHT_SHIFT) == GLFW.GLFW_PRESS;

		if (guiKey && !guiKeyDown && client.currentScreen == null) {
			client.setScreen(new ClickGuiScreen());
		}
		guiKeyDown = guiKey;

		if (client.currentScreen != null) {
			return;
		}
		for (var module : modules.getModules()) {
			int key = module.getKey();
			if (key == GLFW.GLFW_KEY_UNKNOWN) {
				continue;
			}
			boolean pressed = GLFW.glfwGetKey(handle, key) == GLFW.GLFW_PRESS;
			if (pressed && !module.isKeyDown()) {
				module.toggle();
			}
			module.setKeyDown(pressed);
		}
	}
}
