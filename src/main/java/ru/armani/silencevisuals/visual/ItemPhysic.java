package ru.armani.silencevisuals.visual;

import ru.armani.silencevisuals.module.Category;
import ru.armani.silencevisuals.module.Module;
import ru.armani.silencevisuals.module.setting.BooleanSetting;
import ru.armani.silencevisuals.module.setting.NumberSetting;

/** Dropped items lie flat on the ground instead of spinning. Applied by ItemEntityRendererMixin. */
public class ItemPhysic extends Module {
	private final BooleanSetting flat = add(new BooleanSetting("Flat", true));
	private final BooleanSetting noRotation = add(new BooleanSetting("No Rotation", true));
	private final BooleanSetting noBobbing = add(new BooleanSetting("No Bobbing", true));
	private final NumberSetting heightOffset = add(new NumberSetting("Height Offset", 0.0, -0.3, 0.3, 0.01));

	public ItemPhysic() {
		super("Item Physic", "Предметы лежат плашмя на земле", Category.VISUALS);
	}

	public boolean isFlat() {
		return flat.get();
	}

	public boolean isNoRotation() {
		return noRotation.get();
	}

	public boolean isNoBobbing() {
		return noBobbing.get();
	}

	public float getHeightOffset() {
		return heightOffset.getFloat();
	}
}
