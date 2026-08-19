package ru.armani.silencevisuals.visual;

import ru.armani.silencevisuals.module.Category;
import ru.armani.silencevisuals.module.Module;
import ru.armani.silencevisuals.module.setting.NumberSetting;

/** Stretches the first person hand model. Applied by HeldItemRendererMixin. */
public class AspectRatio extends Module {
	private final NumberSetting width = add(new NumberSetting("Width", 1.0, 0.4, 2.0, 0.01));
	private final NumberSetting height = add(new NumberSetting("Height", 1.0, 0.4, 2.0, 0.01));
	private final NumberSetting depth = add(new NumberSetting("Depth", 1.0, 0.4, 2.0, 0.01));

	public AspectRatio() {
		super("Aspect Ratio", "Соотношение сторон рук", Category.VISUALS);
	}

	public float getWidth() {
		return width.getFloat();
	}

	public float getHeight() {
		return height.getFloat();
	}

	public float getDepth() {
		return depth.getFloat();
	}
}
