package ru.armani.silencevisuals.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;
import ru.armani.silencevisuals.SilenceVisualsClient;
import ru.armani.silencevisuals.module.Module;
import ru.armani.silencevisuals.module.ModuleManager;
import ru.armani.silencevisuals.module.setting.Setting;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Persists module state, keybinds and every setting to config/silencevisuals.json. */
public final class ConfigManager {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	private static ConfigManager instance;

	private final Path file;
	private final ModuleManager modules;

	public ConfigManager(ModuleManager modules) {
		this.modules = modules;
		this.file = FabricLoader.getInstance().getConfigDir().resolve("silencevisuals.json");
		instance = this;
	}

	public static ConfigManager getInstance() {
		if (instance == null) {
			instance = new ConfigManager(ModuleManager.get());
		}
		return instance;
	}

	/** Convenience for call sites that only have access to the static state. */
	public static void save() {
		getInstance().write();
	}

	public void write() {
		JsonObject root = new JsonObject();
		for (Module module : modules.getModules()) {
			JsonObject json = new JsonObject();
			json.addProperty("enabled", module.isEnabled());
			json.addProperty("key", module.getKey());
			JsonObject settings = new JsonObject();
			for (Setting setting : module.getSettings()) {
				settings.add(setting.getName(), setting.save());
			}
			json.add("settings", settings);
			root.add(module.getName(), json);
		}
		try {
			Files.createDirectories(file.getParent());
			Files.writeString(file, GSON.toJson(root));
		} catch (IOException exception) {
			SilenceVisualsClient.LOGGER.error("Failed to save config", exception);
		}
	}

	public void load() {
		if (!Files.exists(file)) {
			return;
		}
		try {
			JsonElement parsed = JsonParser.parseString(Files.readString(file));
			if (!parsed.isJsonObject()) {
				return;
			}
			JsonObject root = parsed.getAsJsonObject();
			for (Module module : modules.getModules()) {
				JsonElement element = root.get(module.getName());
				if (element == null || !element.isJsonObject()) {
					continue;
				}
				JsonObject json = element.getAsJsonObject();
				if (json.has("key")) {
					module.setKey(json.get("key").getAsInt());
				}
				if (json.has("settings") && json.get("settings").isJsonObject()) {
					JsonObject settings = json.getAsJsonObject("settings");
					for (Setting setting : module.getSettings()) {
						setting.load(settings.get(setting.getName()));
					}
				}
				if (json.has("enabled")) {
					module.setEnabled(json.get("enabled").getAsBoolean());
				}
			}
		} catch (Exception exception) {
			SilenceVisualsClient.LOGGER.error("Failed to load config", exception);
		}
	}
}
