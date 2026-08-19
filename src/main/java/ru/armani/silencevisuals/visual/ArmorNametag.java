package ru.armani.silencevisuals.visual;

import ru.armani.silencevisuals.module.Category;
import ru.armani.silencevisuals.module.Module;
import ru.armani.silencevisuals.module.setting.BooleanSetting;
import ru.armani.silencevisuals.module.setting.NumberSetting;

/** Renders the armor of other players above their nametag. */
public class ArmorNametag extends Module {
	private final NumberSetting scale = add(new NumberSetting("Scale", 1.0, 0.4, 2.5, 0.05));
	private final NumberSetting range = add(new NumberSetting("Range", 32.0, 4.0, 96.0, 1.0));
	private final BooleanSetting durability = add(new BooleanSetting("Durability", true));
	private final BooleanSetting mainHand = add(new BooleanSetting("Held Item", true));
	private final BooleanSetting enchantments = add(new BooleanSetting("Enchantments", true));

	public ArmorNametag() {
		super("Armor Nametag", "Броня над никами игроков", Category.VISUALS);
	}

	public float getScale() {
		return scale.getFloat();
	}

	public double getRange() {
		return range.get();
	}

	public boolean showDurability() {
		return durability.get();
	}

	public boolean showHeldItem() {
		return mainHand.get();
	}

	public boolean showEnchantments() {
		return enchantments.get();
	}
}
