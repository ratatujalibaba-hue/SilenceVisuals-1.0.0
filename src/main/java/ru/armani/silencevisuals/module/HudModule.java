package ru.armani.silencevisuals.module;

import net.minecraft.client.gui.DrawContext;
import ru.armani.silencevisuals.module.setting.NumberSetting;

/**
 * Base class for every on-screen element. Position is stored as a screen fraction so
 * elements keep their place across resolution and gui-scale changes.
 */
public abstract class HudModule extends Module {
	protected final NumberSetting posX;
	protected final NumberSetting posY;
	protected final NumberSetting scale;

	protected HudModule(String name, String description, double defaultX, double defaultY) {
		super(name, description, Category.HUD);
		this.posX = add(new NumberSetting("Pos X", defaultX, 0.0, 1.0, 0.001));
		this.posY = add(new NumberSetting("Pos Y", defaultY, 0.0, 1.0, 0.001));
		this.scale = add(new NumberSetting("Scale", 1.0, 0.5, 2.0, 0.05));
	}

	public int getX(int screenWidth) {
		return (int) Math.round(posX.get() * screenWidth);
	}

	public int getY(int screenHeight) {
		return (int) Math.round(posY.get() * screenHeight);
	}

	public float getScale() {
		return scale.getFloat();
	}

	/** Renders the element. Coordinates are already scaled by {@link #getScale()}. */
	public abstract void render(DrawContext context, int x, int y, float tickDelta);
}
