package ru.armani.silencevisuals.visual;

import ru.armani.silencevisuals.module.Category;
import ru.armani.silencevisuals.module.Module;
import ru.armani.silencevisuals.module.setting.BooleanSetting;
import ru.armani.silencevisuals.module.setting.NumberSetting;

/** Moves and rotates the first person hand. Applied by HeldItemRendererMixin. */
public class CustomHand extends Module {
	private final NumberSetting mainX = add(new NumberSetting("Main X", 0.0, -1.0, 1.0, 0.01));
	private final NumberSetting mainY = add(new NumberSetting("Main Y", 0.0, -1.0, 1.0, 0.01));
	private final NumberSetting mainZ = add(new NumberSetting("Main Z", 0.0, -1.0, 1.0, 0.01));
	private final NumberSetting offX = add(new NumberSetting("Off X", 0.0, -1.0, 1.0, 0.01));
	private final NumberSetting offY = add(new NumberSetting("Off Y", 0.0, -1.0, 1.0, 0.01));
	private final NumberSetting offZ = add(new NumberSetting("Off Z", 0.0, -1.0, 1.0, 0.01));
	private final NumberSetting scale = add(new NumberSetting("Scale", 1.0, 0.5, 2.0, 0.01));
	private final NumberSetting rotation = add(new NumberSetting("Rotation", 0.0, -90.0, 90.0, 1.0));
	private final BooleanSetting affectOffhand = add(new BooleanSetting("Affect Offhand", true));

	public CustomHand() {
		super("Custom Hand", "Положение рук на экране", Category.VISUALS);
	}

	public float getX(boolean offhand) {
		return offhand ? offX.getFloat() : mainX.getFloat();
	}

	public float getY(boolean offhand) {
		return offhand ? offY.getFloat() : mainY.getFloat();
	}

	public float getZ(boolean offhand) {
		return offhand ? offZ.getFloat() : mainZ.getFloat();
	}

	public float getScale() {
		return scale.getFloat();
	}

	public float getRotation() {
		return rotation.getFloat();
	}

	public boolean affectsOffhand() {
		return affectOffhand.get();
	}
}
