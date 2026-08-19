package ru.armani.silencevisuals.visual;

import ru.armani.silencevisuals.module.Category;
import ru.armani.silencevisuals.module.Module;
import ru.armani.silencevisuals.module.setting.BooleanSetting;
import ru.armani.silencevisuals.module.setting.NumberSetting;

/** Small rendering tweaks that mostly buy frame time in PvP. */
public class RenderTweaks extends Module {
	private final BooleanSetting noBobbing = add(new BooleanSetting("No View Bobbing", true));
	private final BooleanSetting noPortalOverlay = add(new BooleanSetting("No Portal Overlay", true));
	private final BooleanSetting noNausea = add(new BooleanSetting("No Nausea", true));
	private final BooleanSetting noBlindness = add(new BooleanSetting("No Blindness", true));
	private final BooleanSetting noArmorStands = add(new BooleanSetting("No Armor Stands", false));
	private final NumberSetting entityCullRange = add(new NumberSetting("Entity Cull Range", 0.0, 0.0, 128.0, 1.0));

	public RenderTweaks() {
		super("Render Tweaks", "Твики и оптимизация рендеринга", Category.VISUALS);
	}

	public boolean isNoBobbing() {
		return noBobbing.get();
	}

	public boolean isNoPortalOverlay() {
		return noPortalOverlay.get();
	}

	public boolean isNoNausea() {
		return noNausea.get();
	}

	public boolean isNoBlindness() {
		return noBlindness.get();
	}

	public boolean isNoArmorStands() {
		return noArmorStands.get();
	}

	/** 0 disables the extra distance culling. */
	public double getEntityCullRange() {
		return entityCullRange.get();
	}
}
