package ru.armani.silencevisuals.visual;

import ru.armani.silencevisuals.module.Category;
import ru.armani.silencevisuals.module.Module;
import ru.armani.silencevisuals.module.setting.BooleanSetting;
import ru.armani.silencevisuals.module.setting.NumberSetting;

/** Shows the local player's nametag in third person. */
public class SelfNametag extends Module {
	private final NumberSetting scale = add(new NumberSetting("Scale", 1.0, 0.4, 2.5, 0.05));
	private final BooleanSetting onlyThirdPerson = add(new BooleanSetting("Third Person Only", true));
	private final BooleanSetting health = add(new BooleanSetting("Health", true));

	public SelfNametag() {
		super("Self Nametag", "Свой никнейм от третьего лица", Category.VISUALS);
	}

	public float getScale() {
		return scale.getFloat();
	}

	public boolean isOnlyThirdPerson() {
		return onlyThirdPerson.get();
	}

	public boolean showHealth() {
		return health.get();
	}
}
