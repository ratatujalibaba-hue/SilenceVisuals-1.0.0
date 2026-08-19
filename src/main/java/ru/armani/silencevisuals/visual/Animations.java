package ru.armani.silencevisuals.visual;

import ru.armani.silencevisuals.module.Category;
import ru.armani.silencevisuals.module.Module;
import ru.armani.silencevisuals.module.setting.BooleanSetting;
import ru.armani.silencevisuals.module.setting.ModeSetting;
import ru.armani.silencevisuals.module.setting.NumberSetting;

/** Custom swing animations for the sword and the hands. Applied by HeldItemRendererMixin. */
public class Animations extends Module {
	private final ModeSetting swing = add(new ModeSetting("Swing", "Exhibition", "Exhibition", "Slide", "Stab",
			"Spin", "Vanilla"));
	private final NumberSetting swingSpeed = add(new NumberSetting("Swing Speed", 1.0, 0.5, 3.0, 0.05));
	private final NumberSetting swingDepth = add(new NumberSetting("Swing Depth", 1.0, 0.0, 2.0, 0.05));
	private final BooleanSetting blockAnimation = add(new BooleanSetting("Block Animation", true));
	private final BooleanSetting smoothEating = add(new BooleanSetting("Smooth Eating", true));

	public Animations() {
		super("Animations", "Кастомные анимации меча и рук", Category.VISUALS);
	}

	public String getSwing() {
		return swing.get();
	}

	public float getSwingSpeed() {
		return swingSpeed.getFloat();
	}

	public float getSwingDepth() {
		return swingDepth.getFloat();
	}

	public boolean isBlockAnimation() {
		return blockAnimation.get();
	}

	public boolean isSmoothEating() {
		return smoothEating.get();
	}
}
