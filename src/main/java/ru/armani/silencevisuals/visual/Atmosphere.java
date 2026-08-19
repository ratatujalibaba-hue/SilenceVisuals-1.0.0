package ru.armani.silencevisuals.visual;

import ru.armani.silencevisuals.module.Category;
import ru.armani.silencevisuals.module.Module;
import ru.armani.silencevisuals.module.setting.BooleanSetting;
import ru.armani.silencevisuals.module.setting.ModeSetting;
import ru.armani.silencevisuals.module.setting.NumberSetting;

/** Client side time of day and weather override. */
public class Atmosphere extends Module {
	private final ModeSetting time = add(new ModeSetting("Time", "Custom", "Custom", "Day", "Noon", "Sunset", "Night"));
	private final NumberSetting customTime = add(new NumberSetting("Custom Time", 6000.0, 0.0, 23999.0, 100.0));
	private final ModeSetting weather = add(new ModeSetting("Weather", "Clear", "Clear", "Rain", "Vanilla"));
	private final BooleanSetting noThunder = add(new BooleanSetting("No Thunder", true));

	public Atmosphere() {
		super("Atmosphere", "Кастомное время суток и погода", Category.VISUALS);
	}

	@Override
	public void onTick() {
		if (!inGame()) {
			return;
		}
		if (!time.is("Vanilla")) {
			world().setTime(world().getTime(), getTargetTime(), false);
		}
		if (weather.is("Clear")) {
			world().setRainGradient(0.0f);
			world().setThunderGradient(0.0f);
		} else if (weather.is("Rain")) {
			world().setRainGradient(1.0f);
			world().setThunderGradient(noThunder.get() ? 0.0f : 1.0f);
		} else if (noThunder.get()) {
			world().setThunderGradient(0.0f);
		}
	}

	private long getTargetTime() {
		return switch (time.get()) {
			case "Day" -> 1000L;
			case "Noon" -> 6000L;
			case "Sunset" -> 12000L;
			case "Night" -> 18000L;
			default -> (long) customTime.get();
		};
	}
}
