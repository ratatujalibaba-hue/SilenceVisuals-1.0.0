package ru.armani.silencevisuals.utils;

import ru.armani.silencevisuals.mixin.MinecraftClientAccessor;
import ru.armani.silencevisuals.module.Category;
import ru.armani.silencevisuals.module.Module;
import ru.armani.silencevisuals.module.setting.BooleanSetting;
import ru.armani.silencevisuals.module.setting.NumberSetting;

/** Removes the client side delay after swapping items and speeds up bow re-draws. */
public class FastSwap extends Module {
	private final BooleanSetting noSwapDelay = add(new BooleanSetting("No Swap Delay", true));
	private final BooleanSetting fastBow = add(new BooleanSetting("Fast Bow", true));
	private final NumberSetting bowCharge = add(new NumberSetting("Bow Charge", 0.9, 0.3, 1.0, 0.05));
	private final BooleanSetting fastUse = add(new BooleanSetting("Fast Use", false));

	public FastSwap() {
		super("Fast Swap", "Ускоренное взаимодействие и свапы предметов", Category.UTILITIES);
	}

	@Override
	public void onTick() {
		if (!inGame() || !noSwapDelay.get()) {
			return;
		}
		MinecraftClientAccessor accessor = (MinecraftClientAccessor) mc;
		if (accessor.getItemUseCooldown() > 0) {
			accessor.setItemUseCooldown(0);
		}
	}

	public boolean isFastBow() {
		return isEnabled() && fastBow.get();
	}

	public float getBowCharge() {
		return bowCharge.getFloat();
	}

	public boolean isFastUse() {
		return isEnabled() && fastUse.get();
	}
}
